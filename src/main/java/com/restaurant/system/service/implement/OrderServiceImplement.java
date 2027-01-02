package com.restaurant.system.service.implement;

import com.restaurant.system.dto.request.orders.OrderItemCancelRequest;
import com.restaurant.system.dto.request.orders.OrderItemStatusUpdateRequest;
import com.restaurant.system.dto.request.orders.OrderRequest;
import com.restaurant.system.dto.response.OrderItemResponse;
import com.restaurant.system.dto.response.OrderResponse;
import com.restaurant.system.entity.*;
import com.restaurant.system.enums.ItemStatus;
import com.restaurant.system.enums.OrderStatus;
import com.restaurant.system.enums.SessionStatus;
import com.restaurant.system.mapper.OrderMapper;
import com.restaurant.system.repository.*;
import com.restaurant.system.service.OrderService;
import com.restaurant.system.service.AuditLogService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import com.restaurant.system.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImplement implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final DiningSessionRepository diningSessionRepository;
    private final RestaurantTablesRepository restaurantTablesRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderMapper orderMapper;
    private final AuditLogService auditLogService;

    // ---------- Order ----------

    @Override
    @Transactional
    public OrderResponse placeOrder(OrderRequest request, String submittedByUsername) {
        DiningSessionEntity session = resolveOrderSession(request);

        if (session.getStatus() != SessionStatus.OPEN) {
            throw new IllegalStateException("Cannot place an order on a session that is not open");
        }

        UserEntity submitter = null;
        if (submittedByUsername != null) {
            submitter = userRepository.findByUsername(submittedByUsername)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Authenticated user not found: " + submittedByUsername));
        }

        OrderEntity order = new OrderEntity();
        order.setSession(session);
        order.setSubmittedBy(submitter);
        order.setRemarks(request.getRemarks());
        order.setStatus(OrderStatus.PENDING);
        order.setSubmittedAt(LocalDateTime.now());

        List<OrderItemEntity> itemEntities = new ArrayList<>();
        for (var itemReq : request.getItems()) {
            MenuItemEntity menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
                    .orElseThrow(() -> new EntityNotFoundException("Menu item not found: " + itemReq.getMenuItemId()));

            if (!Boolean.TRUE.equals(menuItem.getIsAvailable())) {
                throw new IllegalStateException(menuItem.getName() + " is currently unavailable");
            }

            OrderItemEntity item = new OrderItemEntity();
            item.setOrder(order);
            item.setMenuItem(menuItem);
            item.setQuantity(itemReq.getQuantity());
            item.setPriceAtPurchase(menuItem.getPrice());
            item.setStatus(ItemStatus.DRAFT);
            item.setRemark(itemReq.getRemark());
            itemEntities.add(item);
        }

        order.setItems(itemEntities);
        OrderEntity saved = orderRepository.save(order);
        auditLogService.record("ORDER_PLACED", "ORDER", saved.getId(), "Order placed for session " + session.getId());
        return orderMapper.toResponse(saved);
    }

    private DiningSessionEntity resolveOrderSession(OrderRequest request) {
        if (request.getSessionId() != null) {
            return diningSessionRepository.findById(request.getSessionId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Session not found: " + request.getSessionId()));
        }

        List<RestaurantTablesEntity> matchingTables =
                restaurantTablesRepository.findByTableNumber(request.getTableNumber());
        if (matchingTables.isEmpty()) {
            throw new ResourceNotFoundException("Table not found: " + request.getTableNumber());
        }

        if (matchingTables.size() > 1) {
            throw new IllegalStateException(
                    "More than one restaurant table uses number " + request.getTableNumber() + ". Ask staff for help.");
        }

        RestaurantTablesEntity table = matchingTables.getFirst();
        List<DiningSessionEntity> openSessions = diningSessionRepository
                .findByTableIdInAndStatus(List.of(table.getId()), SessionStatus.OPEN);
        if (openSessions.size() > 1) {
            throw new IllegalStateException(
                    "More than one open session matches table " + request.getTableNumber() + ". Ask staff for help.");
        }
        if (!openSessions.isEmpty()) return openSessions.getFirst();

        List<DiningSessionEntity> billingSessions = diningSessionRepository
                .findByTableIdInAndStatus(List.of(table.getId()), SessionStatus.BUILD);
        if (!billingSessions.isEmpty()) {
            throw new IllegalStateException(
                    "Table " + request.getTableNumber() + " is being checked out. Please ask restaurant staff for help.");
        }

        // Guest checkout can open its own table session. System actor 0 distinguishes
        // customer-opened sessions from staff-opened sessions without blocking kitchen orders.
        DiningSessionEntity guestSession = new DiningSessionEntity();
        guestSession.setTableId(table.getId());
        guestSession.setOpenedBy(0L);
        guestSession.setGuestCount(1);
        guestSession.setStatus(SessionStatus.OPEN);
        guestSession.setOpenedAt(LocalDateTime.now());
        table.setStatus(com.restaurant.system.enums.TablesStatus.OCCUPIED);
        restaurantTablesRepository.save(table);
        DiningSessionEntity savedSession = diningSessionRepository.save(guestSession);
        auditLogService.record("DINING_SESSION_OPENED", "DINING_SESSION", savedSession.getId(),
                "Opened automatically for customer checkout at table " + request.getTableNumber());
        return savedSession;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        return orderMapper.toResponse(findOrderOrThrow(orderId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersBySession(Long sessionId) {
        return orderRepository.findBySessionId(sessionId).stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUser(String username) {
        return orderRepository.findBySubmittedByUsernameOrderByCreatedAtDesc(username).stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        OrderEntity order = findOrderOrThrow(orderId);
        OrderStatus previousStatus = order.getStatus();
        order.setStatus(status);
        OrderEntity saved = orderRepository.save(order);
        auditLogService.record("ORDER_STATUS_UPDATED", "ORDER", orderId,
                "Status changed from " + previousStatus + " to " + status);
        return orderMapper.toResponse(saved);
    }

    // ---------- Order items ----------

    @Override
    @Transactional
    public OrderItemResponse updateItemStatus(Long orderId, Long itemId, OrderItemStatusUpdateRequest request) {
        OrderItemEntity item = findItemOrThrow(orderId, itemId);

        if (item.getStatus() == ItemStatus.CANCELED) {
            throw new IllegalStateException("Cannot change the status of a cancelled item");
        }
        if (request.getStatus() == ItemStatus.CANCELED) {
            throw new IllegalStateException("Use the cancel endpoint to cancel an item");
        }

        ItemStatus previousStatus = item.getStatus();
        item.setStatus(request.getStatus());
        item.setStatusBy(request.getStatusBy());
        OrderItemEntity saved = orderItemRepository.save(item);
        auditLogService.record("ORDER_ITEM_STATUS_UPDATED", "ORDER_ITEM", itemId,
                "Order " + orderId + " item status changed from " + previousStatus + " to " + request.getStatus());
        return orderMapper.toItemResponse(saved);
    }

    @Override
    @Transactional
    public OrderItemResponse cancelItem(Long orderId, Long itemId, OrderItemCancelRequest request) {
        OrderItemEntity item = findItemOrThrow(orderId, itemId);

        if (item.getStatus() == ItemStatus.CANCELED) {
            throw new IllegalStateException("Item is already cancelled");
        }
        if (item.getStatus() == ItemStatus.SERVED) {
            throw new IllegalStateException("Cannot cancel an item that has already been served");
        }

        item.setStatus(ItemStatus.CANCELED);
        item.setCancelReason(request.getCancelReason());
        item.setCanceledBy(request.getCancelBy());
        item.setCanceledAt(LocalDateTime.now());
        OrderItemEntity saved = orderItemRepository.save(item);
        auditLogService.record("ORDER_ITEM_CANCELED", "ORDER_ITEM", itemId,
                "Item canceled in order " + orderId);
        return orderMapper.toItemResponse(saved);
    }

    // ---------- Helpers ---------- //

    private OrderEntity findOrderOrThrow(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
    }

    private OrderItemEntity findItemOrThrow(Long orderId, Long itemId) {
        return orderItemRepository.findByIdAndOrderId(itemId, orderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Item " + itemId + " not found in order " + orderId));
    }
}
