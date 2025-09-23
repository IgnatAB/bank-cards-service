# Bank Cards Service — Тестовое задание


Краткое описание: сервис управления банковскими картами (Java + Spring Boot). 
Реализует базовые операции управления картами и пользователями.

---

# Стек технологий
- Java 17
- Spring Boot 3.2.4
- Spring Security + JWT
- Spring Data JPA (Hibernate)
- PostgreSQL
- Liquibase
- Docker / Docker Compose
- Swagger (OpenAPI)


# Роли и Возможности
- **ADMIN**
  - Создаёт, блокирует, активирует, удаляет карты
  - Управляет пользователями
  - Просматривает все карты
- **USER**
  - Просматривает свои карты (поиск + пагинация)
  - Запрашивает блокировку карты
  - Переводы между своими картами
  - Просмотр баланса

# Атрибуты карты
- Номер карты (хранится зашифрованным, отображается маской: "**** **** **** 1234")
- Владелец
- Срок действия
- Статус: 'ACTIVE', 'BLOCKED', 'EXPIRED' и  'REQUEST_BLOCK'
- Баланс

При первом запуске автоматически создается 
пользователь с правами админа для работы с пользователями и картами.
Для простоты проверки ЭП карты создаются с начальным балансом 100.

---

# Требования
- Docker + Docker Compose
- Maven 3.9+
- JDK 17+

# Конфигурация
Все переменные окружения вынесены в файл '.env'.  
Для удобства локальной разработки значения продублированы в application.yml как дефолты.  
Это позволяет запускать проект:
- напрямую из IDE (mvn spring-boot:run), даже без .env
- или через Docker Compose (переменные берутся из .env)

Если запустили проект через Docker, а затем хотите запустить через IDE, 
остановите контейнер bank-cards-app.


# Локальный запуск
mvn clean spring-boot:run -pl bank-cards-impl

После старта сервер доступен на:
http://localhost:8099

Swagger UI (для просмотра и тестирования API):
http://localhost:8099/swagger-ui.html


# Запуск через Docker

Перед запуском через Docker соберите JAR-файл приложения:
mvn clean package -pl bank-cards-impl

Запуск через Docker
docker compose up --build

После старта:
API доступно на http://localhost:8099
Swagger UI: http://localhost:8099/swagger-ui.html
PostgreSQL: localhost:5450

# файл .env
```env
POSTGRES_DB=bankcards_db
POSTGRES_USER=bankcards_user
POSTGRES_PASSWORD=secret
POSTGRES_PORT=5450
APP_PORT=8089
```