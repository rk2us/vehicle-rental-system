package com.scaler.vehiclerental.service;

import com.scaler.vehiclerental.dto.CustomerRequestDTO;
import com.scaler.vehiclerental.dto.CustomerResponseDTO;
import com.scaler.vehiclerental.entity.Customer;
import com.scaler.vehiclerental.exception.ResourceNotFoundException;
import com.scaler.vehiclerental.mapper.CustomerMapper;
import com.scaler.vehiclerental.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CustomerRequestDTO customerRequestDTO;
    private CustomerResponseDTO customerResponseDTO;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhone("1234567890");

        customerRequestDTO = new CustomerRequestDTO();
        customerRequestDTO.setName("John Doe");
        customerRequestDTO.setEmail("john.doe@example.com");
        customerRequestDTO.setPhone("1234567890");

        customerResponseDTO = new CustomerResponseDTO();
        customerResponseDTO.setId(1L);
        customerResponseDTO.setName("John Doe");
        customerResponseDTO.setEmail("john.doe@example.com");
        customerResponseDTO.setPhone("1234567890");
    }

    @Test
    @DisplayName("should register a new customer successfully")
    void shouldRegisterCustomerSuccessfully() {
        // Arrange
        when(customerMapper.toEntity(any(CustomerRequestDTO.class))).thenReturn(customer);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);
        when(customerMapper.toResponseDTO(any(Customer.class))).thenReturn(customerResponseDTO);

        // Act
        CustomerResponseDTO result = customerService.registerCustomer(customerRequestDTO);

        // Assert
        assertNotNull(result);
        assertEquals(customerResponseDTO.getId(), result.getId());
        verify(customerRepository, times(1)).save(customer);
    }

    @Test
    @DisplayName("should throw IllegalArgumentException when registering a null customer request")
    void shouldThrowIllegalArgumentExceptionWhenRegisteringNullCustomerRequest() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> customerService.registerCustomer(null));
        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("should throw DataIntegrityViolationException when email already exists")
    void shouldThrowDataIntegrityViolationExceptionWhenEmailExists() {
        // Arrange
        when(customerMapper.toEntity(any(CustomerRequestDTO.class))).thenReturn(customer);
        when(customerRepository.save(any(Customer.class))).thenThrow(DataIntegrityViolationException.class);

        // Act & Assert
        assertThrows(DataIntegrityViolationException.class, () -> customerService.registerCustomer(customerRequestDTO));
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("should return all customers successfully")
    void shouldReturnAllCustomersSuccessfully() {
        // Arrange
        when(customerRepository.findAll()).thenReturn(Arrays.asList(customer));
        when(customerMapper.toResponseDTO(any(Customer.class))).thenReturn(customerResponseDTO);

        // Act
        List<CustomerResponseDTO> result = customerService.getAllCustomers();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("should return customer by ID successfully")
    void shouldReturnCustomerByIdSuccessfully() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerMapper.toResponseDTO(any(Customer.class))).thenReturn(customerResponseDTO);

        // Act
        CustomerResponseDTO result = customerService.getCustomerById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(customerResponseDTO.getId(), result.getId());
        verify(customerRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when customer by ID does not exist")
    void shouldThrowResourceNotFoundExceptionWhenCustomerByIdDoesNotExist() {
        // Arrange
        when(customerRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> customerService.getCustomerById(99L));
        verify(customerRepository, times(1)).findById(99L);
    }
}
