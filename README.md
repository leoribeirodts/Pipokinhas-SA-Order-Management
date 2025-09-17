# Sistema de Gerenciamento de Pedidos - Pipokinhas SA

<p align="center"> <img src="https://img.shields.io/badge/Java-17-orange" alt="Java 17"> <img src="https://img.shields.io/badge/Spring%20Boot-3.2.0-green" alt="Spring Boot 3.2.0"> <img src="https://img.shields.io/badge/Maven-3.9+-blue" alt="Maven"> <img src="https://img.shields.io/badge/JWT-Authentication-yellow" alt="JWT"> <img src="https://img.shields.io/badge/Coverage-90%25+-brightgreen" alt="Coverage"> </p>

Sistema completo de gerenciamento de pedidos desenvolvido em Spring Boot, implementando uma arquitetura robusta e escalável, aplicando princípios SOLID, Clean Code e boas práticas de arquitetura.

## 📋 Índice

- [Visão Geral](#-visão-geral)
- [Arquitetura e Design](#️-arquitetura-e-design)
- [Funcionalidades](#-funcionalidades)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Configuração e Execução](#️-configuração-e-execução)
- [Documentação da API](#-documentação-da-api)
- [Tutoriais de Teste](#-tutoriais-de-teste)
- [Testes](#-testes)
- [Segurança](#-segurança)
- [Qualidade de Código](#-qualidade-de-código)
- [Considerações Técnicas](#️-considerações-técnicas)

# 🎯 Visão Geral

Este sistema foi desenvolvido para atender todos os requisitos do case técnico, implementando um backend robusto para gerenciamento de pedidos com foco em:

- **Alta Qualidade**: Código limpo, testável e de fácil manutenção.
- **Arquitetura Sólida**: Aplicação dos princípios SOLID e Clean Architecture
- **Segurança**: Autenticação JWT implementada
- **Performance**: Paginação e otimizações de consulta
- **Documentação**: API completamente documentada em Swagger

### Requisitos Atendidos ✅

| Requisito            | Status | Implementação                        |
| -------------------- | ------ | ------------------------------------ |
| Cadastro de Clientes | ✅      | CRUD completo com validações         |
| Cadastro de Produtos | ✅      | CRUD com controle de estoque         |
| Registro de Pedidos  | ✅      | Multi-itens com validação de estoque |
| Consultas de Pedidos | ✅      | Por cliente, período e detalhamento  |
| API RESTful          | ✅      | Padrões REST aplicados               |
| Testes Unitários     | ✅      | 90%+ de cobertura                    |
| Testes de Integração | ✅      | Cenários end-to-end                  |
| Documentação Swagger | ✅      | API completamente documentada        |
| Autenticação JWT     | ✅      | Implementação completa               |
| Paginação            | ✅      | Todas as consultas paginadas         |
| Bean Validation      | ✅      | Validações robustas                  |

## 🏗️ Arquitetura e Design

### Arquitetura em Camadas

```
┌─────────────────────────────────────────┐
│              Controllers                │  ← Camada de Apresentação
├─────────────────────────────────────────┤
│               Services                  │  ← Camada de Negócio
├─────────────────────────────────────────┤
│              Repositories               │  ← Camada de Persistência
├─────────────────────────────────────────┤
│               Entities                  │  ← Camada de Domínio
└─────────────────────────────────────────┘
```

### Design Patterns Implementados

1. **Repository Pattern**: Abstração da camada de persistência
2. **Service Layer Pattern**: Lógica de negócio centralizada
3. **DTO Pattern**: Transferência de dados segura
4. **Factory Pattern**: Criação de objetos complexos
5. **Strategy Pattern**: Diferentes estratégias de autenticação
6. **Builder Pattern**: Construção de entidades complexas

### Princípios SOLID Aplicados

**Single Responsibility Principle (SRP)**

- Cada classe tem uma única responsabilidade
- Services focados em uma entidade específica
- Controllers com responsabilidade única

**Open/Closed Principle (OCP)**

- Sistema aberto para extensão, fechado para modificação
- Interface de repositórios permite diferentes implementações
- Configurações flexíveis por profiles

**Liskov Substitution Principle (LSP)**

- Interfaces bem definidas
- Implementações substituíveis sem quebrar funcionalidade

**Interface Segregation Principle (ISP)**

- Interfaces específicas e coesas
- Clientes não dependem de métodos desnecessários

**Dependency Inversion Principle (DIP)**

- Dependência de abstrações, não implementações
- Injeção de dependência aplicada consistentemente

### Clean Code Practices

- **Nomenclatura Expressiva**: Variáveis e métodos auto-documentados
- **Funções Pequenas**: Métodos focados em uma responsabilidade
- **Comentários Necessários**: Apenas onde agregam valor
- **Formatação Consistente**: Padrão mantido em todo código
- **Tratamento de Erros**: Exceções específicas e bem tratadas

## 🚀 Funcionalidades

### 👥 Gerenciamento de Clientes

- Cadastro com validação de CPF
- Validação de email único
- CRUD completo
- Consultas paginadas

### 📦 Gerenciamento de Produtos

- Cadastro com controle de estoque
- Consulta de produtos disponíveis
- Atualização de preços e estoque
- CRUD completo com validações

### 🛒 Gerenciamento de Pedidos

- Criação de pedidos multi-itens
- Validação automática de estoque
- Cálculo automático do valor total
- Atualização automática do estoque
- Consultas por cliente e período

### 🔒 Autenticação e Segurança

- JWT Token com expiração configurável
- Endpoints protegidos
- Validação de token em tempo real
- Logout seguro

## 💻 Tecnologias Utilizadas

### Core Framework

- **Spring Boot 3.2.0**: Framework principal
- **Java 17**: Linguagem de programação
- **Maven**: Gerenciamento de dependências

### Persistência

- **Spring Data JPA**: Abstração de persistência
- **Hibernate**: ORM implementation
- **H2 Database**: Banco em memória para desenvolvimento
- **PostgreSQL**: Banco para produção (configurado)

### Segurança

- **Spring Security**: Framework de segurança
- **JWT (JJWT 0.12.3)**: Tokens de autenticação
- **BCrypt**: Hashing de senhas

### Documentação e Validação

- **SpringDoc OpenAPI**: Documentação automática
- **Bean Validation**: Validações de entrada
- **Hibernate Validator**: Implementação JSR-303

### Testes

- **JUnit 5**: Framework de testes
- **Mockito**: Mocking para testes unitários
- **Spring Boot Test**: Testes de integração
- **TestContainers**: Testes com containers

### Qualidade e Monitoramento

- **JaCoCo**: Cobertura de código
- **Spring Actuator**: Monitoramento de aplicação
- **ModelMapper**: Mapeamento DTO/Entity

## 📁 Estrutura do Projeto

```
src/
├── main/
│   ├── java/com/pipokinhas/ordermanagement/
│   │   ├── config/          # Configurações da aplicação
│   │   ├── controller/      # Controllers REST
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # Entidades JPA
│   │   ├── exception/      # Tratamento de exceções
│   │   ├── repository/     # Repositórios de dados
│   │   ├── security/       # Configurações de segurança
│   │   └── service/        # Lógica de negócio
│   └── resources/
│       ├── application.yml # Configurações por ambiente
│       └── data.sql       # Dados iniciais
└── test/
    ├── java/              # Testes unitários e integração
    └── resources/         # Recursos de teste
```

## 🛠️ Configuração e Execução

### Pré-requisitos

- Java 17+
- Maven 3.6+
- Git

### Executando Localmente

1. **Clone o repositório**
    
    ```bash
    git clone https://github.com/seu-usuario/order-management-system.git
    cd order-management-system
    ```
    
2. **Execute a aplicação**
    
    ```bash
    # Usando Maven Wrapper (recomendado)
    ./mvnw spring-boot:run
    
    # Ou usando Maven instalado
    mvn spring-boot:run
    ```
    
3. **Acesse a aplicação**
    
    - API: http://localhost:8080
    - Swagger UI: http://localhost:8080/swagger-ui.html
    - H2 Console: http://localhost:8080/h2-console

### Profiles de Ambiente

**Desenvolvimento (dev) - Padrão**

```yaml
spring.profiles.active: dev
# H2 em memória
# Console H2 habilitado
# Logs detalhados
```

**Produção (prod)**

```bash
mvn spring-boot:run -Dspring.profiles.active=prod
# PostgreSQL configurado
# Logs otimizados
# Swagger desabilitado
```

**Testes (test)**

```bash
mvn test -Dspring.profiles.active=test
# Banco em memória isolado
# Configurações de teste
```

## 📚 Documentação da API

### Swagger/OpenAPI

Acesse http://localhost:8080/swagger-ui.html para documentação interativa completa.

### Endpoints Principais

|Método|Endpoint|Descrição|Autenticação|
|---|---|---|---|
|POST|`/api/auth/login`|Autenticação JWT|❌|
|GET/POST/PUT/DELETE|`/api/customers/**`|CRUD Clientes|✅|
|GET/POST/PUT/DELETE|`/api/products/**`|CRUD Produtos|✅|
|GET/POST|`/api/orders/**`|Gestão Pedidos|✅|

### Acessando o H2 Console

1. Acesse: http://localhost:8080/h2-console
2. Configurações:
   - JDBC URL: `jdbc:h2:mem:devdb`
   - Username: `sa`
   - Password: `password`

### Modelos de Dados

**Customer**

```json
{
  "name": "João Silva",
  "email": "joao@email.com",
  "cpf": "12345678901",
  "birthDate": "1990-01-01"
}
```

**Product**

```json
{
  "name": "Smartphone",
  "description": "Smartphone com 128GB",
  "price": 1299.99,
  "stock": 50
}
```

**Order**

```json
{
  "customerId": 1,
  "orderItems": [
    {
      "productId": 1,
      "quantity": 2
    }
  ]
}
```

## 🧪 Tutoriais de Teste

### Tutorial 1: Fluxo Completo de E-commerce

**1. Obter Token de Autenticação**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**2. Cadastrar Cliente**

```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer SEU_TOKEN_JWT" \
  -d '{
    "name": "Maria Silva",
    "email": "maria@email.com",
    "cpf": "52998224725",
    "birthDate": "1985-05-15"
  }'
```

**3. Cadastrar Produto**

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer SEU_TOKEN_JWT" \
  -d '{
    "name": "iPhone 15",
    "description": "iPhone 15 com 256GB",
    "price": 4999.99,
    "stock": 10
  }'
```

**4. Criar Pedido**

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer SEU_TOKEN_JWT" \
  -d '{
    "customerId": 1,
    "orderItems": [
      {
        "productId": 1,
        "quantity": 2
      }
    ]
  }'
```

### Tutorial 2: Consultas Avançadas

**1. Listar Produtos Disponíveis (Paginado)**

```bash
curl -X GET "http://localhost:8080/api/products/available?page=0&size=5" \
  -H "Authorization: Bearer SEU_TOKEN_JWT"
```

**2. Consultar Pedidos por Cliente**

```bash
curl -X GET "http://localhost:8080/api/orders/customer/1?page=0&size=10" \
  -H "Authorization: Bearer SEU_TOKEN_JWT"
```

**3. Consultar Pedidos por Período**

```bash
curl -X GET "http://localhost:8080/api/orders/date-range?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59" \
  -H "Authorization: Bearer SEU_TOKEN_JWT"
```

### Tutorial 3: Testes com Swagger UI

1. **Acesse**: http://localhost:8080/swagger-ui.html
2. **Autentique-se**:
    - Clique em "Authorize"
    - Use: `Bearer SEU_TOKEN_JWT`
3. **Teste os Endpoints**:
    - Experimente cada operação CRUD
    - Veja exemplos de request/response
    - Teste validações e tratamento de erros

### Tutorial 4: Validação de Regras de Negócio

**Teste de Validação de Estoque**

```bash
# Criar pedido com quantidade maior que estoque
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer SEU_TOKEN_JWT" \
  -d '{
    "customerId": 1,
    "orderItems": [
      {
        "productId": 1,
        "quantity": 999
      }
    ]
  }'
# Retorna: 400 Bad Request - Insufficient Stock
```

**Teste de Email Duplicado**

```bash
# Tentar cadastrar cliente com email existente
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer SEU_TOKEN_JWT" \
  -d '{
    "name": "Outro Cliente",
    "email": "maria@email.com",
    "cpf": "11144477735",
    "birthDate": "1990-01-01"
  }'
# Retorna: 409 Conflict - Duplicate Email
```

## 🧪 Testes

### Cobertura de Testes

O projeto mantém **90%+** de cobertura de testes, incluindo:

- **Testes Unitários**: Services, Repositories, Utilities
- **Testes de Integração**: Controllers, API endpoints
- **Testes de Segurança**: Autenticação e autorização
- **Testes de Validação**: Bean validation scenarios

### Executar Testes

```bash
# Todos os testes
mvn test

# Apenas testes unitários
mvn test -Dtest="**/*Test"

# Apenas testes de integração
mvn test -Dtest="**/*IT,**/*IntegrationTest"

# Relatório de cobertura
mvn test jacoco:report
# Relatório disponível em: target/site/jacoco/index.html
```

### Tipos de Teste Implementados

**Testes Unitários**

- Validação de lógica de negócio
- Mocking de dependências
- Casos edge e cenários de erro

**Testes de Integração**

- Testes end-to-end de APIs
- Validação de persistência
- Testes de segurança

**Testes de Validação**

- Bean Validation scenarios
- Validações customizadas
- Tratamento de erros

## 🔒 Segurança

### Autenticação JWT

**Configuração**

- Token expira em 24 horas (configurável)
- Secret key segura configurada por ambiente
- Algoritmo HMAC-SHA256

**Fluxo de Autenticação**

1. Cliente envia credenciais para `/api/auth/login`
2. Sistema valida e retorna JWT token
3. Cliente inclui token no header: `Authorization: Bearer <token>`
4. Sistema valida token em cada requisição protegida

**Endpoints Públicos**

- `/api/auth/login` - Autenticação
- `/swagger-ui/**` - Documentação
- `/h2-console/**` - Console H2 (apenas dev)
- `/actuator/**` - Monitoramento

### Validações de Segurança

- **CPF**: Validação usando algoritmo oficial brasileiro
- **Email**: Validação de formato e unicidade
- **Senhas**: Criptografia BCrypt
- **CORS**: Configurado para ambientes específicos

## 📊 Qualidade de Código

### Métricas de Qualidade

- **Cobertura de Código**: 90%+
- **Complexity**: Baixa complexidade ciclomática
- **Duplication**: Zero duplicação desnecessária
- **Code Smells**: Minimizados

### Ferramentas de Qualidade

**JaCoCo**: Análise de cobertura

```bash
mvn clean test jacoco:report
```

**Checkstyle**: Padrões de código (configurável) **SpotBugs**: Detecção de bugs potenciais **SonarQube**: Análise estática completa (integrável)

### Práticas de Clean Code

1. **Nomenclatura Clara**: Métodos e variáveis auto-explicativos
2. **Métodos Pequenos**: Responsabilidade única
3. **Classes Coesas**: Alta coesão, baixo acoplamento
4. **Tratamento de Erros**: Exceções específicas
5. **Documentação**: JavaDoc onde necessário

## 🏛️ Considerações Técnicas

### Escalabilidade

**Paginação**: Todas as consultas implementam paginação

```java
@GetMapping
public ResponseEntity<Page<CustomerResponseDTO>> getAllCustomers(Pageable pageable)
```

**Índices de Banco**: Configurados para queries frequentes

```sql
CREATE INDEX idx_customer_email ON customers(email);
CREATE INDEX idx_order_date ON orders(order_date);
```

**Cache**: Preparado para implementação de cache

```java
// Exemplo de implementação futura
@Cacheable("customers")
public CustomerResponseDTO findCustomerById(Long id)
```

### Monitoramento

**Spring Actuator**: Endpoints de saúde e métricas

- `/actuator/health` - Status da aplicação
- `/actuator/metrics` - Métricas detalhadas
- `/actuator/info` - Informações da aplicação

**Logging Estruturado**

```yaml
logging:
  level:
    com.pipokinhas.ordermanagement: DEBUG
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

### Performance

**Lazy Loading**: Relacionamentos otimizados

```java
@OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
private List<Order> orders;
```

**Query Optimization**: Queries customizadas para performance

```java
@Query("SELECT o FROM Order o JOIN FETCH o.customer WHERE o.id = :id")
Optional<Order> findByIdWithCustomer(@Param("id") Long id);
```

**Connection Pooling**: HikariCP configurado

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
```

### Configuração Multi-Ambiente

**Development**

- H2 em memória
- Console habilitado
- Logs verbosos
- Swagger habilitado

**Production**

- PostgreSQL
- Logs otimizados
- Swagger desabilitado
- SSL configurado

**Test**

- Banco isolado
- Configurações específicas
- Mock services
