# Sistema de Gerenciamento de Pedidos - Pipokinhas SA

## 📋 Sobre o Projeto

Sistema completo de gerenciamento de pedidos para loja online, desenvolvido com Spring Boot seguindo as melhores práticas de desenvolvimento (SOLID, Clean Code, Clean Architecture).

## 🚀 Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security + JWT**
- **Spring Data JPA / Hibernate**
- **H2 Database** (desenvolvimento)
- **MapStruct** (mapeamento de DTOs)
- **Swagger/OpenAPI** (documentação)
- **Lombok**
- **Maven**

## 📦 Funcionalidades

### Gestão de Clientes
- ✅ Cadastro de clientes com validação de CPF e email únicos
- ✅ Atualização de dados cadastrais
- ✅ Busca por ID, email ou CPF
- ✅ Listagem paginada
- ✅ Ativação/desativação de clientes

### Gestão de Produtos
- ✅ Cadastro de produtos com controle de estoque
- ✅ Atualização de informações e preços
- ✅ Busca por categoria, marca ou palavra-chave
- ✅ Controle de estoque mínimo
- ✅ Alertas de produtos com estoque baixo

### Gestão de Pedidos
- ✅ Criação de pedidos com múltiplos itens
- ✅ Validação automática de estoque
- ✅ Cálculo automático de totais
- ✅ Atualização de status do pedido
- ✅ Consulta por cliente, período ou status
- ✅ Cancelamento com devolução de estoque

### Segurança
- ✅ Autenticação JWT
- ✅ Controle de acesso por roles (ADMIN/USER)
- ✅ Senhas criptografadas com BCrypt
- ✅ Proteção contra ataques comuns

## 🛠️ Instalação e Configuração

### Pré-requisitos
- Java 17 ou superior
- Maven 3.6 ou superior
- IntelliJ IDEA (recomendado)

### Passo a Passo

1. **Clone o repositório**
```bash
git clone https://github.com/pipokinhas/order-management.git
cd order-management
```

2. **Compile o projeto**
```bash
mvn clean install
```

3. **Execute a aplicação**
```bash
mvn spring-boot:run
```

Ou pelo IntelliJ:
- Abra o projeto no IntelliJ
- Navegue até `OrderManagementApplication.java`
- Clique com botão direito → Run 'OrderManagementApplication'

4. **Acesse a aplicação**
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console

## 🔐 Autenticação

### Como Autenticar

1. Faça uma requisição POST para `/api/v1/auth/login`:
```json
{
  "username": "admin",
  "password": "admin123"
}
```

2. Copie o token retornado
3. Use o token no header das requisições:
```
Authorization: Bearer SEU_TOKEN_AQUI
```

## 📝 Endpoints Principais

### Clientes
- `POST /api/v1/customers` - Criar cliente
- `GET /api/v1/customers/{id}` - Buscar cliente por ID
- `GET /api/v1/customers` - Listar clientes (paginado)
- `PUT /api/v1/customers/{id}` - Atualizar cliente
- `DELETE /api/v1/customers/{id}` - Excluir cliente
- `PATCH /api/v1/customers/{id}/deactivate` - Desativar cliente

### Produtos
- `POST /api/v1/products` - Criar produto
- `GET /api/v1/products/{id}` - Buscar produto por ID
- `GET /api/v1/products` - Listar produtos (paginado)
- `PUT /api/v1/products/{id}` - Atualizar produto
- `DELETE /api/v1/products/{id}` - Excluir produto
- `PATCH /api/v1/products/{id}/stock` - Atualizar estoque

### Pedidos
- `POST /api/v1/orders` - Criar pedido
- `GET /api/v1/orders/{id}` - Buscar pedido por ID
- `GET /api/v1/orders` - Listar pedidos (paginado)
- `GET /api/v1/orders/customer/{customerId}` - Pedidos por cliente
- `PATCH /api/v1/orders/{id}/status` - Atualizar status
- `PATCH /api/v1/orders/{id}/cancel` - Cancelar pedido
- `GET /api/v1/orders/statistics` - Estatísticas

## 🧪 Testando a API

### Via Swagger UI

