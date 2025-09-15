# 🚀 Guia de Desenvolvimento Local

## ⚙️ Configuração para IntelliJ IDEA

### 1. **Executar com Profile de Desenvolvimento**

Para rodar a aplicação diretamente no IntelliJ sem Docker:

#### **Opção A: Via VM Options**
1. Vá em **Run** → **Edit Configurations**
2. Selecione a configuração `ProductApplication`
3. Em **VM Options**, adicione: `-Dspring.profiles.active=dev`
4. Clique em **Apply** e **OK**

#### **Opção B: Via Environment Variables**
1. Vá em **Run** → **Edit Configurations**  
2. Em **Environment Variables**, adicione:
   - **Name**: `SPRING_PROFILES_ACTIVE`
   - **Value**: `dev`

### 2. **Perfil de Desenvolvimento (dev)**

O perfil `dev` está configurado para usar:
- ✅ **H2 Database** (em memória)
- ✅ **Cache simples** (sem Redis)
- ✅ **Console H2** habilitado
- ✅ **Logs detalhados** 

### 3. **Acessos Importantes**

Após iniciar a aplicação:

| Recurso | URL                                   | Descrição |
|---------|---------------------------------------|-----------|
| **API** | http://localhost:8081                 | Aplicação principal |
| **Swagger** | http://localhost:8081/swagger-ui.html | Documentação da API |
| **H2 Console** | http://localhost:8081/h2-console      | Console do banco H2 |
| **Health Check** | http://localhost:8081/actuator/health | Status da aplicação |

### 4. **Credenciais H2 Console**

Para acessar o H2 Console:
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **User Name**: `sa`
- **Password**: *(deixe em branco)*

### 5. **Usuários Padrão para Testes**

| Email | Senha | Role | Descrição |
|-------|-------|------|-----------|
| `contato@simplesdental.com` | `password` | `admin` | Usuário administrador |
| `user@test.com` | `password` | `user` | Usuário comum |

### 6. **Exemplo de Login via Swagger**

1. Acesse http://localhost:8080/swagger-ui.html
2. Vá para o endpoint `POST /auth/login`
3. Use o JSON:
```json
{
  "email": "contato@simplesdental.com",
  "password": "password"
}
```
4. Copie o token retornado
5. Clique em **Authorize** (cadeado) no topo do Swagger
6. Digite: `Bearer SEU_TOKEN_AQUI`

---

## 🐳 Executar com Docker (Produção)

Para ambiente completo com PostgreSQL e Redis:

```bash
docker-compose up --build
```

## 🧪 Executar Testes

```bash
# Todos os testes
mvn test

# Testes específicos
mvn test -Dtest=ProductServiceTest
```

---

## 📊 Diferenças entre Perfis

| Recurso | **dev** (Local) | **default** (Docker) |
|---------|-----------------|---------------------|
| **Database** | H2 (em memória) | PostgreSQL |
| **Cache** | Simple | Redis |
| **Migrations** | `db/migration/h2/` | `db/migration/` |
| **Console H2** | ✅ Habilitado | ❌ Desabilitado |
| **Logs** | ✅ Detalhados | ℹ️ Normais |

---

## 🎯 **Recomendação**

- **Desenvolvimento**: Use o perfil `dev` no IntelliJ
- **Testes de integração**: Use Docker Compose
- **Deploy**: Use Docker com variáveis de ambiente apropriadas

