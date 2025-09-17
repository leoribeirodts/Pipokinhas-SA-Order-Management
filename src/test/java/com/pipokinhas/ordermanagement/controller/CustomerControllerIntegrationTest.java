package com.pipokinhas.ordermanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipokinhas.ordermanagement.dto.CustomerRequestDTO;
import com.pipokinhas.ordermanagement.entity.Customer;
import com.pipokinhas.ordermanagement.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CustomerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private CustomerRequestDTO customerRequestDTO;

    @BeforeEach
    void setUp() {
        customerRepository.deleteAll();

        customerRequestDTO = new CustomerRequestDTO();
        customerRequestDTO.setName("John Doe");
        customerRequestDTO.setEmail("john@email.com");
        // Use a valid sample CPF so bean validation passes during persistence
        customerRequestDTO.setCpf("52998224725");
        customerRequestDTO.setBirthDate(LocalDate.of(1990, 1, 1));
    }

    @Test
    @WithMockUser
    void createCustomer_ShouldReturnCreated_WhenValidData() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john@email.com"))
                .andExpect(jsonPath("$.cpf").value("52998224725"));
    }

    @Test
    @WithMockUser
    void createCustomer_ShouldReturnBadRequest_WhenInvalidEmail() throws Exception {
        customerRequestDTO.setEmail("invalid-email");

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerRequestDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void createCustomer_ShouldReturnBadRequest_WhenEmptyName() throws Exception {
        customerRequestDTO.setName("");

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerRequestDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void createCustomer_ShouldReturnBadRequest_WhenFutureBirthDate() throws Exception {
        customerRequestDTO.setBirthDate(LocalDate.now().plusDays(1));

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerRequestDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getCustomerById_ShouldReturnCustomer_WhenExists() throws Exception {
        Customer savedCustomer = customerRepository.save(new Customer(
                customerRequestDTO.getName(),
                customerRequestDTO.getEmail(),
                customerRequestDTO.getCpf(),
                customerRequestDTO.getBirthDate()
        ));

        mockMvc.perform(get("/api/customers/{id}", savedCustomer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedCustomer.getId()))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john@email.com"));
    }

    @Test
    @WithMockUser
    void getCustomerById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(get("/api/customers/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Customer Not Found"));
    }

    @Test
    @WithMockUser
    void getAllCustomers_ShouldReturnPaginatedList() throws Exception {
        // Create test customers
        customerRepository.save(new Customer("John Doe", "john@email.com", "52998224725", LocalDate.of(1990, 1, 1)));
        // Use a different valid CPF for the second customer
        customerRepository.save(new Customer("Jane Smith", "jane@email.com", "11144477735", LocalDate.of(1992, 5, 15)));

        mockMvc.perform(get("/api/customers")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].name").exists())
                .andExpect(jsonPath("$.content[1].name").exists());
    }

    @Test
    @WithMockUser
    void getAllCustomers_ShouldReturnEmptyPage_WhenNoCustomers() throws Exception {
        mockMvc.perform(get("/api/customers")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @WithMockUser
    void updateCustomer_ShouldReturnUpdatedCustomer_WhenValidData() throws Exception {
        Customer savedCustomer = customerRepository.save(new Customer(
                "John Doe",
                "john@email.com",
                "52998224725",
                LocalDate.of(1990, 1, 1)
        ));

        CustomerRequestDTO updateRequest = new CustomerRequestDTO();
        updateRequest.setName("John Updated");
        updateRequest.setEmail("john.updated@email.com");
        updateRequest.setCpf("52998224725");
        updateRequest.setBirthDate(LocalDate.of(1990, 1, 1));

        mockMvc.perform(put("/api/customers/{id}", savedCustomer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.email").value("john.updated@email.com"));
    }

    @Test
    @WithMockUser
    void updateCustomer_ShouldReturnNotFound_WhenCustomerNotExists() throws Exception {
        mockMvc.perform(put("/api/customers/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerRequestDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void createCustomer_ShouldReturnConflict_WhenEmailAlreadyExists() throws Exception {
        // Create first customer
        customerRepository.save(new Customer(
                "Jane Doe",
                "john@email.com",
                "11144477735",
                LocalDate.of(1992, 5, 10)
        ));

        // Try to create another customer with same email
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerRequestDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Duplicate Email"));
    }

    @Test
    @WithMockUser
    void deleteCustomer_ShouldReturnNoContent_WhenCustomerExists() throws Exception {
        Customer savedCustomer = customerRepository.save(new Customer(
                customerRequestDTO.getName(),
                customerRequestDTO.getEmail(),
                customerRequestDTO.getCpf(),
                customerRequestDTO.getBirthDate()
        ));

        mockMvc.perform(delete("/api/customers/{id}", savedCustomer.getId()))
                .andExpect(status().isNoContent());

        // Verify customer was deleted
        mockMvc.perform(get("/api/customers/{id}", savedCustomer.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deleteCustomer_ShouldReturnNotFound_WhenCustomerNotExists() throws Exception {
        mockMvc.perform(delete("/api/customers/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void createCustomer_ShouldReturnUnauthorized_WhenNoAuthentication() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerRequestDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getCustomers_ShouldReturnUnauthorized_WhenNoAuthentication() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized());
    }
}