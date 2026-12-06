package com.restaurant.system.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "menu_image_tbl", indexes = {
        @Index(name = "idx_image_menu_id", columnList = "menu_id")
})
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MenuItemImageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "product_id")
    private String productId;

    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @Column(name = "menu_id")
    private String menuId;

    @Column(nullable = false)
    private Boolean primary = false;

    @Column(nullable = false)
    private Long setOrder;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "menu_id", insertable = false, updatable = false)
    private MenuItemEntity menu;


}
