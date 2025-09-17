package com.pipokinhas.ordermanagement.service;

import com.pipokinhas.ordermanagement.dto.CustomerRequestDTO;
import com.pipokinhas.ordermanagement.dto.CustomerResponseDTO;
import com.pipokinhas.ordermanagement.entity.Customer;
import com.pipokinhas.ordermanagement.exception.CustomerNotFoundException;
import com.pipokinhas.ordermanagement.exception.DuplicateEmailException;
import com.pipokinhas.ordermanagement.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private CustomerService customerService;

    private CustomerRequestDTO customerRequestDTO;
    private Customer customer;
    private CustomerResponseDTO customerResponseDTO;

    @BeforeEach
    void setUp() {
        customerRequestDTO = new CustomerRequestDTO();
        customerRequestDTO.setName("John Doe");
        customerRequestDTO.setEmail("john@email.com");
        customerRequestDTO.setCpf("12345678901");
        customerRequestDTO.setBirthDate(LocalDate.of(1990, 1, 1));

        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john@email.com");
        customer.setCpf("12345678901");
        customer.setBirthDate(LocalDate.of(1990, 1, 1));

        customerResponseDTO = new CustomerResponseDTO();
        customerResponseDTO.setId(1L);
        customerResponseDTO.setName("John Doe");
        customerResponseDTO.setEmail("john@email.com");
        customerResponseDTO.setCpf("12345678901");
        customerResponseDTO.setBirthDate(LocalDate.of(1990, 1, 1));
    }

    @Test
    void createCustomer_ShouldReturnCustomerResponseDTO_WhenValidData() {
        // Given
        when(customerRepository.existsByEmail(customerRequestDTO.getEmail())).thenReturn(false);
        when(modelMapper.map(customerRequestDTO, Customer.class)).thenReturn(customer);
        when(customerRepository.save(customer)).thenReturn(customer);
        when(modelMapper.map(customer, CustomerResponseDTO.class)).thenReturn(customerResponseDTO);

        // When
        CustomerResponseDTO result = customerService.createCustomer(customerRequestDTO);

        // Then
        assertNotNull(result);
        assertEquals(customerResponseDTO.getId(), result.getId());
        assertEquals(customerResponseDTO.getName(), result.getName());
        assertEquals(customerResponseDTO.getEmail(), result.getEmail());
        verify(customerRepository).existsByEmail(customerRequestDTO.getEmail());
        verify(customerRepository).save(customer);
    }

    @Test
    void createCustomer_ShouldThrowDuplicateEmailException_WhenEmailExists() {
        // Given
        when(customerRepository.existsByEmail(customerRequestDTO.getEmail())).thenReturn(true);

        // When & Then
        assertThrows(DuplicateEmailException.class, () -> {
            customerService.createCustomer(customerRequestDTO);
        });

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void findCustomerById_ShouldReturnCustomerResponseDTO_WhenCustomerExists() {
        // Given
        Long customerId = 1L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(modelMapper.map(customer, CustomerResponseDTO.class)).thenReturn(customerResponseDTO);

        // When
        CustomerResponseDTO result = customerService.findCustomerById(customerId);

        // Then
        assertNotNull(result);
        assertEquals(customerResponseDTO.getId(), result.getId());
        assertEquals(customerResponseDTO.getName(), result.getName());
        verify(customerRepository).findById(customerId);
    }

    @Test
    void findCustomerById_ShouldThrowCustomerNotFoundException_WhenCustomerNotExists() {
        // Given
        Long customerId = 1L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(CustomerNotFoundException.class, () -> {
            customerService.findCustomerById(customerId);
        });

        verify(customerRepository).findById(customerId);
    }

    @Test
    void findAllCustomers_ShouldReturnPageOfCustomers() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Customer> customerPage = new PageImpl<>(Arrays.asList(customer));
        when(customerRepository.findAll(pageable)).thenReturn(customerPage);
        when(modelMapper.map(customer, CustomerResponseDTO.class)).thenReturn(customerResponseDTO);

        // When
        Page<CustomerResponseDTO> result = customerService.findAllCustomers(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(customerResponseDTO.getName(), result.getContent().get(0).getName());
        verify(customerRepository).findAll(pageable);
    }

    @Test
    void updateCustomer_ShouldReturnUpdatedCustomer_WhenValidData() {
        // Given
        Long customerId = 1L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        doAnswer(invocation -> invocation.getArgument(1)).when(modelMapper).map(any(CustomerRequestDTO.class), any(Customer.class));
        when(customerRepository.save(customer)).thenReturn(customer);
        when(modelMapper.map(customer, CustomerResponseDTO.class)).thenReturn(customerResponseDTO);

        // When
        CustomerResponseDTO result = customerService.updateCustomer(customerId, customerRequestDTO);

        // Then
        assertNotNull(result);
        assertEquals(customerResponseDTO.getId(), result.getId());
        verify(customerRepository).findById(customerId);
        verify(customerRepository).save(customer);
    }

    @Test
    void updateCustomer_ShouldThrowException_WhenCustomerNotFound() {
        // Given
        Long customerId = 1L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(CustomerNotFoundException.class, () -> {
            customerService.updateCustomer(customerId, customerRequestDTO);
        });

        verify(customerRepository).findById(customerId);
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void deleteCustomer_ShouldDeleteCustomer_WhenCustomerExists() {
        // Given
        Long customerId = 1L;
        when(customerRepository.existsById(customerId)).thenReturn(true);

        // When
        customerService.deleteCustomer(customerId);

        // Then
        verify(customerRepository).existsById(customerId);
        verify(customerRepository).deleteById(customerId);
    }

    @Test
    void deleteCustomer_ShouldThrowCustomerNotFoundException_WhenCustomerNotExists() {
        // Given
        Long customerId = 1L;
        when(customerRepository.existsById(customerId)).thenReturn(false);

        // When & Then
        assertThrows(CustomerNotFoundException.class, () -> {
            customerService.deleteCustomer(customerId);
        });

        verify(customerRepository).existsById(customerId);
        verify(customerRepository, never()).deleteById(customerId);
    }
}