package com.pipokinhas.ordermanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipokinhas.ordermanagement.dto.ProductRequestDTO;
import com.pipokinhas.ordermanagement.entity.Product;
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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class ProductControllerIntegrationTest {

    @Autowired
    private WebApplicationContext wac;

    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductRequestDTO productRequestDTO;

    @BeforeEach
    void setUp() {
        // Initialize MockMvc from WebApplicationContext to ensure a valid MockMvc
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.wac)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
        productRepository.deleteAll();

        productRequestDTO = new ProductRequestDTO();
        productRequestDTO.setName("Test Product");
        productRequestDTO.setDescription("Test Description");
        productRequestDTO.setPrice(new BigDecimal("99.99"));
        productRequestDTO.setStock(10);
    }

    @Test
    @WithMockUser
    void createProduct_ShouldReturnCreated_WhenValidData() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.description").value("Test Description"))
                .andExpect(jsonPath("$.price").value(99.99))
                .andExpect(jsonPath("$.stock").value(10));
    }

    @Test
    @WithMockUser
    void createProduct_ShouldReturnBadRequest_WhenInvalidPrice() throws Exception {
        productRequestDTO.setPrice(new BigDecimal("-10.00"));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequestDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void createProduct_ShouldReturnBadRequest_WhenNegativeStock() throws Exception {
        productRequestDTO.setStock(-5);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequestDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void createProduct_ShouldReturnBadRequest_WhenEmptyName() throws Exception {
        productRequestDTO.setName("");

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequestDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getProductById_ShouldReturnProduct_WhenExists() throws Exception {
        Product savedProduct = productRepository.save(new Product(
                productRequestDTO.getName(),
                productRequestDTO.getDescription(),
                productRequestDTO.getPrice(),
                productRequestDTO.getStock()
        ));

        mockMvc.perform(get("/api/products/{id}", savedProduct.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedProduct.getId()))
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(99.99));
    }

    @Test
    @WithMockUser
    void getProductById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Product Not Found"));
    }

    @Test
    @WithMockUser
    void getAllProducts_ShouldReturnPaginatedList() throws Exception {
        // Create test products
        productRepository.save(new Product("Product 1", "Description 1", new BigDecimal("100.00"), 5));
        productRepository.save(new Product("Product 2", "Description 2", new BigDecimal("200.00"), 10));

        mockMvc.perform(get("/api/products")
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
    void getAvailableProducts_ShouldReturnOnlyProductsWithStock() throws Exception {
        // Create products with different stock levels
        productRepository.save(new Product("Available Product", "Description", new BigDecimal("100.00"), 5));
        productRepository.save(new Product("Out of Stock Product", "Description", new BigDecimal("200.00"), 0));

        mockMvc.perform(get("/api/products/available")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name").value("Available Product"))
                .andExpect(jsonPath("$.content[0].stock").value(5));
    }

    @Test
    @WithMockUser
    void updateProduct_ShouldReturnUpdatedProduct_WhenValidData() throws Exception {
        Product savedProduct = productRepository.save(new Product(
                "Original Product",
                "Original Description",
                new BigDecimal("50.00"),
                15
        ));

        ProductRequestDTO updateRequest = new ProductRequestDTO();
        updateRequest.setName("Updated Product");
        updateRequest.setDescription("Updated Description");
        updateRequest.setPrice(new BigDecimal("75.00"));
        updateRequest.setStock(20);

        mockMvc.perform(put("/api/products/{id}", savedProduct.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Product"))
                .andExpect(jsonPath("$.description").value("Updated Description"))
                .andExpect(jsonPath("$.price").value(75.00))
                .andExpect(jsonPath("$.stock").value(20));
    }

    @Test
    @WithMockUser
    void updateProduct_ShouldReturnNotFound_WhenProductNotExists() throws Exception {
        mockMvc.perform(put("/api/products/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequestDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deleteProduct_ShouldReturnNoContent_WhenProductExists() throws Exception {
        Product savedProduct = productRepository.save(new Product(
                productRequestDTO.getName(),
                productRequestDTO.getDescription(),
                productRequestDTO.getPrice(),
                productRequestDTO.getStock()
        ));

        mockMvc.perform(delete("/api/products/{id}", savedProduct.getId()))
                .andExpect(status().isNoContent());

        // Verify product was deleted
        mockMvc.perform(get("/api/products/{id}", savedProduct.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deleteProduct_ShouldReturnNotFound_WhenProductNotExists() throws Exception {
        mockMvc.perform(delete("/api/products/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void createProduct_ShouldReturnUnauthorized_WhenNoAuthentication() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequestDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void createProduct_ShouldHandleNullDescription() throws Exception {
        productRequestDTO.setDescription(null);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.description").isEmpty());
    }

    @Test
    @WithMockUser
    void getAllProducts_ShouldRespectPagination() throws Exception {
        // Create more products than page size
        for (int i = 1; i <= 15; i++) {
            productRepository.save(new Product(
                    "Product " + i,
                    "Description " + i,
                    new BigDecimal("10.00"),
                    i
            ));
        }

        // Test first page
        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.totalElements").value(15))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        // Test second page
        mockMvc.perform(get("/api/products")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(false));

        // Test last page
        mockMvc.perform(get("/api/products")
                        .param("page", "2")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));
    }
}