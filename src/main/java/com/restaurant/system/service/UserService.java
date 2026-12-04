package com.restaurant.system.service;

import com.restaurant.system.dto.request.auth.LoginRequest;
import com.restaurant.system.dto.request.auth.RegisterRequest;
import com.restaurant.system.dto.request.auth.UserRequest;
import com.restaurant.system.dto.response.auth.LoginResponse;
import com.restaurant.system.dto.response.auth.MessageResponse;
import com.restaurant.system.dto.response.auth.UserResponse;
import com.restaurant.system.enums.roles.RoleUser;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserRequest userRequest);
    LoginResponse login(LoginRequest login);
    MessageResponse register(RegisterRequest register);

    List<UserResponse> getAllUsers();
    UserResponse updateUser(Long id,UserRequest userRequest);
    UserResponse getUserById(Long id);

    UserResponse updateUserRole(Long id, RoleUser role);
    UserResponse setUserEnabled(Long id, boolean enabled);

    UserResponse unlockUser(Long id);
    UserResponse updateProfile(Long id, UserRequest userRequest);
    UserResponse updateProfilePicture(Long id, MultipartFile file);

    void deleteUser(Long id);
    void logoutUser(String authentication);
}
