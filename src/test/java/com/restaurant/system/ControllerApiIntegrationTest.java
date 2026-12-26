package com.restaurant.system;

import com.restaurant.system.config.CloudService;
import com.restaurant.system.entity.AddressEntity;
import com.restaurant.system.entity.RestaurantTablesEntity;
import com.restaurant.system.entity.UserEntity;
import com.restaurant.system.enums.TablesStatus;
import com.restaurant.system.enums.roles.RoleUser;
import com.restaurant.system.repository.AddressRepository;
import com.restaurant.system.repository.RestaurantTablesRepository;
import com.restaurant.system.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class ControllerApiIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private RestaurantTablesRepository restaurantTablesRepository;

    @MockitoBean
    private CloudService cloudService;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuildersCompat.build(context);
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "username", username,
                "password", password
        ));
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("data").get("token").asText();
    }

    @Test
    void authRegisterLoginLogoutAndTestEndpointsWorkSmoothly() throws Exception {
        // Register new user
        String registerBody = objectMapper.writeValueAsString(Map.of(
                "username", "test_customer_01",
                "email", "test_customer_01@example.com",
                "password", "Password123!"
        ));
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));

        // Login with invalid password returns 401 (not 500!)
        String badLoginBody = objectMapper.writeValueAsString(Map.of(
                "username", "test_customer_01",
                "password", "WrongPass123!"
        ));
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badLoginBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Login with email also works
        String emailLoginBody = objectMapper.writeValueAsString(Map.of(
                "email", "test_customer_01@example.com",
                "password", "Password123!"
        ));
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emailLoginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty());

        // Login with valid credentials
        String userToken = loginAndGetToken("test_customer_01", "Password123!");

        // User can access /user/profile and /api/users/me, but NOT /admin/dashboard or GET /api/users
        mockMvc.perform(get("/user/profile")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user").value("test_customer_01"));

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("test_customer_01"))
                .andExpect(jsonPath("$.data.role").value("PUBLIC_USER"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        mockMvc.perform(get("/admin/dashboard")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        // Logout blacklists token
        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Blacklisted token is rejected
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userControllerAdminAndOwnershipFlowsWorkSmoothly() throws Exception {
        String adminToken = loginAndGetToken(adminUsername, adminPassword);

        // Admin can access /admin/dashboard and list users
        mockMvc.perform(get("/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Admin creates a WAITER user
        String createBody = objectMapper.writeValueAsString(Map.of(
                "username", "waiter_john",
                "email", "waiter_john@example.com",
                "displayName", "John Waiter",
                "password", "Password123!",
                "role", "WAITER"
        ));
        MvcResult createResult = mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.username").value("waiter_john"))
                .andExpect(jsonPath("$.data.email").value("waiter_john@example.com"))
                .andExpect(jsonPath("$.data.displayName").value("John Waiter"))
                .andExpect(jsonPath("$.data.role").value("WAITER"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andReturn();

        Long waiterId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("data").get("id").asLong();

        // Admin creates a second user
        String createSecondBody = objectMapper.writeValueAsString(Map.of(
                "username", "cashier_amy",
                "email", "cashier_amy@example.com",
                "password", "Password123!",
                "role", "CASHIER"
        ));
        MvcResult secondResult = mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createSecondBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.role").value("CASHIER"))
                .andReturn();

        Long cashierId = objectMapper.readTree(secondResult.getResponse().getContentAsString())
                .get("data").get("id").asLong();

        String waiterToken = loginAndGetToken("waiter_john", "Password123!");

        // Waiter can read/update own profile, but CANNOT read/update cashier's profile
        mockMvc.perform(get("/api/users/" + waiterId)
                        .header("Authorization", "Bearer " + waiterToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("WAITER"));

        mockMvc.perform(get("/api/users/" + cashierId)
                        .header("Authorization", "Bearer " + waiterToken))
                .andExpect(status().isForbidden());

        String updateProfileBody = objectMapper.writeValueAsString(Map.of(
                "username", "waiter_john",
                "displayName", "John Updated"
        ));
        mockMvc.perform(patch("/api/users/" + waiterId + "/profile")
                        .header("Authorization", "Bearer " + waiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateProfileBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.displayName").value("John Updated"));

        mockMvc.perform(patch("/api/users/" + cashierId + "/profile")
                        .header("Authorization", "Bearer " + waiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateProfileBody))
                .andExpect(status().isForbidden());

        // Profile picture upload (mocked CloudService)
        doReturn(Map.of(
                "secure_url", "https://example.com/pic.png",
                "public_id", "restaurant-system/users/pic"
        )).when(cloudService).uploadFile(any(), anyString());
        MockMultipartFile file = new MockMultipartFile(
                "file", "avatar.png", "image/png", "png-bytes".getBytes());
        mockMvc.perform(multipart("/api/users/" + waiterId + "/profile-picture")
                        .file(file)
                        .with(req -> { req.setMethod("PUT"); return req; })
                        .header("Authorization", "Bearer " + waiterToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.profilePictureUrl").value("https://example.com/pic.png"));

        // Admin updates role
        mockMvc.perform(patch("/api/users/" + waiterId + "/role")
                        .param("role", RoleUser.KITCHEN_STAFF.name())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("KITCHEN_STAFF"));

        // Admin disables waiter; disabled user cannot use token or login
        mockMvc.perform(patch("/api/users/" + waiterId + "/enabled")
                        .param("enabled", "false")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + waiterToken))
                .andExpect(status().isUnauthorized());

        // Re-enable waiter, lock, then unlock
        mockMvc.perform(patch("/api/users/" + waiterId + "/enabled")
                        .param("enabled", "true")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        UserEntity waiterEntity = userRepository.findById(waiterId).orElseThrow();
        waiterEntity.setLockTime(LocalDateTime.now());
        userRepository.save(waiterEntity);

        mockMvc.perform(patch("/api/users/" + waiterId + "/unlock")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        // Waiter can update own account via PUT /api/users/{id}
        String updateUserBody = objectMapper.writeValueAsString(Map.of(
                "username", "waiter_john",
                "displayName", "John Put",
                "password", "NewPass123!"
        ));
        mockMvc.perform(put("/api/users/" + waiterId)
                        .header("Authorization", "Bearer " + waiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateUserBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.displayName").value("John Put"));

        // Admin deletes waiter
        mockMvc.perform(delete("/api/users/" + waiterId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Admin cannot change own role, disable self, or delete self
        Long adminId = userRepository.findByUsername(adminUsername).orElseThrow().getId();
        mockMvc.perform(patch("/api/users/" + adminId + "/role")
                        .param("role", RoleUser.WAITER.name())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/users/" + adminId + "/enabled")
                        .param("enabled", "false")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/api/users/" + adminId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());

        // Non-existent user returns 404
        mockMvc.perform(get("/api/users/9999999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());

        // Invalid role query param returns 400 (not 500)
        mockMvc.perform(patch("/api/users/" + cashierId + "/role")
                        .param("role", "NOT_A_ROLE")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // OpenAPI docs endpoint is publicly accessible
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    void allRestaurantRolesRespectTheirApiPermissions() throws Exception {
        String adminToken = loginAndGetToken(adminUsername, adminPassword);
        Map<String, String> tokens = new java.util.LinkedHashMap<>();
        tokens.put("ADMIN", adminToken);

        for (String role : new String[]{"WAITER", "KITCHEN_STAFF", "CASHIER"}) {
            String username = "role_test_" + role.toLowerCase();
            String createBody = objectMapper.writeValueAsString(Map.of(
                    "username", username,
                    "email", username + "@example.com",
                    "displayName", "Role test " + role,
                    "password", "Password123!",
                    "role", role
            ));
            mockMvc.perform(post("/api/users")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createBody))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.role").value(role));
            tokens.put(role, loginAndGetToken(username, "Password123!"));
        }

        String customerUsername = "role_test_customer";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", customerUsername,
                                "email", customerUsername + "@example.com",
                                "password", "Password123!"))))
                .andExpect(status().isCreated());
        tokens.put("PUBLIC_USER", loginAndGetToken(customerUsername, "Password123!"));

        for (Map.Entry<String, String> entry : tokens.entrySet()) {
            String role = entry.getKey();
            String token = entry.getValue();
            boolean isAdmin = role.equals("ADMIN");
            boolean isStaff = !role.equals("PUBLIC_USER");
            boolean mayReadSessionOrders = isStaff;
            boolean mayReadPayments = isAdmin || role.equals("WAITER") || role.equals("CASHIER");
            boolean maySubmitOrder = isAdmin || role.equals("WAITER") || role.equals("PUBLIC_USER");

            mockMvc.perform(get("/api/users")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().is(isAdmin ? 200 : 403));

            mockMvc.perform(get("/api/dining-sessions")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().is(isStaff ? 200 : 403));

            mockMvc.perform(get("/api/orders/session/99999999")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().is(mayReadSessionOrders ? 200 : 403));

            mockMvc.perform(get("/api/orders/mine")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/api/payments/session/99999999")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().is(mayReadPayments ? 404 : 403));

            mockMvc.perform(post("/api/orders")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().is(maySubmitOrder ? 400 : 403));

            if (role.equals("PUBLIC_USER")) {
                mockMvc.perform(post("/api/orders")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(Map.of(
                                        "tableNumber", Long.MAX_VALUE,
                                        "items", java.util.List.of(Map.of("menuItemId", 1, "quantity", 1))))))
                        .andExpect(status().isNotFound())
                        .andExpect(jsonPath("$.message").value("Table not found: " + Long.MAX_VALUE));
            }
        }
    }

    @Test
    void categoryMultipartFieldsBindAndContactMessagesReachTheAdminInbox() throws Exception {
        String adminToken = loginAndGetToken(adminUsername, adminPassword);
        String categoryName = "Contact test " + System.nanoTime();

        mockMvc.perform(multipart("/api/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("name", categoryName)
                        .param("sortOrder", "2")
                        .param("isActive", "true"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value(categoryName))
                .andExpect(jsonPath("$.data.sortOrder").value(2));

        MvcResult contactResult = mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Guest Test",
                                "email", "guest-test@example.com",
                                "subject", "Test message",
                                "message", "Please call about tonight's reservation."))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("NEW"))
                .andReturn();
        long contactId = objectMapper.readTree(contactResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        mockMvc.perform(get("/api/contact")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].subject").value("Test message"));

        mockMvc.perform(patch("/api/contact/{id}/status", contactId)
                        .header("Authorization", "Bearer " + adminToken)
                        .param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));
    }

    @Test
    void addressControllerCrudValidationSecurityAndTablesWorkSmoothly() throws Exception {
        String adminToken = loginAndGetToken(adminUsername, adminPassword);

        // Register a non-admin user to verify role restrictions on /api/address
        String registerBody = objectMapper.writeValueAsString(Map.of(
                "username", "addr_tester",
                "email", "addr_tester@example.com",
                "password", "Password123!"
        ));
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated());
        String userToken = loginAndGetToken("addr_tester", "Password123!");

        // Blank address name fails validation with 400
        String blankNameBody = objectMapper.writeValueAsString(Map.of(
                "name", "   ",
                "description", "Invalid"
        ));
        mockMvc.perform(post("/api/address")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blankNameBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // Non-admin cannot create address
        String createBody = objectMapper.writeValueAsString(Map.of(
                "name", "Garden Patio",
                "description", "Outdoor seating area"
        ));
        mockMvc.perform(post("/api/address")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isForbidden());

        // Admin creates address
        MvcResult created = mockMvc.perform(post("/api/address")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Garden Patio"))
                .andExpect(jsonPath("$.data.description").value("Outdoor seating area"))
                .andExpect(jsonPath("$.data.totalTables").value(0))
                .andReturn();

        Long addressId = objectMapper.readTree(created.getResponse().getContentAsString())
                .get("data").get("id").asLong();

        // Duplicate address name returns 400
        String duplicateBody = objectMapper.writeValueAsString(Map.of(
                "name", "garden patio",
                "description", "Duplicate"
        ));
        mockMvc.perform(post("/api/address")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // Authenticated user can list and get address by ID
        mockMvc.perform(get("/api/address")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());

        mockMvc.perform(get("/api/address/" + addressId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(addressId))
                .andExpect(jsonPath("$.data.name").value("Garden Patio"));

        // Non-existent address returns 404 (not 500)
        mockMvc.perform(get("/api/address/9999999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));

        // Admin updates address; non-admin is forbidden
        String updateBody = objectMapper.writeValueAsString(Map.of(
                "name", "Rooftop Terrace",
                "description", "Upper floor patio"
        ));
        mockMvc.perform(put("/api/address/" + addressId)
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/address/" + addressId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Rooftop Terrace"))
                .andExpect(jsonPath("$.data.description").value("Upper floor patio"));

        // Assign a table to this address: GET /api/tables serializes cleanly and delete is blocked cleanly
        AddressEntity addressEntity = addressRepository.findById(addressId).orElseThrow();
        RestaurantTablesEntity table = RestaurantTablesEntity.builder()
                .tableNumber(901L)
                .seats(4L)
                .status(TablesStatus.AVAILABLE)
                .address(addressEntity)
                .build();
        table = restaurantTablesRepository.save(table);

        mockMvc.perform(get("/api/tables")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(delete("/api/address/" + addressId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // Remove the table, then non-admin is forbidden to delete, and admin can delete
        restaurantTablesRepository.delete(table);

        mockMvc.perform(delete("/api/address/" + addressId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/address/" + addressId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    private static final class MockMvcBuildersCompat {
        private static MockMvc build(WebApplicationContext context) {
            return org.springframework.test.web.servlet.setup.MockMvcBuilders
                    .webAppContextSetup(context)
                    .apply(SecurityMockMvcConfigurers.springSecurity())
                    .build();
        }
    }
}
