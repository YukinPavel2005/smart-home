# Умный дом

![build](https://github.com/YukinPavel2005/smart-home/actions/workflows/build.yml/badge.svg)

Семестровый проект по ПИнж, вариант «Система умного дома с IoT-интеграцией».

REST API на Spring Boot для управления устройствами в комнатах: свет, кофемашина, колонки, чайник,
микроволновка. Есть режимы (ужин, утро, учёба), которые сами выставляют устройства на нужный уровень,
ручное управление, история показаний, графики, отчёты и уведомления в реальном времени.

Фронтенда в проекте нет, всё проверяется через Swagger UI.

## Стек

- Java 17, Spring Boot 3.5, Maven
- Spring Web, Spring Data JPA, Spring Security, Validation
- PostgreSQL
- JWT (jjwt), токены в HttpOnly cookie
- springdoc-openapi (Swagger UI)
- Apache POI (отчёты xlsx), JFreeChart (графики), Jackson YAML (импорт режимов)

## Запуск

1. Установить PostgreSQL и создать базу:
   ```sql
   CREATE DATABASE smart_home;
   ```
2. По умолчанию подключение `postgres` / `postgres` на `localhost:5432`. Если у вас другие логин
   или пароль, задайте переменные окружения `DB_USERNAME` и `DB_PASSWORD`
   (или поменяйте `src/main/resources/application.yml`).
3. Запустить:
   ```bash
   ./mvnw spring-boot:run
   ```
   На Windows: `mvnw.cmd spring-boot:run`. Или просто запустить `SmartHomeApplication` из IntelliJ IDEA.
4. Открыть Swagger: http://localhost:8080/swagger-ui.html

При первом запуске таблицы создаются сами, а в пустую базу добавляются роли, пользователи,
три комнаты с устройствами, режимы из `modes.yaml` и история показаний за неделю.

Вместо этого можно восстановить готовый дамп:
```bash
psql -U postgres -d smart_home -f db/smart_home_dump.sql
```

### Пользователи

| Логин   | Пароль     | Роль    | Что может                                      |
|---------|------------|---------|------------------------------------------------|
| admin   | admin123   | ADMIN   | всё, включая пользователей, роли и права       |
| manager | manager123 | MANAGER | комнаты, устройства, режимы, отчёты            |
| user    | user1234   | USER    | только просмотр                                |

В Swagger сначала выполните `POST /api/auth/login`, дальше все запросы идут уже авторизованными.

## Структура

```
src/main/java/com/smarthome
├── config        настройки безопасности, Swagger, логирование (AOP), начальные данные
├── controller    REST-контроллеры
├── dto           объекты запросов и ответов
├── entity        JPA-сущности и enum'ы
├── exception     свои исключения и общий обработчик ошибок
├── repository    Spring Data репозитории
├── security      JWT, фильтр, работа с cookie
├── service       бизнес-логика
└── validation    свои аннотации валидации
```

## Модели

![Диаграмма классов](docs/class-diagram.png)

- `Room` - комната: расположение, менеджер (`User`), устройства и текущий режим
- `Device` - устройство: название, тип, мощность в ваттах, включено или нет
- `Mode` - режим: тип и список настроек `ModeSetting` (тип устройства и уровень 0-100 %)
- `Schedule` - расписание: в какое время и по каким дням включать режим в комнате
- `DeviceReading` - показание устройства в момент времени, из них строятся графики и отчёты
- `User`, `Role`, `Permission` - пользователи и права вида `ROOM:WRITE`
- `RefreshToken` - хэш refresh-токена (сам токен в базе не хранится)

## API

Основные запросы по заданию:

| Метод | Адрес                          | Что делает                                         |
|-------|--------------------------------|----------------------------------------------------|
| PUT   | `/api/mode/{id}/settings`      | изменить настройки режима (список DeviceTargetDTO) |
| GET   | `/api/room/status?roomId=1`    | последнее состояние устройств в комнате            |
| POST  | `/api/devices`                 | данные с устройства (регистрация с параметрами)    |
| POST  | `/api/devices/{id}/data`       | текущие показания устройства                       |

Остальное:

- CRUD: `/api/room`, `/api/devices`, `/api/mode`, `/api/schedules`, `/api/readings`, `/api/users`, `/api/roles`, `/api/permissions`
- `PUT /api/room/{id}/mode/{modeId}` - включить режим в комнате
- `POST /api/mode/import` - загрузить режимы из yaml-файла (новые добавляются, существующие обновляются)
- `GET /api/devices/{id}/chart?hours=24`, `GET /api/room/{id}/chart` - графики мощности (PNG)
- `GET /api/reports/devices`, `GET /api/reports/rooms` - отчёты в xlsx или csv (`format=csv`), с энергией и стоимостью
- `GET /api/room/{id}/energy?from=&to=` - энергия комнаты за период и её стоимость по тарифу (по умолчанию за сегодня)
- `GET /api/notifications/stream` - SSE-лента событий, `GET /api/notifications` - последние события
- `/api/auth/register`, `/login`, `/refresh`, `/logout`, `/me` - авторизация

### Пример настроек режима

```json
[
  { "deviceType": "LIGHT", "value": 40 },
  { "deviceType": "SPEAKERS", "value": 25 }
]
```

### Пример yaml для импорта

```yaml
modes:
  - type: dinner
    settings:
      light: 40
      speakers: 25
  - type: morning
    settings:
      coffee_machine: 100
      kettle: 100
```

## Авторизация

- Stateless, сессий на сервере нет.
- После входа сервер ставит две HttpOnly cookie: `access_token` (JWT на 15 минут) и `refresh_token` (на 7 дней).
- Access-токен на сервере не хранится, права пользователя лежат внутри токена.
- Refresh-токен в базе хранится только как SHA-256 хэш. При обновлении старый токен отзывается и выдаётся новый.
- Доступ к запросам проверяется через `@PreAuthorize` по правам (`ROOM:READ`, `DEVICE:WRITE` и т.д.).

## Автоматика

`AutomationService` раз в 30 секунд проверяет показания устройств:

- чайник, микроволновка и кофемашина выключаются сами, если работают дольше заданного времени;
- если суммарная мощность комнаты больше лимита, выключается самое мощное устройство (кроме света).

Лимит в комнате проверяется и сразу, при включении устройства или режима. О каждом выключении
приходит уведомление. Настройки в `application.yml`:

```yaml
app:
  automation:
    auto-off-minutes:
      KETTLE: 5
      MICROWAVE: 10
      COFFEE_MACHINE: 15
    room-power-limit: 4000
```

## Расписание

Режим можно включать по времени: например, по будням в 07:00 на кухне включается «Утро».
`ScheduleService` раз в минуту ищет расписания на текущее время и день недели и включает режим.
За день расписание срабатывает один раз. В ответе `GET /api/schedules` есть время следующего запуска.

```json
{ "roomId": 1, "modeId": 2, "time": "07:00", "days": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"], "enabled": true }
```

## Стоимость энергии

Тариф задаётся в `application.yml` (`app.energy.price`, руб. за кВт·ч). Энергия считается по показаниям:
мощность держится до следующего показания. Стоимость есть в отчётах и в `GET /api/room/{id}/energy`.

## Тесты

```bash
./mvnw test
```

Интеграционные тесты поднимают приложение на базе H2 в памяти, поэтому PostgreSQL для них не нужен.
Проверяются вход и cookie, обновление токена, права ролей (401 и 403), CRUD комнат, валидация,
настройки режимов, импорт yaml и расписание. Тесты запускаются в GitHub Actions при каждом пуше.

## Логи

Все вызовы контроллеров и сервисов логируются через аспект `LoggingAspect`, плюс отдельные
сообщения в сервисах. Логи пишутся в консоль и в файл `logs/smart-home.log`.
