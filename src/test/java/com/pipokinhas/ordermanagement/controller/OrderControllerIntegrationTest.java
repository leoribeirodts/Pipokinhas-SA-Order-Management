package com.pipokinhas.ordermanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipokinhas.ordermanagement.dto.OrderItemRequestDTO;
import com.pipokinhas.ordermanagement.dto.OrderRequestDTO;
import com.pipokinhas.ordermanagement.entity.Customer;
import com.pipokinhas.ordermanagement.entity.Product;
import com.pipokinhas.ordermanagement.repository.CustomerRepository;
import com.pipokinhas.ordermanagement.repository.OrderRepository;
import com.pipokinhas.ordermanagement.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class OrderControllerIntegrationTest {

    @Autowired
    private WebApplicationContext wac;

    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Customer customer;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        // Initialize MockMvc from WebApplicationContext to ensure a valid MockMvc instance
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.wac)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        // Clean repositories
        orderRepository.deleteAll();
        customerRepository.deleteAll();
        productRepository.deleteAll();

        // Create test customer
        customer = customerRepository.save(new Customer(
                "John Doe",
                "john@email.com",
                // Use a valid sample CPF so bean validation passes during persistence
                "52998224725",
                LocalDate.of(1990, 1, 1)
        ));

        // Create test products
        product1 = productRepository.save(new Product(
                "Product 1",
                "Description 1",
                new BigDecimal("100.00"),
                10
        ));

        product2 = productRepository.save(new Product(
                "Product 2",
                "Description 2",
                new BigDecimal("200.00"),
                5
        ));
    }

    @Test
    @WithMockUser
    void createOrder_ShouldReturnCreated_WhenValidData() throws Exception {
        OrderItemRequestDTO item1 = new OrderItemRequestDTO();
        item1.setProductId(product1.getId());
        item1.setQuantity(2);

        OrderItemRequestDTO item2 = new OrderItemRequestDTO();
        item2.setProductId(product2.getId());
        item2.setQuantity(1);

        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(customer.getId());
        orderRequest.setOrderItems(Arrays.asList(item1, item2));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customer.id").value(customer.getId()))
                .andExpect(jsonPath("$.orderItems", hasSize(2)))
                .andExpect(jsonPath("$.totalAmount").value(400.00)) // (100*2) + (200*1)
                .andExpect(jsonPath("$.orderItems[0].quantity").value(2))
                .andExpect(jsonPath("$.orderItems[1].quantity").value(1));

        // Verify stock was updated
        Product updatedProduct1 = productRepository.findById(product1.getId()).orElseThrow();
        Product updatedProduct2 = productRepository.findById(product2.getId()).orElseThrow();

        assert updatedProduct1.getStock() == 8; // 10 - 2
        assert updatedProduct2.getStock() == 4; // 5 - 1
    }

    @Test
    @WithMockUser
    void createOrder_ShouldReturnBadRequest_WhenCustomerNotFound() throws Exception {
        OrderItemRequestDTO item = new OrderItemRequestDTO();
        item.setProductId(product1.getId());
        item.setQuantity(1);

        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(999L); // Non-existent customer
        orderRequest.setOrderItems(Arrays.asList(item));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Customer Not Found"));
    }

    @Test
    @WithMockUser
    void createOrder_ShouldReturnBadRequest_WhenProductNotFound() throws Exception {
        OrderItemRequestDTO item = new OrderItemRequestDTO();
        item.setProductId(999L); // Non-existent product
        item.setQuantity(1);

        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(customer.getId());
        orderRequest.setOrderItems(Arrays.asList(item));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Product Not Found"));
    }

    @Test
    @WithMockUser
    void createOrder_ShouldReturnBadRequest_WhenInsufficientStock() throws Exception {
        OrderItemRequestDTO item = new OrderItemRequestDTO();
        item.setProductId(product1.getId());
        item.setQuantity(15); // More than available stock (10)

        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(customer.getId());
        orderRequest.setOrderItems(Arrays.asList(item));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Insufficient Stock"));

        // Verify stock was not changed
        Product unchangedProduct = productRepository.findById(product1.getId()).orElseThrow();
        assert unchangedProduct.getStock() == 10;
    }

    @Test
    @WithMockUser
    void createOrder_ShouldReturnBadRequest_WhenInvalidData() throws Exception {
        // Order without items
        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(customer.getId());
        orderRequest.setOrderItems(Arrays.asList()); // Empty items

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getOrdersByCustomer_ShouldReturnOrders_WhenCustomerExists() throws Exception {
        // Create an order first
        OrderItemRequestDTO item = new OrderItemRequestDTO();
        item.setProductId(product1.getId());
        item.setQuantity(1);

        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(customer.getId());
        orderRequest.setOrderItems(Arrays.asList(item));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated());

        // Now get orders by customer
        mockMvc.perform(get("/api/orders/customer/{customerId}", customer.getId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].customer.id").value(customer.getId()));
    }

    @Test
    @WithMockUser
    void getOrdersByCustomer_ShouldReturnNotFound_WhenCustomerNotExists() throws Exception {
        mockMvc.perform(get("/api/orders/customer/{customerId}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Customer Not Found"));
    }

    @Test
    @WithMockUser
    void getOrdersByDateRange_ShouldReturnOrders() throws Exception {
        // Create an order first
        OrderItemRequestDTO item = new OrderItemRequestDTO();
        item.setProductId(product1.getId());
        item.setQuantity(1);

        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(customer.getId());
        orderRequest.setOrderItems(Arrays.asList(item));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated());

        // Set the order date explicitly to a date within our test range
        orderRepository.findAll().forEach(order -> {
            order.setOrderDate(LocalDateTime.of(2024, 6, 1, 12, 0));
            orderRepository.save(order);
        });

        // Get orders by date range
        mockMvc.perform(get("/api/orders/date-range")
                        .param("startDate", "2024-01-01T00:00:00")
                        .param("endDate", "2024-12-31T23:59:59")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void createOrder_ShouldReturnUnauthorized_WhenNoAuthentication() throws Exception {
        OrderItemRequestDTO item = new OrderItemRequestDTO();
        item.setProductId(product1.getId());
        item.setQuantity(1);

        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(customer.getId());
        orderRequest.setOrderItems(Arrays.asList(item));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isUnauthorized());
    }
}