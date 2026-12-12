package com.restaurant.system.service;

import com.restaurant.system.dto.request.MenuItemRequest;
import com.restaurant.system.dto.response.MenuItemResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MenuItemService {

    List<MenuItemResponse> menuItems(Long categoryId, boolean includeUnavailable);

    MenuItemResponse getMenuItem(Long id, boolean includeUnavailable);

    MenuItemResponse createMenuItem(MenuItemRequest request, List<MultipartFile> images);

    MenuItemResponse updateMenuItem(Long id, MenuItemRequest request);

    void deleteMenuItem(Long id);

    // images
    MenuItemResponse addImages(Long id, List<MultipartFile> images);

    MenuItemResponse setPrimaryImage(Long id, Long imageId);

    MenuItemResponse deleteImage(Long id, Long imageId);
}
