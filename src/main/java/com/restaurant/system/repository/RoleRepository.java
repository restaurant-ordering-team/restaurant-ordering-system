package com.restaurant.system.repository;

import com.restaurant.system.entity.RolesEntity;
import com.restaurant.system.enums.roles.RoleUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<RolesEntity, Long> {
    Optional<RolesEntity> findByName(RoleUser name);
}
