package com.restaurant.system.repository;

import com.restaurant.system.entity.RestaurantTablesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantTablesRepository extends JpaRepository<RestaurantTablesEntity, Long> {
    boolean existsByAddressId(Long addressId);
    boolean existsByAddressIdAndTableNumber(Long addressId, Long tableNumber);
}
