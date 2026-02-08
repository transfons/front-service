# Business Hub (Front Service)

Business Hub — фронтальный сервис-агрегатор: принимает входящие запросы, выполняет валидацию, оркестрирует бизнес-логику и проксирует запросы в остальные микросервисы.

---

## Роль в архитектуре
Business Hub отвечает за:
- ✅ **Авторизацию / аутентификацию** через **Auth Service** (проверка токена)
- ✅ **Создание нового пользователя** через **Auth Service**
- ⏳ Получение данных клиента через **ClientProfile** (подключается позже)
- ⏳ Получение баланса и операции по счетам через **Core Banking Service** (подключается позже)
- ⏳ Начисление процентов на баланс (ежедневная задача)

## Технологии
- Java 17
- Spring Boot 3.x
- Spring Web
- Spring Security
- Spring Data JPA + PostgreSQL

## Конфигурация
По умолчанию сервис работает на порту:
- **Business Hub:** `http://localhost:8081`

### Сервисы (HTTP)

Минимально для текущего этапа нужен Auth Service:

```yml
services:
  auth:
    base-url: http://localhost:8080
    validate-path: /auth/validate
```

## Security

В конфиге используется правило префикса: условно все endpoints, начинающиеся с `/api`, считаются защищёнными и требуют токен (**Bearer JWT**).

---

## Секреты и локальный запуск

В репозитории **не хранятся пароли/секреты**.

Локально сервис запускается с локальными настройками (например: локальный профиль `local`, локальный `application-local.yml` или переменные окружения — в зависимости от того, как настроено у разработчика).

---

## 🚀 Запуск

### Предусловия
- Запущен **Auth Service** на `http://localhost:8080`
- Доступна локальная БД PostgreSQL

## ✅ Проверка взаимодействия с Auth Service

Ниже — базовый сценарий проверки: **register → login → получение JWT**.

### 1) Регистрация пользователя (Auth)
```http
POST http://localhost:8080/auth/register
Content-Type: application/json

{
  "username": "test112",
  "password": "Passw0rd!"
}
```

### 2) Логин (Auth) → получение JWT
```http
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "test112",
  "password": "Passw0rd!"
}
```