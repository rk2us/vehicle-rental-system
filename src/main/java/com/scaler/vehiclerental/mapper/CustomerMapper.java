package com.scaler.vehiclerental.mapper;

import com.scaler.vehiclerental.dto.CustomerRequestDTO;
import com.scaler.vehiclerental.dto.CustomerResponseDTO;
import com.scaler.vehiclerental.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    CustomerResponseDTO toResponseDTO(Customer customer);

    @Mapping(target = "id", ignore = true)
    Customer toEntity(CustomerRequestDTO customerRequestDTO);
}