1. Acesse http://localhost:8080/swagger-ui.html
2. Clique em "Authorize" e insira o token JWT
3. Teste os endpoints diretamente pela interface

### Via Postman/Insomnia

1. **Criar um Cliente:**
```bash
POST http://localhost:8080/api/v1/customers
Authorization: Bearer SEU_TOKEN

{
  "name": "João Silva",
  "email": "joao.silva@email.com",
  "cpf": "12742172882",
  "birthDate": "1990-01-15",
  "phone": "11987654321",
  "address": {
    "street": "Rua das Flores",
    "number": "123",
    "neighborhood": "Centro",
    "city": "São Paulo",
    "state": "SP",
    "zipCode": "01234567"
  }
}
```

2. **Criar um Produto:**
```bash
POST http://localhost:8080/api/v1/products
Authorization: Bearer SEU_TOKEN

{
  "name": "Notebook Dell",
  "description": "Notebook Dell Inspiron 15",
  "price": 3499.90,
  "stockQuantity": 10,
  "sku": "NB-DELL-001",
  "category": "Eletrônicos",
  "brand": "Dell"
}
```

3. **Criar um Pedido:**
```bash
POST http://localhost:8080/api/v1/orders
Authorization: Bearer SEU_TOKEN

{
  "customerId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ],
  "discount": 0,
  "shipping": 15.00,
  "notes": "Entregar pela manhã"
}
```

## 🏗️ Arquitetura

O projeto segue Clean Architecture com as seguintes camadas:

```
src/main/java/com/pipokinhas/ordermanagement/
├── domain/              # Entidades e regras de negócio
│   ├── entity/          # Entidades JPA
│   └── exception/       # Exceções de domínio
├── application/         # Casos de uso e lógica de aplicação
│   ├── dto/             # Data Transfer Objects
│   ├── mapper/          # Mapeadores (MapStruct)
│   └── service/         # Serviços de aplicação
├── infrastructure/      # Detalhes de infraestrutura
│   ├── config/          # Configurações
│   ├── persistence/     # Repositórios JPA
│   └── security/        # Segurança e JWT
└── presentation/        # Camada de apresentação
    ├── controller/      # Controllers REST
    └── exception/       # Tratamento global de exceções
```

## 📊 Banco de Dados

### Modelo de Dados

**Customers**
- id (PK)
- name
- email (unique)
- cpf (unique)
- birth_date
- phone
- address (embedded)
- active
- created_at
- updated_at

**Products**
- id (PK)
- name
- description
- price
- stock_quantity
- sku (unique)
- category
- brand
- weight
- active
- minimum_stock

**Orders**
- id (PK)
- order_number (unique)
- customer_id (FK)
- status
- order_date
- delivery_date
- subtotal
- discount
- shipping
- total_amount
- notes
- delivery_address

**Order_Items**
- id (PK)
- order_id (FK)
- product_id (FK)
- quantity
- unit_price
- discount
- total_price

### Acessando o H2 Console

1. Acesse: http://localhost:8080/h2-console
2. Configurações:
   - JDBC URL: `jdbc:h2:mem:testdb`
   - Username: `sa`
   - Password: `password`

## 🧪 Testes

### Executar todos os testes
```bash
mvn test
```

### Executar apenas testes unitários
```bash
mvn test -Dtest=*UnitTest
```

### Executar apenas testes de integração
```bash
mvn test -Dtest=*IntegrationTest
```

### Verificar cobertura de testes
```bash
mvn jacoco:report
```

## 📈 Monitoramento

### Health Check
```bash
GET http://localhost:8080/actuator/health
```

### Métricas
```bash
GET http://localhost:8080/actuator/metrics
```

## 🐛 Troubleshooting

### Problema: "Port 8080 already in use"
**Solução:** Altere a porta no `application.yml`:
```yaml
server:
  port: 8081
```

### Problema: "Token expired"
**Solução:** Faça login novamente para obter um novo token

### Problema: "Access Denied"
**Solução:** Verifique se está usando o token correto e se o usuário tem as permissões necessárias

## 📚 Recursos Adicionais

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Reference](https://spring.io/projects/spring-security)
- [JWT Introduction](https://jwt.io/introduction/)
- [MapStruct Documentation](https://mapstruct.org/)
