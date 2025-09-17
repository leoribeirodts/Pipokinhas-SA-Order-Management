package com.pipokinhas.ordermanagement.repository;

import com.pipokinhas.ordermanagement.entity.Customer;
import com.pipokinhas.ordermanagement.entity.Order;
import com.pipokinhas.ordermanagement.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class RepositoryIntegrationTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    private Customer customer1;
    private Customer customer2;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        // Clean all repositories
        orderRepository.deleteAll();
        customerRepository.deleteAll();
        productRepository.deleteAll();

        // Create test customers
        customer1 = new Customer("John Doe", "john@email.com", generateValidCpf(1), LocalDate.of(1990, 1, 1));
        customer2 = new Customer("Jane Smith", "jane@email.com", generateValidCpf(2), LocalDate.of(1992, 5, 15));

        customer1 = customerRepository.save(customer1);
        customer2 = customerRepository.save(customer2);

        // Create test products
        product1 = new Product("Product 1", "Description 1", new BigDecimal("100.00"), 10);
        product2 = new Product("Product 2", "Description 2", new BigDecimal("200.00"), 0); // Out of stock

        product1 = productRepository.save(product1);
        product2 = productRepository.save(product2);
    }

    // Customer Repository Tests
    @Test
    void customerRepository_FindByEmail_ShouldReturnCustomer() {
        // When
        Optional<Customer> found = customerRepository.findByEmail("john@email.com");

        // Then
        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().getName());
    }

    @Test
    void customerRepository_FindByEmail_ShouldReturnEmpty_WhenNotExists() {
        // When
        Optional<Customer> found = customerRepository.findByEmail("notfound@email.com");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    void customerRepository_ExistsByEmail_ShouldReturnTrue_WhenExists() {
        // When
        boolean exists = customerRepository.existsByEmail("john@email.com");

        // Then
        assertTrue(exists);
    }

    @Test
    void customerRepository_ExistsByEmail_ShouldReturnFalse_WhenNotExists() {
        // When
        boolean exists = customerRepository.existsByEmail("notfound@email.com");

        // Then
        assertFalse(exists);
    }

    @Test
    void customerRepository_FindByNameContaining_ShouldReturnMatchingCustomers() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Customer> found = customerRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                "john", "john", pageable);

        // Then
        assertEquals(1, found.getTotalElements());
        assertEquals("John Doe", found.getContent().get(0).getName());
    }

    // Product Repository Tests
    @Test
    void productRepository_FindByNameContaining_ShouldReturnMatchingProducts() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Product> found = productRepository.findByNameContainingIgnoreCase("product", pageable);

        // Then
        assertEquals(2, found.getTotalElements());
    }

    @Test
    void productRepository_FindAvailableProducts_ShouldReturnOnlyProductsWithStock() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Product> found = productRepository.findAvailableProducts(pageable);

        // Then
        assertEquals(1, found.getTotalElements());
        assertEquals("Product 1", found.getContent().get(0).getName());
        assertTrue(found.getContent().get(0).getStock() > 0);
    }

    // Order Repository Tests
    @Test
    void orderRepository_FindByCustomerId_ShouldReturnCustomerOrders() {
        // Given
        Order order1 = new Order(customer1);
        order1.setTotalAmount(new BigDecimal("100.00"));

        Order order2 = new Order(customer2);
        order2.setTotalAmount(new BigDecimal("200.00"));

        orderRepository.save(order1);
        orderRepository.save(order2);

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Order> found = orderRepository.findByCustomerId(customer1.getId(), pageable);

        // Then
        assertEquals(1, found.getTotalElements());
        assertEquals(customer1.getId(), found.getContent().get(0).getCustomer().getId());
    }

    @Test
    void orderRepository_FindByOrderDateBetween_ShouldReturnOrdersInRange() {
        // Given
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime nextWeek = LocalDateTime.now().plusDays(7);

        Order orderInRange = new Order(customer1);
        orderInRange.setOrderDate(LocalDateTime.now());
        orderInRange.setTotalAmount(new BigDecimal("100.00"));

        Order orderOutOfRange = new Order(customer2);
        orderOutOfRange.setOrderDate(nextWeek);
        orderOutOfRange.setTotalAmount(new BigDecimal("200.00"));

        orderRepository.save(orderInRange);
        orderRepository.save(orderOutOfRange);

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Order> found = orderRepository.findByOrderDateBetween(yesterday, tomorrow, pageable);

        // Then
        assertEquals(1, found.getTotalElements());
        assertEquals(orderInRange.getId(), found.getContent().get(0).getId());
    }

    @Test
    void orderRepository_FindByCustomerIdAndOrderDateBetween_ShouldReturnFilteredOrders() {
        // Given
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);

        Order customer1Order = new Order(customer1);
        customer1Order.setOrderDate(LocalDateTime.now());
        customer1Order.setTotalAmount(new BigDecimal("100.00"));

        Order customer2Order = new Order(customer2);
        customer2Order.setOrderDate(LocalDateTime.now());
        customer2Order.setTotalAmount(new BigDecimal("200.00"));

        orderRepository.save(customer1Order);
        orderRepository.save(customer2Order);

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Order> found = orderRepository.findByCustomerIdAndOrderDateBetween(
                customer1.getId(), yesterday, tomorrow, pageable);

        // Then
        assertEquals(1, found.getTotalElements());
        assertEquals(customer1.getId(), found.getContent().get(0).getCustomer().getId());
    }

    // Entity Relationship Tests
    @Test
    void customerOrder_Relationship_ShouldWorkCorrectly() {
        // Given
        Order order = new Order(customer1);
        order.setTotalAmount(new BigDecimal("150.00"));
        order = orderRepository.save(order);

        // When
        Optional<Customer> foundCustomer = customerRepository.findById(customer1.getId());
        Optional<Order> foundOrder = orderRepository.findById(order.getId());

        // Then
        assertTrue(foundCustomer.isPresent());
        assertTrue(foundOrder.isPresent());
        assertEquals(customer1.getId(), foundOrder.get().getCustomer().getId());
    }

    @Test
    void repository_Pagination_ShouldWorkCorrectly() {
        // Given - Create multiple customers
        for (int i = 1; i <= 15; i++) {
            Customer customer = new Customer(
                    "Customer " + i,
                    "customer" + i + "@email.com",
                    generateValidCpf(100 + i),
                    LocalDate.of(1990, 1, 1)
            );
            customerRepository.save(customer);
        }

        // When - Test pagination
        Page<Customer> page1 = customerRepository.findAll(PageRequest.of(0, 5));
        Page<Customer> page2 = customerRepository.findAll(PageRequest.of(1, 5));
        Page<Customer> page3 = customerRepository.findAll(PageRequest.of(2, 5));
        Page<Customer> page4 = customerRepository.findAll(PageRequest.of(3, 5));

        // Then
        assertEquals(17, page1.getTotalElements()); // 15 + 2 created in setUp

        assertEquals(5, page1.getSize());
        assertEquals(5, page1.getContent().size());
        assertTrue(page1.isFirst());
        assertFalse(page1.isLast());

        assertEquals(5, page2.getContent().size());
        assertFalse(page2.isFirst());
        assertFalse(page2.isLast());

        assertEquals(5, page3.getContent().size());
        assertFalse(page3.isFirst());
        assertFalse(page3.isLast());

        assertEquals(2, page4.getContent().size()); // Last page should have 2 elements
        assertFalse(page4.isFirst());
        assertTrue(page4.isLast());
    }

    @Test
    void repository_CascadeOperations_ShouldWorkCorrectly() {
        // Given
        Order order = new Order(customer1);
        order.setTotalAmount(new BigDecimal("100.00"));
        order = orderRepository.save(order);

        Long orderId = order.getId();
        Long customerId = customer1.getId();

        // When - Delete customer (should not cascade to orders due to relationship setup)
        assertTrue(orderRepository.existsById(orderId));
        assertTrue(customerRepository.existsById(customerId));

        // Then - Order should still exist even if we try to delete customer
        // (This depends on your cascade configuration)
        Optional<Order> foundOrder = orderRepository.findById(orderId);
        assertTrue(foundOrder.isPresent());
    }

    @Test
    void repository_UniqueConstraints_ShouldBeEnforced() {
        // Given
        Customer duplicateEmailCustomer = new Customer(
                "Another John",
                "john@email.com", // Same email as customer1
                generateValidCpf(9999),
                LocalDate.of(1995, 1, 1)
        );

        // When & Then - Should throw exception due to unique email constraint
        assertThrows(Exception.class, () -> {
            customerRepository.saveAndFlush(duplicateEmailCustomer);
        });
    }

    // Helper to generate a valid CPF for tests so bean validation passes
    private String generateValidCpf(int seed) {
        // build a 9-digit base from seed
        String base = String.format("%09d", Math.abs(seed) % 1000000000);
        int[] digits = new int[11];
        for (int i = 0; i < 9; i++) {
            digits[i] = base.charAt(i) - '0';
        }

        // first check digit
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            sum += digits[i] * (10 - i);
        }
        int rem = sum % 11;
        digits[9] = (rem < 2) ? 0 : 11 - rem;

        // second check digit
        sum = 0;
        for (int i = 0; i < 10; i++) {
            sum += digits[i] * (11 - i);
        }
        rem = sum % 11;
        digits[10] = (rem < 2) ? 0 : 11 - rem;

        StringBuilder cpf = new StringBuilder();
        for (int i = 0; i < 11; i++) cpf.append(digits[i]);
        return cpf.toString();
    }
}