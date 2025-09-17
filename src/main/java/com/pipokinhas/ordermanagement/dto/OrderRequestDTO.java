package com.pipokinhas.ordermanagement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class OrderRequestDTO {

    @NotNull(message = "Customer ID is mandatory")
    private Long customerId;

    @NotEmpty(message = "Order items are mandatory")
    @Valid
    private List<OrderItemRequestDTO> orderItems;

    // Construtores
    public OrderRequestDTO() {}

    // Getters e Setters
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public List<OrderItemRequestDTO> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItemRequestDTO> orderItems) { this.orderItems = orderItems; }
}