# CommCalcApp

Сервис расчёта коммунальных начислений по лицевому счёту за период.

Приложение принимает запрос по WebSocket с UUID квартиры и периодом в формате `yyyy-MM`, рассчитывает начисления с учётом индивидуального и общедомового потребления и возвращает сумму к оплате.

## Стек

- Java 25
- Spring Boot 4.2.1
- Spring Data JPA (Hibernate)
- Spring WebSocket
- PostgreSQL
- Liquibase
- Lombok
- JUnit 5, Spring Boot Test, Mockito
- Testcontainers (PostgreSQL для тестов)
- Maven

## Архитектура

Проект построен по принципу портов и адаптеров (ports & adapters):

```
ru.lakeevda.commcalcapp
├── application
│   ├── dto              — запросы и ответы (ApartmentRequest, BillingResponse, ErrorResponse)
│   ├── exception        — доменные исключения приложения
│   ├── port
│   │   ├── in           — входящие порты (BillingUseCase, ConsumptionCalculator)
│   │   └── out          — исходящие порты (AccountRepository)
│   └── usecase          — реализация сценария расчёта (BillingUseCaseImpl)
├── domain
│   └── model            — доменная модель лицевого счёта (Account, AccountNumber,
│                          AccountAddress, AccountType)
└── infrastructure
    ├── adapter
    │   ├── repository   — адаптер AccountRepository
    │   └── service      — адаптер ConsumptionCalculator (вызов SQL-функций PostgreSQL)
    ├── config           — конфигурация Spring (UseCaseConfig, WebSocketConfig)
    ├── persistence      — JPA-сущность, маппер и Spring Data репозиторий
    └── websocket        — WebSocket-обработчик CommCalcWebSocketHandler
```

Сценарий расчёта (`BillingUseCaseImpl`):

1. Валидируется период: начало должно быть раньше конца.
2. Находится лицевой счёт квартиры по UUID; проверяется, что это квартира.
3. По квартире находится общедомовой счётчик (дом).
4. Рассчитываются:
   - `Слиц` — стоимость индивидуального потребления квартиры;
   - `Смкд` — сумма индивидуального потребления всех квартир дома;
   - `Собщ` — стоимость общедомового потребления по общедомовому счётчику;
   - `РСобщ = Собщ - Смкд`;
   - `РСкв = РСобщ / N`, где `N` — количество квартир в доме;
   - `Итог = Слиц + РСкв` с округлением до 2 знаков.
5. Возвращается UUID квартиры, адрес и итоговая сумма.

## WebSocket API

- Адрес: `ws://localhost:8080/ws/comm-calc`
- Разрешённый Origin: `http://localhost:8080`
- Формат сообщений: JSON

### Запрос

```json
{
  "accountNumber": "UUID лицевого счёта квартиры",
  "startPeriod": "2026-10",
  "endPeriod": "2026-10"
}
```

Поля:
- `accountNumber` — обязательный, UUID квартиры;
- `startPeriod` — обязательный, формат `yyyy-MM`, первый месяц периода включительно;
- `endPeriod` — обязательный, формат `yyyy-MM`, последний месяц периода включительно.

Период расчёта — полуинтервал `[начало startPeriod, начало месяца после endPeriod)`:
показания берутся на начало периода включительно (`<=`) и строго до 1-го числа следующего за `endPeriod` месяца (`<`).
Например, для `2026-10`..`2026-10` расчёт идёт за октябрь: с показания на `2026-10-01 00:00:00` по показание до `2026-11-01 00:00:00`.

### Успешный ответ

```json
{
  "accountNumber": "UUID лицевого счёта квартиры",
  "address": "ул. Ленина, 1, кв. 1",
  "totalAmount": 125.00
}
```

### Ответ с ошибкой

```json
{
  "error": "Лицевой счёт не найден: invalid-uuid-not-exist"
}
```

Возможные ошибки:
- ошибка валидации запроса (пустые поля, неверный формат периода);
- `AccountNotFoundException` — лицевой счёт не найден;
- `AccountNotApartmentException` — передан лицевой счёт дома вместо квартиры;
- `BuildingNotFoundException` — для квартиры не найден дом / в доме нет квартир;
- `InvalidPeriodException` — некорректный период;
- ошибки БД и расчётных функций.

## Конфигурация

Параметры берутся из файла `.env` (см. `.env.example`):

```properties
APP_PORT=8080

POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=comm_calc_db
POSTGRES_SCHEMA=testrsch
POSTGRES_USERNAME=postgres
POSTGRES_PASSWORD=change_me
```

## База данных

- Схема: `testrsch`.
- Начальное наполнение: `src/main/resources/db/init/test_db.sql`.
- UUID квартир при инициализации генерируются случайно (`gen_random_uuid()`), UUID домов фиксированные.
- Расчётные SQL-функции применяются через Liquibase:
  - `src/main/resources/db/changelog/changelog-master.xml`;
  - `calculate_consumption` — единый расчёт стоимости потребления по лицевому счёту (квартира или дом: показания × тариф) для `Слиц` и `Собщ`;
  - `sum_private_consumption_in_building` — расчёт `Смкд` (сумма по квартирам дома через `calculate_consumption`);

## Запуск

### Через Docker Compose

```bash
docker compose up --build
```

Сервис будет доступен на `http://localhost:8080`, WebSocket — на `ws://localhost:8080/ws/comm-calc`.

### Локально

1. Поднять PostgreSQL (например, `docker compose up -d comm-calc-postgres`).
2. Создать `.env` на основе `.env.example`.
3. Запустить приложение:

```bash
./mvnw spring-boot:run
```

На Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## Тесты

Для интеграционных и E2E-тестов требуется запущенный Docker (Testcontainers).

Unit-тесты (Surefire, `*Test`):

```bash
./mvnw test
```

Все тесты, включая интеграционные и E2E (Failsafe, `*IT` и `*IntegrationTest`, фаза `verify`):

```bash
./mvnw clean verify
```

На Windows:

```powershell
.\mvnw.cmd clean verify
```

Основные тесты:
- `AccountTest`, `AccountMapperTest` — доменная модель и маппинг;
- `BillingUseCaseTest` — расчёт начислений и обработка ошибок на реальной БД;
- `ConsumptionCalculatorTest` — вызовы SQL-функций расчёта;
- `CommCalcWebSocketHandlerIT` — E2E-проверка WebSocket: реальное соединение, отправка JSON-запроса и проверка ответа.
