package com.pipokinhas.ordermanagement.service;

import com.pipokinhas.ordermanagement.dto.*;
import com.pipokinhas.ordermanagement.entity.Customer;
import com.pipokinhas.ordermanagement.entity.Order;
import com.pipokinhas.ordermanagement.entity.Product;
import com.pipokinhas.ordermanagement.exception.CustomerNotFoundException;
import com.pipokinhas.ordermanagement.exception.OrderNotFoundException;
import com.pipokinhas.ordermanagement.exception.ProductNotFoundException;
import com.pipokinhas.ordermanagement.repository.CustomerRepository;
import com.pipokinhas.ordermanagement.repository.OrderRepository;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductService productService;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private OrderService orderService;

    private Customer customer;
    private Product product;
    private Order order;
    private OrderRequestDTO orderRequestDTO;
    private OrderItemRequestDTO orderItemRequestDTO;
    private OrderResponseDTO orderResponseDTO;

    @BeforeEach
    void setUp() {
        // Customer
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john@email.com");
        customer.setCpf("12345678901");
        customer.setBirthDate(LocalDate.of(1990, 1, 1));

        // Product
        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setDescription("Test Description");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(10);

        // Order
        order = new Order();
        order.setId(1L);
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(new BigDecimal("200.00"));

        // OrderItemRequestDTO
        orderItemRequestDTO = new OrderItemRequestDTO();
        orderItemRequestDTO.setProductId(1L);
        orderItemRequestDTO.setQuantity(2);

        // OrderRequestDTO
        orderRequestDTO = new OrderRequestDTO();
        orderRequestDTO.setCustomerId(1L);
        orderRequestDTO.setOrderItems(Arrays.asList(orderItemRequestDTO));

        // OrderResponseDTO
        orderResponseDTO = new OrderResponseDTO();
        orderResponseDTO.setId(1L);
        orderResponseDTO.setTotalAmount(new BigDecimal("200.00"));
    }

    @Test
    void createOrder_ShouldReturnOrderResponseDTO_WhenValidData() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(modelMapper.map(any(Order.class), eq(OrderResponseDTO.class))).thenReturn(orderResponseDTO);

        // When
        OrderResponseDTO result = orderService.createOrder(orderRequestDTO);

        // Then
        assertNotNull(result);
        assertEquals(orderResponseDTO.getId(), result.getId());
        verify(customerRepository).findById(1L);
        verify(productRepository).findById(1L);
        verify(productService).updateStock(1L, 2);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createOrder_ShouldThrowCustomerNotFoundException_WhenCustomerNotExists() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(CustomerNotFoundException.class, () -> {
            orderService.createOrder(orderRequestDTO);
        });

        verify(customerRepository).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_ShouldThrowProductNotFoundException_WhenProductNotExists() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ProductNotFoundException.class, () -> {
            orderService.createOrder(orderRequestDTO);
        });

        verify(customerRepository).findById(1L);
        verify(productRepository).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void findOrderById_ShouldReturnOrderResponseDTO_WhenOrderExists() {
        // Given
        Long orderId = 1L;
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(modelMapper.map(order, OrderResponseDTO.class)).thenReturn(orderResponseDTO);

        // When
        OrderResponseDTO result = orderService.findOrderById(orderId);

        // Then
        assertNotNull(result);
        assertEquals(orderResponseDTO.getId(), result.getId());
        verify(orderRepository).findById(orderId);
    }

    @Test
    void findOrderById_ShouldThrowOrderNotFoundException_WhenOrderNotExists() {
        // Given
        Long orderId = 1L;
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(OrderNotFoundException.class, () -> {
            orderService.findOrderById(orderId);
        });

        verify(orderRepository).findById(orderId);
    }

    @Test
    void findAllOrders_ShouldReturnPageOfOrders() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(order));
        when(orderRepository.findAll(pageable)).thenReturn(orderPage);
        when(modelMapper.map(order, OrderResponseDTO.class)).thenReturn(orderResponseDTO);

        // When
        Page<OrderResponseDTO> result = orderService.findAllOrders(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(orderRepository).findAll(pageable);
    }

    @Test
    void findOrdersByCustomer_ShouldReturnPageOfOrders_WhenCustomerExists() {
        // Given
        Long customerId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(order));
        when(customerRepository.existsById(customerId)).thenReturn(true);
        when(orderRepository.findByCustomerId(customerId, pageable)).thenReturn(orderPage);
        when(modelMapper.map(order, OrderResponseDTO.class)).thenReturn(orderResponseDTO);

        // When
        Page<OrderResponseDTO> result = orderService.findOrdersByCustomer(customerId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(customerRepository).existsById(customerId);
        verify(orderRepository).findByCustomerId(customerId, pageable);
    }

    @Test
    void findOrdersByCustomer_ShouldThrowException_WhenCustomerNotExists() {
        // Given
        Long customerId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        when(customerRepository.existsById(customerId)).thenReturn(false);

        // When & Then
        assertThrows(CustomerNotFoundException.class, () -> {
            orderService.findOrdersByCustomer(customerId, pageable);
        });

        verify(customerRepository).existsById(customerId);
        verify(orderRepository, never()).findByCustomerId(any(), any());
    }

    @Test
    void findOrdersByDateRange_ShouldReturnPageOfOrders() {
        // Given
        LocalDateTime startDate = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 1, 31, 23, 59);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(order));
        when(orderRepository.findByOrderDateBetween(startDate, endDate, pageable)).thenReturn(orderPage);
        when(modelMapper.map(order, OrderResponseDTO.class)).thenReturn(orderResponseDTO);

        // When
        Page<OrderResponseDTO> result = orderService.findOrdersByDateRange(startDate, endDate, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(orderRepository).findByOrderDateBetween(startDate, endDate, pageable);
    }

    @Test
    void findOrdersByCustomerAndDateRange_ShouldReturnPageOfOrders_WhenCustomerExists() {
        // Given
        Long customerId = 1L;
        LocalDateTime startDate = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 1, 31, 23, 59);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(order));
        when(customerRepository.existsById(customerId)).thenReturn(true);
        when(orderRepository.findByCustomerIdAndOrderDateBetween(customerId, startDate, endDate, pageable))
                .thenReturn(orderPage);
        when(modelMapper.map(order, OrderResponseDTO.class)).thenReturn(orderResponseDTO);

        // When
        Page<OrderResponseDTO> result = orderService.findOrdersByCustomerAndDateRange(
                customerId, startDate, endDate, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(customerRepository).existsById(customerId);
        verify(orderRepository).findByCustomerIdAndOrderDateBetween(customerId, startDate, endDate, pageable);
    }

    @Test
    void findOrdersByCustomerAndDateRange_ShouldThrowException_WhenCustomerNotExists() {
        // Given
        Long customerId = 1L;
        LocalDateTime startDate = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 1, 31, 23, 59);
        Pageable pageable = PageRequest.of(0, 10);
        when(customerRepository.existsById(customerId)).thenReturn(false);

        // When & Then
        assertThrows(CustomerNotFoundException.class, () -> {
            orderService.findOrdersByCustomerAndDateRange(customerId, startDate, endDate, pageable);
        });

        verify(customerRepository).existsById(customerId);}}