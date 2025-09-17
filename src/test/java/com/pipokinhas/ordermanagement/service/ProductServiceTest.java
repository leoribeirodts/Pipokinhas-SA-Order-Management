package com.pipokinhas.ordermanagement.service;

import com.pipokinhas.ordermanagement.dto.ProductRequestDTO;
import com.pipokinhas.ordermanagement.dto.ProductResponseDTO;
import com.pipokinhas.ordermanagement.entity.Product;
import com.pipokinhas.ordermanagement.exception.InsufficientStockException;
import com.pipokinhas.ordermanagement.exception.ProductNotFoundException;
import com.pipokinhas.ordermanagement.repository.ProductRepository;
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

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ProductService productService;

    private ProductRequestDTO productRequestDTO;
    private Product product;
    private ProductResponseDTO productResponseDTO;

    @BeforeEach
    void setUp() {
        productRequestDTO = new ProductRequestDTO();
        productRequestDTO.setName("Test Product");
        productRequestDTO.setDescription("Test Description");
        productRequestDTO.setPrice(new BigDecimal("99.99"));
        productRequestDTO.setStock(10);

        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setDescription("Test Description");
        product.setPrice(new BigDecimal("99.99"));
        product.setStock(10);

        productResponseDTO = new ProductResponseDTO();
        productResponseDTO.setId(1L);
        productResponseDTO.setName("Test Product");
        productResponseDTO.setDescription("Test Description");
        productResponseDTO.setPrice(new BigDecimal("99.99"));
        productResponseDTO.setStock(10);
    }

    @Test
    void createProduct_ShouldReturnProductResponseDTO_WhenValidData() {
        // Given
        when(modelMapper.map(productRequestDTO, Product.class)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(product);
        when(modelMapper.map(product, ProductResponseDTO.class)).thenReturn(productResponseDTO);

        // When
        ProductResponseDTO result = productService.createProduct(productRequestDTO);

        // Then
        assertNotNull(result);
        assertEquals(productResponseDTO.getId(), result.getId());
        assertEquals(productResponseDTO.getName(), result.getName());
        assertEquals(productResponseDTO.getPrice(), result.getPrice());
        verify(productRepository).save(product);
    }

    @Test
    void findProductById_ShouldReturnProductResponseDTO_WhenProductExists() {
        // Given
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(modelMapper.map(product, ProductResponseDTO.class)).thenReturn(productResponseDTO);

        // When
        ProductResponseDTO result = productService.findProductById(productId);

        // Then
        assertNotNull(result);
        assertEquals(productResponseDTO.getId(), result.getId());
        assertEquals(productResponseDTO.getName(), result.getName());
        verify(productRepository).findById(productId);
    }

    @Test
    void findProductById_ShouldThrowProductNotFoundException_WhenProductNotExists() {
        // Given
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ProductNotFoundException.class, () -> {
            productService.findProductById(productId);
        });

        verify(productRepository).findById(productId);
    }

    @Test
    void findAllProducts_ShouldReturnPageOfProducts() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(Arrays.asList(product));
        when(productRepository.findAll(pageable)).thenReturn(productPage);
        when(modelMapper.map(product, ProductResponseDTO.class)).thenReturn(productResponseDTO);

        // When
        Page<ProductResponseDTO> result = productService.findAllProducts(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(productResponseDTO.getName(), result.getContent().get(0).getName());
        verify(productRepository).findAll(pageable);
    }

    @Test
    void findAvailableProducts_ShouldReturnAvailableProducts() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(Arrays.asList(product));
        when(productRepository.findAvailableProducts(pageable)).thenReturn(productPage);
        when(modelMapper.map(product, ProductResponseDTO.class)).thenReturn(productResponseDTO);

        // When
        Page<ProductResponseDTO> result = productService.findAvailableProducts(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository).findAvailableProducts(pageable);
    }

    @Test
    void updateProduct_ShouldReturnUpdatedProduct_WhenValidData() {
        // Given
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        doAnswer(invocation -> invocation.getArgument(1)).when(modelMapper).map(any(ProductRequestDTO.class), any(Product.class));
        when(productRepository.save(product)).thenReturn(product);
        when(modelMapper.map(product, ProductResponseDTO.class)).thenReturn(productResponseDTO);

        // When
        ProductResponseDTO result = productService.updateProduct(productId, productRequestDTO);

        // Then
        assertNotNull(result);
        assertEquals(productResponseDTO.getId(), result.getId());
        verify(productRepository).findById(productId);
        verify(productRepository).save(product);
    }

    @Test
    void updateProduct_ShouldThrowException_WhenProductNotFound() {
        // Given
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ProductNotFoundException.class, () -> {
            productService.updateProduct(productId, productRequestDTO);
        });

        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void deleteProduct_ShouldDeleteProduct_WhenProductExists() {
        // Given
        Long productId = 1L;
        when(productRepository.existsById(productId)).thenReturn(true);

        // When
        productService.deleteProduct(productId);

        // Then
        verify(productRepository).existsById(productId);
        verify(productRepository).deleteById(productId);
    }

    @Test
    void deleteProduct_ShouldThrowProductNotFoundException_WhenProductNotExists() {
        // Given
        Long productId = 1L;
        when(productRepository.existsById(productId)).thenReturn(false);

        // When & Then
        assertThrows(ProductNotFoundException.class, () -> {
            productService.deleteProduct(productId);
        });

        verify(productRepository).existsById(productId);
        verify(productRepository, never()).deleteById(productId);
    }

    @Test
    void updateStock_ShouldUpdateStock_WhenSufficientStock() {
        // Given
        Long productId = 1L;
        Integer quantityToReduce = 5;
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        productService.updateStock(productId, quantityToReduce);

        // Then
        verify(productRepository).findById(productId);
        verify(productRepository).save(product);
        assertEquals(5, product.getStock());
    }

    @Test
    void updateStock_ShouldThrowInsufficientStockException_WhenInsufficientStock() {
        // Given
        Long productId = 1L;
        Integer quantityToReduce = 15;
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        // When & Then
        assertThrows(InsufficientStockException.class, () -> {
            productService.updateStock(productId, quantityToReduce);
        });

        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateStock_ShouldThrowProductNotFoundException_WhenProductNotExists() {
        // Given
        Long productId = 1L;
        Integer quantityToReduce = 5;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ProductNotFoundException.class, () -> {
            productService.updateStock(productId, quantityToReduce);
        });

        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }
}