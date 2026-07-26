package com.scaler.vehiclerental.controller;

import com.scaler.vehiclerental.dto.CustomerRequestDTO;
import com.scaler.vehiclerental.dto.CustomerResponseDTO;
import com.scaler.vehiclerental.service.CustomerService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponseDTO registerCustomer(@Valid @RequestBody CustomerRequestDTO customerRequestDTO) {
        log.info("Received request to register new customer");
        CustomerResponseDTO registeredCustomer = customerService.registerCustomer(customerRequestDTO);
        log.info("Successfully registered new customer with id: {}", registeredCustomer.getId());
        return registeredCustomer;
    }

    @GetMapping
    public List<CustomerResponseDTO> getAllCustomers() {
        log.info("Received request to get all customers");
        List<CustomerResponseDTO> customers = customerService.getAllCustomers();
        log.info("Found {} customers", customers.size());
        return customers;
    }

    @GetMapping("/{id}")
    public CustomerResponseDTO getCustomerById(@PathVariable Long id) {
        log.info("Received request to get customer by id: {}", id);
        CustomerResponseDTO customer = customerService.getCustomerById(id);
        log.info("Found customer with id: {}", id);
        return customer;
    }
}
