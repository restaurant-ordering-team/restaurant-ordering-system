package com.restaurant.system.repository;

import com.restaurant.system.entity.MenuItemImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemImageRepository extends JpaRepository<MenuItemImageEntity, Long> {
    Optional<MenuItemImageEntity> findByAnyMenuId(Long menuId);
    Optional<MenuItemImageEntity> findFirstByProductIdAndIsPrimaryTrue(Long productId);

    Optional<MenuItemImageEntity> findFirstByProductIdOrderBySortOrderAscIdAsc(Long productId);

}
