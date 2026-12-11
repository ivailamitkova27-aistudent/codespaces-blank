# Fashion Shop – уеб система за електронна търговия с дрехи и модни аксесоари

Курсов проект: Java 17 · Spring Boot 3.3 · Spring MVC + Thymeleaf · Spring Data JPA · H2 · Maven.
Приложени са 8 Design Patterns: Factory Method, Builder (пораждащи) · Adapter, Decorator, Facade (структурни) · Strategy, State, Observer (поведенчески).

## Изисквания
- JDK 17 или по-нов
- Maven 3.8+ (или IDE: IntelliJ IDEA / Eclipse / VS Code с Maven поддръжка)
- Достъп до интернет при първото стартиране (теглят се Maven зависимостите)

## Стартиране
```bash
mvn spring-boot:run
```
След това отворете http://localhost:8080

Изпълнение на тестовете:
```bash
mvn test
```
Пакетиране в един изпълним JAR:
```bash
mvn clean package
java -jar target/fashion-shop-1.0.0.jar
```

## Тестови акаунти
| Роля | Имейл | Парола |
|------|-------|--------|
| Администратор | admin@fashionshop.bg | admin123 |
| Клиент | client@fashionshop.bg | client123 |

Клиентът има един запазен адрес (Пловдив). Базата е H2 **в паметта** – при всяко стартиране се зарежда наново
с примерни данни (4 главни категории, подкатегории, 21 продукта с размери/цветове/наличности и 3 промо кода).
H2 конзола: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:fashionshop`, потребител `sa`, без парола).

## Промо кодове
| Код | Правило | Алгоритъм (Strategy) |
|-----|---------|----------------------|
| SUMMER10 | 10% върху цялата поръчка | PercentageDiscountStrategy |
| MINUS20 | 20 лв. фиксирана отстъпка | FixedAmountDiscountStrategy |
| BIG15 | 15% при поръчка над 200 лв. | ThresholdDiscountStrategy |

## Сценарий за демонстрация
1. Влезте като клиент → **Каталог** → филтрирайте по категория/размер/цвят/материал/цена.
2. Отворете продукт, изберете размер и цвят, добавете в количката (опитайте повече бройки от наличните → грешка).
3. **Количка** → променете количество → **Към плащане** → въведете код `SUMMER10`, изберете подаръчна опаковка → **Преизчисли**.
4. Платете с карта `4111 1111 1111 1111`, валидност `12/30`, CVV `123` (карта, завършваща на `0000`, се отказва) или с наложен платеж.
5. **Моите поръчки** → детайли → анулиране (допустимо само при статус „Очаква потвърждение“ / „Потвърдена“).
6. Влезте като администратор → **Поръчки** → сменете статуса (Потвърдена → Изпратена → Доставена); клиентът получава известие
   (**Известия**), а при анулиране наличностите се връщат.
7. Администратор → **Продукти** (добавяне, редакция, деактивиране, изтриване), **Наличности**, **Категории**, **Отстъпки**.

## Структура на проекта
```
src/main/java/com/fashionshop
├── model/            JPA същности и enum-и (Customer, Address, Category, Product, ProductImage, Inventory,
│                     Cart, CartItem, Order, OrderItem, Payment, Shipment, Discount, Notification)
├── repository/       Spring Data JPA хранилища
├── service/          бизнес логика (CartService, OrderService, DiscountService, ...)
├── controller/       MVC контролери
├── dto/              форми и заявки
├── config/           конфигурация, сесия/достъп, начални данни (DataInitializer)
├── exception/        бизнес изключения
└── designpatterns/   strategy · factory · adapter · decorator · builder · state · observer · facade
src/main/resources/templates   Thymeleaf шаблони (клиентски + admin/)
src/test/java                  JUnit 5 тестове за шаблоните, цените, отстъпките, поръчките и наличностите
docs/                          ER диаграма, UML диаграма, техническа документация
```
