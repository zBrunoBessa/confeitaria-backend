# Backend Confeitaria — API REST (Spring Boot + JWT)

API REST para gerenciamento de confeitaria com autenticação JWT, controle de acesso por roles (USER/ADMIN), CRUD de doces e usuários, dashboards e relatórios.

## Sumário
- [Destaques](#destaques)
- [Stack](#stack)
- [Como rodar](#como-rodar)
- [Login padrão](#login-padrão)
- [Rotas principais](#rotas-principais)
- [Exemplos](#exemplos)
- [Documentação completa](#documentação-completa)

## Destaques
- Autenticação JWT com Spring Security
- Controle de acesso por roles
- CRUD de doces com filtros e estatísticas
- CRUD de usuários (admin)
- H2 em memória para desenvolvimento

## Stack
- Java 17
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA
- H2 Database
- Maven

## Como rodar
```bash
./mvnw spring-boot:run
```

## Login padrão
- **admin / admin123**
- **user / user123**

## Rotas principais
### Públicas
- `GET /api/public/health`
- `GET /api/doces`
- `GET /api/doces/{id}`
- `GET /api/doces/search?nome=`
- `GET /api/doces/price-range?min=&max=`

### Autenticação
- `POST /api/auth/login`
- `POST /api/auth/register`
- `POST /api/auth/refresh`
- `GET /api/auth/me`

### Usuário (Bearer Token)
- `GET /api/user/profile`
- `PUT /api/user/profile`
- `PUT /api/user/change-password`

### Admin (Bearer Token)
- `GET /api/admin/dashboard`
- `GET /api/admin/users`
- `POST /api/admin/doces`
- `PUT /api/admin/doces/{id}`
- `DELETE /api/admin/doces/{id}`

## Exemplos
### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "admin",
  "password": "admin123"
}
```

### Usar token
```
Authorization: Bearer <token>
```

## Documentação completa
- `API_DOCUMENTATION.md`
- `DOCES_API_DOCUMENTATION.md`
- `MANUAL_COMPLETO_APLICACAO.md`
- `MANUAL_SEGURANCA.md`

---
Se quiser ver mais detalhes ou exemplos completos de requests, abra os arquivos de documentação.
