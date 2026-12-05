package com.restaurant.system.entity;

import com.restaurant.system.enums.ItemStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_item_tbl")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Getter
@Setter
public class OrderItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String remark;

    @Column(nullable = false)
    private ItemStatus status;

    @Column(nullable = false)
    private Long statusBy;

    @Column(nullable = false)
    private String cancelReason;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    /* @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product; */

    @Column(nullable = false)
    private Long quantity;


    @Column(name = "price_at_purchase", nullable = false, precision = 10, scale = 2)
    private BigDecimal priceAtPurchase;

    public Long getOrderId(){
        return order == null ? null: order.getId();
    }
    /*public Long getProductId(){
        return product == null? null: null;
    } */
    @Column(nullable = false)
    private Long canceledBy;

    @CreationTimestamp
    private LocalDateTime canceledAt;
}
