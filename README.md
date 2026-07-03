# Bank Cards REST API

Backend-приложение для управления банковскими картами.

## Что реализовано

- регистрация и вход по JWT;
- роли `ADMIN` и `USER`;
- администратор может создавать пользователей и управлять картами;
- пользователь может смотреть свои карты, запрашивать блокировку и делать переводы между своими картами;
- номера карт хранятся в зашифрованном виде;
- в ответах API номер карты показывается маской;
- есть фильтрация, пагинация, валидация и единый формат ошибок;
- схема БД создается через Liquibase;
- Swagger UI и файл `docs/openapi.yaml`.

## Технологии

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- PostgreSQL
- Liquibase
- Docker Compose
- JUnit

## Запуск

Запустить PostgreSQL:

```bash
docker compose up -d
```

Запустить приложение:

```bash
mvn spring-boot:run
```

Приложение будет доступно по адресу:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

## Настройки

Для локального запуска значения уже указаны в `src/main/resources/application.yml`.

Основные переменные окружения:

```bash
DB_URL=jdbc:postgresql://localhost:5432/bank_cards
DB_USERNAME=bank_user
DB_PASSWORD=bank_password
JWT_SECRET=change-this-secret-to-a-long-random-value
CARD_ENCRYPTION_SECRET=change-this-secret-to-a-long-random-value
```

## Первый администратор

Если в базе еще нет пользователей, первая регистрация создаст пользователя с ролью `ADMIN`.

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123"}'
```

В ответе придет токен. Его нужно передавать в заголовке:

```text
Authorization: Bearer <token>
```

Следующие регистрации создают обычных пользователей с ролью `USER`.

## Основные запросы

Вход:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123"}'
```

Создать пользователя:

```bash
curl -X POST http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"password123","role":"USER"}'
```

Создать карту:

```bash
curl -X POST http://localhost:8080/api/admin/cards \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{"userId":2,"cardNumber":"1234567812345678","owner":"IVAN IVANOV","expirationDate":"2030-12-31","balance":1000.00}'
```

Получить карты с фильтрацией:

```bash
curl -H "Authorization: Bearer <admin-token>" \
  "http://localhost:8080/api/admin/cards?search=5678&status=ACTIVE&page=0&size=20"
```

Получить свои карты:

```bash
curl -H "Authorization: Bearer <user-token>" \
  "http://localhost:8080/api/users/me/cards?page=0&size=20"
```

Запросить блокировку своей карты:

```bash
curl -X POST http://localhost:8080/api/users/me/cards/1/block-request \
  -H "Authorization: Bearer <user-token>"
```

Перевод между своими картами:

```bash
curl -X POST http://localhost:8080/api/users/me/transfers \
  -H "Authorization: Bearer <user-token>" \
  -H "Content-Type: application/json" \
  -d '{"fromCardId":1,"toCardId":2,"amount":100.00}'
```

## Тесты

```bash
mvn test
```

## Формат ошибки

```json
{
  "status": 400,
  "message": "Username already exists"
}
```
