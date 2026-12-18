package com.restaurant.system.mapper;

import com.restaurant.system.dto.request.AddressRequest;
import com.restaurant.system.dto.response.AddressResponse;
import com.restaurant.system.entity.AddressEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AddressMapper {

    public AddressEntity toEntity(AddressRequest request) {
        return AddressEntity.builder()
                .name(request.getName().trim())
                .description(normalizeDescription(request.getDescription()))
                .build();
    }

    public void updateEntity(AddressEntity entity, AddressRequest request) {
        entity.setName(request.getName().trim());
        entity.setDescription(normalizeDescription(request.getDescription()));
    }

    private String normalizeDescription(String description) {
        return description == null ? null : description.trim();
    }

    public AddressResponse toResponse(AddressEntity entity) {
        return new AddressResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getTables() == null ? 0 : entity.getTables().size());
    }

    public List<AddressResponse> toResponseList(List<AddressEntity> entities) {
        return entities.stream().map(this::toResponse).toList();
    }
}