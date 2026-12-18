package com.restaurant.system.service.implement;

import com.restaurant.system.dto.request.AddressRequest;
import com.restaurant.system.dto.response.AddressResponse;
import com.restaurant.system.entity.AddressEntity;
import com.restaurant.system.exception.BadRequestException;
import com.restaurant.system.exception.ResourceNotFoundException;
import com.restaurant.system.mapper.AddressMapper;
import com.restaurant.system.repository.AddressRepository;
import com.restaurant.system.repository.RestaurantTablesRepository;
import com.restaurant.system.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImplement implements AddressService {
    private final AddressRepository addressRepository;
    private final RestaurantTablesRepository restaurantTablesRepository;
    private final AddressMapper addressMapper;

    @Override
    @Transactional
    public AddressResponse create(AddressRequest request) {
        String name = request.getName().trim();
        if (addressRepository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException("Address already exists");
        }
        AddressEntity address = addressRepository.save(addressMapper.toEntity(request));
        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getById(Long id) {
        return addressMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAll() {
        return addressMapper.toResponseList(addressRepository.findAll());
    }

    @Override
    @Transactional
    public AddressResponse update(Long id, AddressRequest request) {
        AddressEntity address = findOrThrow(id);
        String newName = request.getName().trim();
        if (!address.getName().equalsIgnoreCase(newName)
                && addressRepository.existsByNameIgnoreCase(newName)) {
            throw new BadRequestException("Address already exists");
        }
        addressMapper.updateEntity(address, request);
        return addressMapper.toResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        AddressEntity entity = findOrThrow(id);
        if (restaurantTablesRepository.existsByAddressId(id)) {
            throw new BadRequestException("Cannot delete address that still has tables assigned");
        }
        addressRepository.delete(entity);
    }

    private AddressEntity findOrThrow(Long id) {
        return addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + id));
    }
}
