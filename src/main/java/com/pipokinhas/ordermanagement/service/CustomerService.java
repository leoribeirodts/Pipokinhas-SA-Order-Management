package com.pipokinhas.ordermanagement.service;

import com.pipokinhas.ordermanagement.dto.CustomerRequestDTO;
import com.pipokinhas.ordermanagement.dto.CustomerResponseDTO;
import com.pipokinhas.ordermanagement.entity.Customer;
import com.pipokinhas.ordermanagement.exception.CustomerNotFoundException;
import com.pipokinhas.ordermanagement.exception.DuplicateEmailException;
import com.pipokinhas.ordermanagement.repository.CustomerRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public CustomerService(CustomerRepository customerRepository, ModelMapper modelMapper) {
        this.customerRepository = customerRepository;
        this.modelMapper = modelMapper;
    }

    public CustomerResponseDTO createCustomer(CustomerRequestDTO customerRequestDTO) {
        validateEmailUniqueness(customerRequestDTO.getEmail());

        Customer customer = modelMapper.map(customerRequestDTO, Customer.class);
        Customer savedCustomer = customerRepository.save(customer);

        return modelMapper.map(savedCustomer, CustomerResponseDTO.class);
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO findCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));

        return modelMapper.map(customer, CustomerResponseDTO.class);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponseDTO> findAllCustomers(Pageable pageable) {
        Page<Customer> customers = customerRepository.findAll(pageable);
        return customers.map(customer -> modelMapper.map(customer, CustomerResponseDTO.class));
    }

    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO customerRequestDTO) {
        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));

        if (!existingCustomer.getEmail().equals(customerRequestDTO.getEmail())) {
            validateEmailUniqueness(customerRequestDTO.getEmail());
        }

        modelMapper.map(customerRequestDTO, existingCustomer);
        Customer updatedCustomer = customerRepository.save(existingCustomer);

        return modelMapper.map(updatedCustomer, CustomerResponseDTO.class);
    }

    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new CustomerNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }

    private void validateEmailUniqueness(String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new DuplicateEmailException("Email already exists: " + email);
        }
    }
}