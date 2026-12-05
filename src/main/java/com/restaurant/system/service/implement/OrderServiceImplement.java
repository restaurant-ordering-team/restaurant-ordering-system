package com.restaurant.system.service.implement;

import com.restaurant.system.dto.request.OrderRequest;
import com.restaurant.system.dto.response.OrderResponse;
import com.restaurant.system.entity.OrderEntity;
import com.restaurant.system.entity.OrderItemEntity;
import com.restaurant.system.entity.UserEntity;
import com.restaurant.system.enums.ItemStatus;
import com.restaurant.system.enums.OrderStatus;
import com.restaurant.system.mapper.OrderMapper;
import com.restaurant.system.repository.OrderRepository;
import com.restaurant.system.repository.UserRepository;
import com.restaurant.system.service.OrderService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImplement implements OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;
    private final DiningSessionRepository diningSessionRepository;
    private final MenuItemRepository menuItemRepository;

    @Override
    public OrderResponse placeOrder(OrderRequest request) {
        DiningSessionEntity session = diningSessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new EntityNotFoundException("Session not found: " + request.getSessionId()));

        UserEntity submitter = userRepository.findById(request.getSubmittedBy())
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.getSubmittedBy()));

        OrderEntity order = new OrderEntity();
        order.setSession(session);
        order.setSubmittedBy(submitter);
        order.setRemarks(request.getRemarks());
        order.setSession(OrderStatus.PENDING);
        order.setSubmittedAt(LocalDateTime.now());

        List<OrderItemEntity> itemEntities = request.getItems().stream()
                .map(items ->{
                    MenuItemEntity menuItem = menuItemRepository.findById(items.getMenuItemId())
                            .orElseThrow(() -> new EntityNotFoundException("Menu item not found: " + itemReq.getMenuItemId()));

                    if (!menuItem.getIsAvailable()) {
                        throw new IllegalStateException(menuItem.getName() + " is currently unavailable");
                    }

                    OrderItemEntity item = new OrderItemEntity();
                    item.setOrder(order);
                    item.setMenuItem(menuItem);
                    item.setQuantity(items.getQuantity());
                    item.setPriceAtPurchase(menuItem.getPrice());
                    item.setStatus(ItemStatus.DRAFT);
                    item.setRemark(items.getRemark());
                    return item;
                }).toList();
        order.setItems(itemEntities);
        OrderEntity saved = orderRepository.save(order);
        return  orderMapper.toResponse(order);
    }

    @Override
    public OrderResponse getOrder(Long orderId) {
        return null;
    }

    @Override
    public List<OrderResponse> getOrdersBySession(Long sessionId) {
        return List.of();
    }

    @Override
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        return null;
    }
}
