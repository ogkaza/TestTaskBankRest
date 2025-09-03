Система управления банковскими картами

Описание проекта
Backend-приложение на Spring Boot для управления банковскими картами. Поддерживает создание, управление, просмотр карт, переводы между картами пользователя, а также администрирование (блокировка, активация, удаление карт). Реализована аутентификация и авторизация с ролями USER и ADMIN через Spring Security и JWT. Данные хранятся в PostgreSQL, миграции управляются через Liquibase. API документирован с помощью Swagger UI.

Основные возможности
Для пользователей (USER):
Создание карт.
Просмотр своих карт (с фильтрацией по номеру или статусу, постраничная выдача).
Переводы между своими картами.
Проверка баланса.

Для администраторов (ADMIN):
Создание, блокировка, активация, удаление карт.
Просмотр всех пользователей и карт.

Безопасность:
Маскирование номеров карт (**** **** **** 1234).
Ролевой доступ через JWT.
Шифрование паролей с помощью BCrypt.

Атрибуты карты:
Номер карты (уникальный, маскируется при отображении).
Владелец (связан с пользователем).
Срок действия (дата).
Статус (ACTIVE, BLOCKED, EXPIRED).
Баланс (double).

Технологии:
Java 21, Spring Boot 3.4.0
Spring Security (JWT-аутентификация, роли USER и ADMIN)
Spring Data JPA (работа с базой данных)
PostgreSQL (база данных)
Liquibase (миграции, db/migration/changelog-master.yml)
Swagger UI (документация API, доступна на /swagger-ui)
Docker (развёртывание через docker-compose.yml)
Maven (сборка проекта)

Структура проекта:
src/main/java/com/example/bankcards:
config: Конфигурация Spring Security и JWT.
controller: REST-контроллеры (CardController, UserController).
service: Бизнес-логика (CardService, UserService).
repository: Репозитории JPA (CardRepository, UserRepository, RoleRepository).
entity: Сущности (Card, User, Role, StatusCard).
dto: DTO для API (CardDto, UserDto, TransferDto).
src/main/resources:
application.yml: Конфигурация приложения (PostgreSQL, Liquibase, Swagger).
db/migration/changelog-master.yml: Главный файл Liquibase, включает init_tables_v1.yml.
Dockerfile, docker-compose.yml: Для развёртывания.
