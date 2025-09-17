package com.pipokinhas.ordermanagement.service;

import com.pipokinhas.ordermanagement.dto.*;
import com.pipokinhas.ordermanagement.entity.Customer;
import com.pipokinhas.ordermanagement.entity.Order;
import com.pipokinhas.ordermanagement.entity.OrderItem;
import com.pipokinhas.ordermanagement.entity.Product;
import com.pipokinhas.ordermanagement.exception.CustomerNotFoundException;
import com.pipokinhas.ordermanagement.exception.OrderNotFoundException;
import com.pipokinhas.ordermanagement.exception.ProductNotFoundException;
import com.pipokinhas.ordermanagement.repository.CustomerRepository;
import com.pipokinhas.ordermanagement.repository.OrderRepository;
import com.pipokinhas.ordermanagement.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final ModelMapper modelMapper;

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository,
                        ProductService productService,
                        ModelMapper modelMapper) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.productService = productService;
        this.modelMapper = modelMapper;
    }

    public OrderResponseDTO createOrder(OrderRequestDTO orderRequestDTO) {
        Customer customer = customerRepository.findById(orderRequestDTO.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + orderRequestDTO.getCustomerId()));

        Order order = new Order(customer);
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequestDTO itemRequest : orderRequestDTO.getOrderItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + itemRequest.getProductId()));

            // Validate stock availability
            productService.updateStock(product.getId(), itemRequest.getQuantity());

            OrderItem orderItem = new OrderItem(order, product, itemRequest.getQuantity(), product.getPrice());
            orderItems.add(orderItem);
            totalAmount = totalAmount.add(orderItem.getTotalPrice());
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);
        return modelMapper.map(savedOrder, OrderResponseDTO.class);
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO findOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        return modelMapper.map(order, OrderResponseDTO.class);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> findAllOrders(Pageable pageable) {
        Page<Order> orders = orderRepository.findAll(pageable);
        return orders.map(order -> modelMapper.map(order, OrderResponseDTO.class));
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> findOrdersByCustomer(Long customerId, Pageable pageable) {
        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException("Customer not found with id: " + customerId);
        }

        Page<Order> orders = orderRepository.findByCustomerId(customerId, pageable);
        return orders.map(order -> modelMapper.map(order, OrderResponseDTO.class));
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> findOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Page<Order> orders = orderRepository.findByOrderDateBetween(startDate, endDate, pageable);
        return orders.map(order -> modelMapper.map(order, OrderResponseDTO.class));
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> findOrdersByCustomerAndDateRange(Long customerId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException("Customer not found with id: " + customerId);
        }

        Page<Order> orders = orderRepository.findByCustomerIdAndOrderDateBetween(customerId, startDate, endDate, pageable);
        return orders.map(order -> modelMapper.map(order, OrderResponseDTO.class));
    }
}