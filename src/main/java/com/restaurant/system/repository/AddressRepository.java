package com.restaurant.system.repository;

import com.restaurant.system.entity.AddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AddressRepository extends JpaRepository<AddressEntity,Long> {
    boolean existsByNameIgnoreCase(String name);
}
