# Desafio Backend - Sistema de Gerenciamento de Produtos

Este projeto implementa um sistema completo de gerenciamento de produtos com autenticação JWT, versionamento de API, cache Redis, e todas as funcionalidades solicitadas no desafio.

## 🚀 Funcionalidades Implementadas

### ✅ 1. Validações
- **Product**: name (obrigatório, máx 100 chars), description (opcional, máx 255 chars), price (obrigatório, > 0), status (obrigatório), category (obrigatório)
- **Category**: name (máx 100 chars), description (opcional, máx 255 chars)
- Validações implementadas com Bean Validation e constraints no banco

### ✅ 2. Otimização de Performance
- Índices criados para: products.name, products.category_id, products.status, categories.name, users.email
- Paginação implementada em todos os endpoints de listagem
- Cache Redis implementado no endpoint `/auth/context`
- Constraint de unicidade para products.code_int

### ✅ 3. Logging
- Logs estruturados em formato JSON usando Logback
- Níveis: DEBUG, INFO, WARNING, ERROR
- Logging assíncrono para melhor performance
- Estratégias de retenção: 30 dias (app), 60 dias (error), 90 dias (security)
- Compressão automática de logs antigos

### ✅ 4. Refatoração e Versionamento
- **V1 API** (`/api/products`): mantém códigos string (PROD-xxx)
- **V2 API** (`/api/v2/products`): usa códigos inteiros
- Geração automática de códigos inteiros sequenciais
- Compatibilidade retroativa mantida

### ✅ 5. Integração com Swagger
- Documentação completa de todos os endpoints
- Exemplos de JSON para requests/responses
- Códigos HTTP e mensagens de erro documentados
- Interface interativa disponível em `/swagger-ui.html`

### ✅ 6. Autenticação e Gerenciamento de Usuários
- Tabela `users` com validações completas
- Usuário admin inicial: `contato@simplesdental.com` / `password`
- Endpoints: POST `/auth/login`, POST `/auth/register`, GET `/auth/context`, PUT `/users/password`
- JWT com expiração configurável

### ✅ 7. Permissões e Controle de Acesso
- **Admin**: CRUD completo em produtos, categorias e usuários
- **User**: apenas consulta produtos/categorias, atualiza própria senha
- Autorização baseada em roles com Spring Security

### ✅ 8. Testes
- Testes unitários para serviços de auth, user, product
- Testes de integração para fluxo completo de autenticação
- Testes de controladores com MockMvc
- Cobertura de cenários de sucesso e erro

## 🏗️ Arquitetura

```
src/
├── main/java/com/simplesdental/product/
│   ├── config/          # Configurações (Security, Redis, OpenAPI)
│   ├── controller/      # Controllers REST (V1, V2, Auth, User)
│   ├── dto/            # DTOs para requests/responses
│   ├── model/          # Entidades JPA
│   ├── repository/     # Repositórios Spring Data
│   ├── security/       # JWT Provider, Filters
│   ├── service/        # Lógica de negócio
│   └── util/           # Utilitários
├── main/resources/
│   ├── db/migration/   # Scripts Flyway
│   ├── logback-spring.xml
│   └── application.properties
└── test/              # Testes unitários e integração
```

## 🛠️ Tecnologias

- **Java 17** + **Spring Boot 3.2.5**
- **Spring Security** + **JWT**
- **Spring Data JPA** + **PostgreSQL**
- **Redis** para cache
- **Flyway** para migrações
- **Swagger/OpenAPI 3**
- **Logback** com JSON estruturado
- **JUnit 5** + **Mockito** + **TestContainers**

## 🚀 Como Executar

### Pré-requisitos
- Java 17+
- Maven 3.6+
- Docker & Docker Compose

### 1. Executar com Docker (Recomendado)
```bash
# Clonar o repositório
git clone <repo-url>
cd desafio-backend

# Executar com Docker Compose
docker-compose up --build

# A aplicação estará disponível em http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
```

### 2. Executar Localmente
```bash
# Subir apenas PostgreSQL e Redis
docker-compose up db redis -d

# Executar a aplicação
./mvnw spring-boot:run

# Ou compilar e executar
./mvnw clean package
java -jar target/produto-0.0.1-SNAPSHOT.jar
```

