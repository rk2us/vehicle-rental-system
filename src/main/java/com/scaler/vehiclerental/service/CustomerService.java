package com.scaler.vehiclerental.service;

import com.scaler.vehiclerental.dto.CustomerRequestDTO;
import com.scaler.vehiclerental.dto.CustomerResponseDTO;
import com.scaler.vehiclerental.entity.Customer;
import com.scaler.vehiclerental.exception.ResourceNotFoundException;
import com.scaler.vehiclerental.mapper.CustomerMapper;
import com.scaler.vehiclerental.repository.CustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    @Transactional
    public CustomerResponseDTO registerCustomer(CustomerRequestDTO customerRequestDTO) {
        Assert.notNull(customerRequestDTO, "Customer request cannot be null");
        log.debug("Mapping CustomerRequestDTO to Customer entity");
        Customer customer = customerMapper.toEntity(customerRequestDTO);
        log.debug("Saving new customer to the database");
        Customer savedCustomer = customerRepository.save(customer);
        return customerMapper.toResponseDTO(savedCustomer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> getAllCustomers() {
        log.debug("Fetching all customers from the database");
        return customerRepository.findAll().stream()
                .map(customerMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomerById(Long id) {
        log.debug("Fetching customer with id: {}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        log.debug("Found customer with id: {}. Mapping to DTO.", id);
        return customerMapper.toResponseDTO(customer);
    }
}
