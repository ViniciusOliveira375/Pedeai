# PedeAI

API REST de pedidos de comida inspirada no iFood.

## Tecnologias

- Java
- Spring Boot
- Spring Data JPA
- Banco H2 (em memória)
- Maven

## Como rodar

No Windows:

```
.\mvnw spring-boot:run
```

No Linux ou macOS:

```
./mvnw spring-boot:run
```

- API: `http://localhost:8080/ajufood/pedeai`
- Console do H2: `http://localhost:8080/ajufood/pedeai/h2`
  - JDBC URL: `jdbc:h2:mem:dbPedeAi`
  - Usuário: `sa` (sem senha)
