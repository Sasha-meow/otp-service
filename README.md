# OTP Service

Сервис для генерации и валидации одноразовых OTP-кодов с поддержкой нескольких каналов доставки

### Основной функционал

- Регистрация и аутентификация пользователей (JWT)
- Разграничение ролей: ADMIN / USER
- Генерация OTP-кодов
- Настройка длины и времени жизни кода
- Отправка кодов через 4 канала:
    - Email (реальная отправка)
    - SMS (эмулятор SMPP)
    - Telegram (Bot API)
    - Файл (сохранение в otp_codes.txt)
- Валидация OTP-кодов
- Управление жизненным циклом кодов

## Технологии

- Java 17
- Spring Boot 4.0.6
- Spring Security + JWT
- PostgreSQL 17
- Docker / Docker Compose
- Maven
- Lombok
- SpringDoc OpenAPI

## Запуск проекта

> **⚠️ Внимание!** Для разработки использовался эмулятор SMPP, который поднимался через докер. Для тестирования - просьба его также поднять у себя. Настройки по нему в application.properties дефолтные

### 1. Запуск базы данных
```bash
docker-compose up -d
```

### 2. Настройка конфигурации

В application.properties заполнить следующие данные своими:

```bash
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
telegram.bot.token=your-telegram-bot-token
```

### 3. Запуск приложения

```bash
mvn spring-boot:run
```

## Структура приложения
```text
src/main/java/com/otp/otpservice/
├── config/          # Конфигурации (SecurityConfig, JwtFilter)
├── constant/        # Константы
├── controller/      # REST контроллеры
├── dao/             # Data Access Layer (JPA)
├── dto/             # Data Transfer Objects
├── entity/          # JPA сущности
├── enums/           # Перечисления (Role, OtpStatus, Channel)
├── exception/       # Глобальный обработчик ошибок
├── notification/    # Каналы уведомлений
├── security/        # JWT утилиты
├── service/         # Бизнес-логика
└── util/            # Вспомогательные утилиты
```

## Тестирование

После запуска приложения документация доступна в Swagger по адресу:
```text
http://localhost:8080/swagger-ui/index.html
```
Прямо в Swagger можно протестировать запросы.  

> **💡 Если Вы пользуетесь Intellij IDEA** - в корне проекта есть [файл с запросами](test-example.http), которые можно запустить прямо в IDE. В данном файле можно наглядно изучить примеры вызовов запросов.

## Эндпоинты

### Аутентификация (доступ без токена)

| Метод | URL | Описание |
|-------|-----|----------|
| POST | `/api/auth/register` | Регистрация нового пользователя |
| POST | `/api/auth/login` | Логин, возвращает JWT токен |

---

### OTP операции (требуют JWT токен)

| Метод | URL | Описание |
|-------|-----|----------|
| POST | `/api/otp/generate` | Генерация и отправка OTP кода |
| POST | `/api/otp/validate` | Проверка OTP кода |

---

### Админ панель (доступно для роли ADMIN)

| Метод | URL | Описание                                            |
|-------|-----|-----------------------------------------------------|
| GET | `/api/admin/config` | Получение текущей конфигурации OTP                  |
| PUT | `/api/admin/config` | Обновление конфигурации OTP                         |
| GET | `/api/admin/users` | Получение списка всех пользователей (кроме админов) |
| DELETE | `/api/admin/users/{id}` | Удаление пользователя с привязанными OTP-кодами     |
