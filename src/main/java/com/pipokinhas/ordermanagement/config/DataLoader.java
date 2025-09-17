package com.pipokinhas.ordermanagement.config;

import com.pipokinhas.ordermanagement.entity.Customer;
import com.pipokinhas.ordermanagement.entity.Product;
import com.pipokinhas.ordermanagement.entity.Order;
import com.pipokinhas.ordermanagement.entity.OrderItem;
import com.pipokinhas.ordermanagement.repository.CustomerRepository;
import com.pipokinhas.ordermanagement.repository.ProductRepository;
import com.pipokinhas.ordermanagement.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

@Component
@Profile("dev") // Só executa no profile dev
public class DataLoader implements CommandLineRunner {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public void run(String... args) throws Exception {
        // Verificar se já existem dados
        if (customerRepository.count() > 0) {
            return; // Dados já foram carregados
        }

        loadCustomers();
        loadProducts();
        loadOrders();
    }

    private void loadCustomers() {
        Customer customer1 = new Customer("João Silva", "joao@email.com", "12345678901", LocalDate.of(1985, 6, 15));
        Customer customer2 = new Customer("Maria Santos", "maria@email.com", "98765432100", LocalDate.of(1990, 3, 22));
        Customer customer3 = new Customer("Pedro Oliveira", "pedro@email.com", "45678912345", LocalDate.of(1988, 11, 8));
        Customer customer4 = new Customer("Ana Costa", "ana@email.com", "78912345678", LocalDate.of(1992, 12, 3));
        Customer customer5 = new Customer("Carlos Ferreira", "carlos@email.com", "32165498700", LocalDate.of(1987, 9, 18));

        customerRepository.saveAll(Arrays.asList(customer1, customer2, customer3, customer4, customer5));
    }

    private void loadProducts() {
        Product product1 = new Product("Smartphone Galaxy S23", "Smartphone Samsung Galaxy S23 com 256GB", new BigDecimal("2799.99"), 50);
        Product product2 = new Product("Notebook Dell Inspiron", "Notebook Dell Inspiron 15 com Intel i7 16GB RAM", new BigDecimal("3499.99"), 25);
        Product product3 = new Product("Mouse Gamer Logitech", "Mouse gamer Logitech G502 RGB com 11 botões", new BigDecimal("189.99"), 100);
        Product product4 = new Product("Teclado Mecânico Corsair", "Teclado mecânico Corsair K70 RGB Cherry MX", new BigDecimal("599.99"), 75);
        Product product5 = new Product("Monitor LG 24\"", "Monitor LG LED 24 polegadas Full HD IPS", new BigDecimal("899.99"), 30);
        Product product6 = new Product("Headset HyperX Cloud", "Headset gamer HyperX Cloud Alpha", new BigDecimal("299.99"), 60);
        Product product7 = new Product("SSD Samsung 1TB", "SSD Samsung 980 PRO 1TB NVMe", new BigDecimal("449.99"), 40);
        Product product8 = new Product("Webcam Logitech C920", "Webcam Logitech C920 Full HD 1080p", new BigDecimal("349.99"), 80);

        productRepository.saveAll(Arrays.asList(product1, product2, product3, product4, product5, product6, product7, product8));
    }

    private void loadOrders() {
        // Buscar customers e products salvos
        Customer customer1 = customerRepository.findByEmail("joao@email.com").orElseThrow();
        Customer customer2 = customerRepository.findByEmail("maria@email.com").orElseThrow();
        Customer customer3 = customerRepository.findByEmail("pedro@email.com").orElseThrow();
        Customer customer4 = customerRepository.findByEmail("ana@email.com").orElseThrow();

        Product product1 = productRepository.findByNameContainingIgnoreCase("Smartphone", null).getContent().get(0);
        Product product2 = productRepository.findByNameContainingIgnoreCase("Notebook", null).getContent().get(0);
        Product product3 = productRepository.findByNameContainingIgnoreCase("Mouse", null).getContent().get(0);
        Product product4 = productRepository.findByNameContainingIgnoreCase("Teclado", null).getContent().get(0);
        Product product5 = productRepository.findByNameContainingIgnoreCase("Monitor", null).getContent().get(0);
        Product product6 = productRepository.findByNameContainingIgnoreCase("Headset", null).getContent().get(0);
        Product product7 = productRepository.findByNameContainingIgnoreCase("SSD", null).getContent().get(0);

        // Criar pedidos
        Order order1 = new Order(customer1);
        order1.setOrderDate(LocalDateTime.of(2024, 1, 15, 10, 30));
        order1.setTotalAmount(new BigDecimal("2989.98"));

        OrderItem item1_1 = new OrderItem(order1, product1, 1, product1.getPrice());
        OrderItem item1_2 = new OrderItem(order1, product3, 1, product3.getPrice());
        order1.setOrderItems(Arrays.asList(item1_1, item1_2));

        Order order2 = new Order(customer2);
        order2.setOrderDate(LocalDateTime.of(2024, 1, 16, 14, 45));
        order2.setTotalAmount(new BigDecimal("3499.99"));

        OrderItem item2_1 = new OrderItem(order2, product2, 1, product2.getPrice());
        order2.setOrderItems(Arrays.asList(item2_1));

        Order order3 = new Order(customer1);
        order3.setOrderDate(LocalDateTime.of(2024, 1, 17, 9, 15));
        order3.setTotalAmount(new BigDecimal("789.98"));

        OrderItem item3_1 = new OrderItem(order3, product4, 1, product4.getPrice());
        OrderItem item3_2 = new OrderItem(order3, product3, 1, product3.getPrice());
        order3.setOrderItems(Arrays.asList(item3_1, item3_2));

        orderRepository.saveAll(Arrays.asList(order1, order2, order3));
    }
}