### 3. Executar Testes
```bash
# Todos os testes
./mvnw test

# Apenas testes unitários
./mvnw test -Dtest="*Test"

# Apenas testes de integração
./mvnw test -Dtest="*IntegrationTest"
```

## 📚 Documentação da API

### Autenticação
```bash
# Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"contato@simplesdental.com","password":"password"}'

# Registrar usuário
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Novo User","email":"user@test.com","password":"123456","role":"user"}'

# Contexto do usuário (com token)
curl -X GET http://localhost:8080/auth/context \
  -H "Authorization: Bearer <seu-jwt-token>"
```

### Produtos V1 (códigos string)
```bash
# Listar produtos (paginado)
curl -X GET "http://localhost:8080/api/products?page=0&size=10&sortBy=name&sortDir=asc" \
  -H "Authorization: Bearer <token>"

# Criar produto (admin)
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Novo Produto","description":"Descrição","price":99.99,"status":true,"category":{"id":1}}'
```

### Produtos V2 (códigos inteiros)
```bash
# Listar produtos V2
curl -X GET "http://localhost:8080/api/v2/products?page=0&size=10" \
  -H "Authorization: Bearer <token>"

# Criar produto V2
curl -X POST http://localhost:8080/api/v2/products \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Produto V2","description":"Descrição","price":149.99,"status":true,"code":100,"category":{"id":1}}'
```

## 🗃️ Banco de Dados

### Usuário Admin Padrão
- **Email**: `contato@simplesdental.com`
- **Senha**: `password` (para desenvolvimento)
- **Role**: `admin`

### Estrutura das Tabelas
- `users`: id, name, email, password, role, created_at, updated_at
- `products`: id, name, description, price, status, code, code_int, category_id
- `categories`: id, name, description

## 📊 Cache Redis

O cache está configurado para:
- **Endpoint**: `/auth/context`
- **TTL**: 10 minutos
- **Invalidação**: automática ao alterar dados do usuário

## 📝 Logs

Os logs são salvos em:
- `logs/application.json` - Logs gerais da aplicação
- `logs/error.json` - Apenas logs de erro
- `logs/security.json` - Eventos de segurança

## 🧪 Testes

### Cobertura de Testes
- **Serviços**: AuthService, UserService, ProductService
- **Controladores**: AuthController, ProductController
- **Integração**: Fluxo completo de autenticação
- **Segurança**: Testes de autorização e JWT

### Executar Testes Específicos
```bash
# Testes de autenticação
./mvnw test -Dtest="Auth*Test"

# Testes de produtos
./mvnw test -Dtest="Product*Test"

# Testes de integração
./mvnw test -Dtest="*IntegrationTest"
```

## 🔧 Configurações

### Variáveis de Ambiente
- `SPRING_DATASOURCE_URL`: URL do PostgreSQL
- `SPRING_DATASOURCE_USERNAME`: Usuário do banco
- `SPRING_DATASOURCE_PASSWORD`: Senha do banco
- `SPRING_DATA_REDIS_HOST`: Host do Redis
- `SPRING_DATA_REDIS_PORT`: Porta do Redis
- `APP_JWT_SECRET`: Chave secreta JWT
- `APP_JWT_EXPIRATION_IN_MS`: Expiração do token JWT

### Profiles
- `default`: Para desenvolvimento
- `test`: Para execução de testes

## 📈 Monitoramento

### Métricas Disponíveis
- Logs estruturados em JSON
- Métricas de performance do JPA
- Logs de segurança separados
- Cache hit/miss do Redis

### Health Checks
- `/actuator/health` (se habilitado)
- Database connectivity
- Redis connectivity

## 🚨 Considerações de Segurança

1. **Senhas**: Criptografadas com BCrypt
2. **JWT**: Tokens com expiração configurável
3. **CORS**: Configurado para desenvolvimento
4. **Validações**: Bean Validation em todos os DTOs
5. **Autorização**: Role-based access control

## 📋 TODO para possiveis melhorias

- [ ] Configurar HTTPS
- [ ] Implementar rate limiting
- [ ] Configurar monitoring (Prometheus/Grafana)
- [ ] Implementar circuit breakers
- [ ] Configurar backup automático
- [ ] Implementar auditoria completa
- [ ] Configurar alertas de segurança

---

**Desenvolvido por**: Douglas Porciuncula Ferreira

**Data**: de 12 a 15 de Setembro 2025  
**Versão**: 2.0.0
