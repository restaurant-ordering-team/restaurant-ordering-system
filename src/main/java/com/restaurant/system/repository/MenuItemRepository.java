package com.restaurant.system.repository;

import com.restaurant.system.entity.MenuItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItemEntity, Long> {
    List<MenuItemEntity> findByIsAvailableTrueOrderByNameAsc();
    List<MenuItemEntity> findByCategory_IdAndIsAvailableTrueOrderByNameAsc(Long categoryId);
    List<MenuItemEntity> findByCategory_IdOrderByNameAsc(Long categoryId);
    boolean existsByCategory_Id(Long categoryId);
}
