package com.restaurant.system.service;


import com.restaurant.system.dto.request.AddressRequest;
import com.restaurant.system.dto.response.AddressResponse;

import java.util.List;

public interface AddressService {
    AddressResponse create(AddressRequest request);

    AddressResponse getById(Long id);

    List<AddressResponse> getAll();

    AddressResponse update(Long id, AddressRequest request);

    void delete(Long id);
}

