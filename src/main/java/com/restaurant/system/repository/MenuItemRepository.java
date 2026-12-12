package com.restaurant.system.repository;

import com.restaurant.system.entity.MenuItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItemEntity, Long> {
    List<MenuItemEntity> findByCategoryId(Long categoryId);

    List<MenuItemEntity> findByCategoryIdAndIsAvailableTrue(Long categoryId);

    List<MenuItemEntity> findByIsAvailableTrue();

    Optional<MenuItemEntity> findByIdAndIsAvailableTrue(Long id);

    boolean existsByCategoryId(Long categoryId);
}
