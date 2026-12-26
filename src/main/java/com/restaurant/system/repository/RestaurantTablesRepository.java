package com.restaurant.system.repository;

import com.restaurant.system.entity.RestaurantTablesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantTablesRepository extends JpaRepository<RestaurantTablesEntity, Long> {
    boolean existsByAddressId(Long addressId);
    boolean existsByAddressIdAndTableNumber(Long addressId, Long tableNumber);
    List<RestaurantTablesEntity> findByTableNumber(Long tableNumber);
}
