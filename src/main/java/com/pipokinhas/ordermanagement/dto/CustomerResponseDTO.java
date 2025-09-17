package com.pipokinhas.ordermanagement.dto;

import java.time.LocalDate;

public class CustomerResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String cpf;
    private LocalDate birthDate;

    // Construtores
    public CustomerResponseDTO() {}

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
}