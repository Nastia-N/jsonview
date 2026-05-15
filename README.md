# JSON View Project

REST API для управления пользователями и заказами с использованием Spring Boot и @JsonView.

## Стек технологий
- Java 21
- Spring Boot 3.1.5
- Spring Data JPA
- H2 Database
- Maven
- JUnit 5

## Эндпоинты

| Метод | URL | Описание | Представление |
|-------|-----|----------|---------------|
| GET | /api/users | Список всех пользователей (без заказов) | UserSummary |
| GET | /api/users/{id} | Информация о пользователе (с заказами) | UserDetails |
| POST | /api/users | Создание нового пользователя | UserSummary |
| PUT | /api/users/{id} | Обновление пользователя | UserSummary |
| DELETE | /api/users/{id} | Удаление пользователя | - |
