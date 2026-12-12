package com.restaurant.system.repository;

import com.restaurant.system.entity.MenuItemImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemImageRepository extends JpaRepository<MenuItemImageEntity, Long> {
    List<MenuItemImageEntity> findByMenuIdOrderByDisplayOrderAscIdAsc(Long menuId);

    Optional<MenuItemImageEntity> findFirstByMenuIdOrderByDisplayOrderAscIdAsc(Long menuId);

    Optional<MenuItemImageEntity> findFirstByMenuIdAndPrimaryImageTrue(Long menuId);

    void deleteByMenuId(Long menuId);

}
