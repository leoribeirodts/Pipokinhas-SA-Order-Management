package com.pipokinhas.ordermanagement;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipokinhas.ordermanagement.dto.CustomerRequestDTO;
import com.pipokinhas.ordermanagement.dto.CustomerResponseDTO;
import com.pipokinhas.ordermanagement.dto.ProductRequestDTO;
import com.pipokinhas.ordermanagement.dto.ProductResponseDTO;
import com.pipokinhas.ordermanagement.dto.OrderRequestDTO;
import com.pipokinhas.ordermanagement.dto.OrderResponseDTO;
import com.pipokinhas.ordermanagement.dto.OrderItemRequestDTO;
import com.pipokinhas.ordermanagement.repository.CustomerRepository;
import com.pipokinhas.ordermanagement.repository.OrderRepository;
import com.pipokinhas.ordermanagement.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class FullApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        // ensure clean DB for integration test
        orderRepository.deleteAll();
        customerRepository.deleteAll();
        productRepository.deleteAll();
    }

    private String getAuthToken() throws Exception {
        Map<String, String> login = new HashMap<>();
        login.put("username", "admin");
        login.put("password", "admin123");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        return objectMapper.readTree(response).get("token").asText();
    }

    @Test
    public void completeECommerceFlow_ShouldWork() throws Exception {
        String jwtToken = getAuthToken();

        // 1. Create customer
        CustomerRequestDTO customerRequest = new CustomerRequestDTO();
        customerRequest.setName("Integration Test Customer");
        customerRequest.setEmail("testcustomer@example.com");
        // use valid sample CPF to satisfy CPF validator
        customerRequest.setCpf("11144477735");
        customerRequest.setBirthDate(LocalDate.of(1990, 1, 1));

        MvcResult customerResult = mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        CustomerResponseDTO createdCustomer = objectMapper.readValue(
                customerResult.getResponse().getContentAsString(), CustomerResponseDTO.class);

        // 2. Create products
        ProductRequestDTO product1Request = new ProductRequestDTO();
        product1Request.setName("Integration Test Product 1");
        product1Request.setDescription("Description for Integration Test Product 1");
        product1Request.setPrice(new BigDecimal("100.00"));
        product1Request.setStock(10);

        MvcResult product1Result = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product1Request)))
                .andExpect(status().isCreated())
                .andReturn();

        ProductResponseDTO createdProduct1 = objectMapper.readValue(
                product1Result.getResponse().getContentAsString(), ProductResponseDTO.class);

        ProductRequestDTO product2Request = new ProductRequestDTO();
        product2Request.setName("Integration Test Product 2");
        product2Request.setDescription("Description for Integration Test Product 2");
        product2Request.setPrice(new BigDecimal("200.00"));
        product2Request.setStock(5);

        MvcResult product2Result = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product2Request)))
                .andExpect(status().isCreated())
                .andReturn();

        ProductResponseDTO createdProduct2 = objectMapper.readValue(
                product2Result.getResponse().getContentAsString(), ProductResponseDTO.class);

        // 3. Create order
        OrderItemRequestDTO item1 = new OrderItemRequestDTO();
        item1.setProductId(createdProduct1.getId());
        item1.setQuantity(2);

        OrderItemRequestDTO item2 = new OrderItemRequestDTO();
        item2.setProductId(createdProduct2.getId());
        item2.setQuantity(1);

        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(createdCustomer.getId());
        orderRequest.setOrderItems(Arrays.asList(item1, item2));

        MvcResult orderResult = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(400.00))
                .andReturn();

        OrderResponseDTO createdOrder = objectMapper.readValue(
                orderResult.getResponse().getContentAsString(), OrderResponseDTO.class);

        // 4. Assertions: stock updated and order retrievable
        mockMvc.perform(get("/api/products/" + createdProduct1.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(8));

        mockMvc.perform(get("/api/orders/" + createdOrder.getId())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdOrder.getId()));
    }

    @Test
    public void businessValidationFlow_ShouldWork() throws Exception {
        String jwtToken = getAuthToken();

        // create customer
        CustomerRequestDTO customerRequest = new CustomerRequestDTO();
        customerRequest.setName("Validation Customer");
        customerRequest.setEmail("validation@test.com");
        customerRequest.setCpf("52998224725");
        customerRequest.setBirthDate(LocalDate.of(1985, 5, 15));

        mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerRequest)))
                .andExpect(status().isCreated());

        // invalid product
        ProductRequestDTO invalidProduct = new ProductRequestDTO();
        invalidProduct.setName("");
        invalidProduct.setPrice(new BigDecimal("-1"));
        invalidProduct.setStock(-1);

        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidProduct)))
                .andExpect(status().isBadRequest());

        // duplicate email
        CustomerRequestDTO duplicateEmailRequest = new CustomerRequestDTO();
        duplicateEmailRequest.setName("Another Customer");
        duplicateEmailRequest.setEmail("validation@test.com"); // Same email
        duplicateEmailRequest.setCpf("11144477735");
        duplicateEmailRequest.setBirthDate(LocalDate.of(1990, 1, 1));

        mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateEmailRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    public void securityFlow_ShouldWork() throws Exception {
        String jwtToken = getAuthToken();

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/customers")
                        .header("Authorization", "Bearer invalid_token"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/customers")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk());
    }
}
