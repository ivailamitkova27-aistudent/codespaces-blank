package com.fashionshop.config;

import com.fashionshop.model.*;
import com.fashionshop.repository.*;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Зарежда примерни данни при стартиране (базата е H2 в паметта).
 * Акаунти за тест:  admin@fashionshop.bg / admin123   и   client@fashionshop.bg / client123
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository customers;
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final DiscountRepository discounts;
    private final AddressRepository addresses;
    private final PasswordEncoder encoder;

    public DataInitializer(CustomerRepository customers, CategoryRepository categories, ProductRepository products,
                           DiscountRepository discounts, AddressRepository addresses, PasswordEncoder encoder) {
        this.customers = customers;
        this.categories = categories;
        this.products = products;
        this.discounts = discounts;
        this.addresses = addresses;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (customers.count() > 0) return;
        seedUsers();
        seedCatalog();
        seedDiscounts();
    }

    // ---------------- Потребители ----------------

    private void seedUsers() {
        Customer admin = new Customer();
        admin.setFirstName("Админ");
        admin.setLastName("Администратор");
        admin.setEmail("admin@fashionshop.bg");
        admin.setPasswordHash(encoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        customers.save(admin);

        Customer client = new Customer();
        client.setFirstName("Мария");
        client.setLastName("Иванова");
        client.setEmail("client@fashionshop.bg");
        client.setPhone("0888123456");
        client.setPasswordHash(encoder.encode("client123"));
        client.setRole(Role.CUSTOMER);
        client = customers.save(client);

        Address a = new Address();
        a.setCustomer(client);
        a.setStreet("ул. Александровска 25");
        a.setCity("Пловдив");
        a.setPostalCode("4000");
        a.setCountry("България");
        a.setDefaultAddress(true);
        addresses.save(a);
    }

    // ---------------- Каталог ----------------

    private void seedCatalog() {
        Category men = categories.save(new Category("Мъже", null));
        Category women = categories.save(new Category("Жени", null));
        Category kids = categories.save(new Category("Деца", null));
        Category acc = categories.save(new Category("Аксесоари", null));

        Category menTshirts = categories.save(new Category("Тениски", men));
        Category menShirts = categories.save(new Category("Ризи", men));
        Category menPants = categories.save(new Category("Панталони и дънки", men));
        Category menJackets = categories.save(new Category("Якета", men));

        Category womenDresses = categories.save(new Category("Рокли", women));
        Category womenTops = categories.save(new Category("Блузи и топове", women));
        Category womenJeans = categories.save(new Category("Дънки", women));
        Category womenJackets = categories.save(new Category("Якета и палта", women));

        Category kidsClothes = categories.save(new Category("Детски дрехи", kids));

        Category bags = categories.save(new Category("Чанти", acc));
        Category belts = categories.save(new Category("Колани", acc));
        Category hats = categories.save(new Category("Шапки и шалове", acc));
        Category glasses = categories.save(new Category("Слънчеви очила", acc));

        String[] clothesSizes = {"S", "M", "L", "XL"};
        String[] jeansSizes = {"28", "30", "32", "34"};

        // Мъже
        add("MEN-TS-001", "Класическа памучна тениска", "Мека тениска от 100% памук с кръгло деколте. Подходяща за всеки ден.",
                "24.90", "UrbanLine", "Памук", "Лято", Gender.MEN, menTshirts, "shirt",
                clothesSizes, new String[]{"Бял", "Черен", "Тъмносин"}, 12);
        add("MEN-TS-002", "Поло тениска Slim Fit", "Елегантна поло тениска с класическа яка и прилепнала кройка.",
                "39.90", "UrbanLine", "Памук пике", "Лято", Gender.MEN, menTshirts, "shirt",
                clothesSizes, new String[]{"Бордо", "Зелен"}, 8);
        add("MEN-SH-001", "Бизнес риза с дълъг ръкав", "Класическа риза за офиса от лесна за гладене тъкан.",
                "59.90", "Gentleman", "Памук/Полиестер", "Целогодишно", Gender.MEN, menShirts, "shirt",
                clothesSizes, new String[]{"Бял", "Светлосин"}, 10);
        add("MEN-SH-002", "Ленена риза с къс ръкав", "Лека и въздушна риза от лен за топлите дни.",
                "64.90", "Gentleman", "Лен", "Лято", Gender.MEN, menShirts, "shirt",
                clothesSizes, new String[]{"Бежов", "Бял"}, 6);
        add("MEN-JE-001", "Дънки Regular Fit", "Класически дънки с права кройка и пет джоба.",
                "89.90", "DenimCo", "Деним", "Целогодишно", Gender.MEN, menPants, "pants",
                jeansSizes, new String[]{"Син", "Черен"}, 9);
        add("MEN-PA-001", "Chino панталон", "Смарт-кежуъл панталон от еластичен памук.",
                "79.90", "Gentleman", "Памук/Еластан", "Целогодишно", Gender.MEN, menPants, "pants",
                jeansSizes, new String[]{"Каки", "Тъмносин"}, 7);
        add("MEN-JA-001", "Зимно яке с качулка", "Топло, водоотблъскващо яке с подплата и регулируема качулка.",
                "189.90", "NorthPeak", "Полиестер", "Зима", Gender.MEN, menJackets, "jacket",
                clothesSizes, new String[]{"Черен", "Маслинен"}, 5);

        // Жени
        add("WOM-DR-001", "Лятна рокля с цветя", "Лека рокля до коляното с флорален принт и колан на талията.",
                "69.90", "Bella", "Вискоза", "Лято", Gender.WOMEN, womenDresses, "dress",
                clothesSizes, new String[]{"Цветя", "Бял"}, 8);
        add("WOM-DR-002", "Елегантна вечерна рокля", "Дълга рокля за специални поводи с гладка кройка.",
                "149.90", "Bella", "Сатен", "Целогодишно", Gender.WOMEN, womenDresses, "dress",
                clothesSizes, new String[]{"Черен", "Бордо"}, 4);
        add("WOM-TO-001", "Блуза с дантела", "Нежна блуза с дантелени детайли по ръкавите.",
                "44.90", "Bella", "Памук/Дантела", "Пролет", Gender.WOMEN, womenTops, "shirt",
                clothesSizes, new String[]{"Бял", "Пудра"}, 9);
        add("WOM-TO-002", "Топ с тънки презрамки", "Базов топ за лятото, подходящ за комбиниране.",
                "19.90", "UrbanLine", "Памук", "Лято", Gender.WOMEN, womenTops, "shirt",
                clothesSizes, new String[]{"Черен", "Бял", "Червен"}, 14);
        add("WOM-JE-001", "Дънки Skinny с висока талия", "Еластични дънки с висока талия и прилепнала кройка.",
                "84.90", "DenimCo", "Деним/Еластан", "Целогодишно", Gender.WOMEN, womenJeans, "pants",
                jeansSizes, new String[]{"Син", "Светлосин"}, 10);
        add("WOM-JA-001", "Дълго вълнено палто", "Топло палто с двуредно закопчаване за студените месеци.",
                "229.90", "NorthPeak", "Вълна", "Зима", Gender.WOMEN, womenJackets, "jacket",
                clothesSizes, new String[]{"Камел", "Черен"}, 4);

        // Деца
        add("KID-001", "Детски суичър с динозавър", "Мек суичър с щампа за деца от 4 до 10 години.",
                "34.90", "LittleStep", "Памук", "Есен", Gender.KIDS, kidsClothes, "jacket",
                new String[]{"104", "116", "128", "140"}, new String[]{"Зелен", "Син"}, 8);

        // Аксесоари
        add("ACC-BAG-001", "Кожена дамска чанта", "Чанта през рамо от естествена кожа с регулируема дръжка.",
                "119.90", "Bella", "Естествена кожа", "Целогодишно", Gender.WOMEN, bags, "accessory",
                new String[]{"Един размер"}, new String[]{"Черен", "Кафяв"}, 6);
        add("ACC-BAG-002", "Раница за ежедневие", "Устойчива на вода раница с отделение за лаптоп.",
                "74.90", "NorthPeak", "Полиестер", "Целогодишно", Gender.UNISEX, bags, "accessory",
                new String[]{"Един размер"}, new String[]{"Черен", "Сив"}, 10);
        add("ACC-BEL-001", "Кожен колан", "Класически колан от естествена кожа с метална катарама.",
                "39.90", "Gentleman", "Естествена кожа", "Целогодишно", Gender.MEN, belts, "accessory",
                new String[]{"90", "100", "110"}, new String[]{"Черен", "Кафяв"}, 8);
        add("ACC-HAT-001", "Вълнена шапка", "Топла плетена шапка за зимата.",
                "22.90", "NorthPeak", "Вълна", "Зима", Gender.UNISEX, hats, "accessory",
                new String[]{"Един размер"}, new String[]{"Сив", "Черен", "Червен"}, 15);
        add("ACC-SCA-001", "Копринен шал", "Лек шал с фин принт, подходящ като аксесоар към всяка визия.",
                "49.90", "Bella", "Коприна", "Пролет", Gender.WOMEN, hats, "accessory",
                new String[]{"Един размер"}, new String[]{"Цветя", "Син"}, 7);
        add("ACC-SUN-001", "Слънчеви очила Aviator", "Класически очила с UV400 защита.",
                "59.90", "SunStyle", "Метал", "Лято", Gender.UNISEX, glasses, "accessory",
                new String[]{"Един размер"}, new String[]{"Златен", "Сребрист"}, 9);

        // Продукт без наличност - за демонстрация на "изчерпан"
        add("MEN-LIM-001", "Лимитирано яке Bomber", "Лимитирана серия - изчерпано.",
                "139.90", "NorthPeak", "Найлон", "Есен", Gender.MEN, menJackets, "jacket",
                new String[]{"M", "L"}, new String[]{"Зелен"}, 0);
    }

    private Product add(String sku, String name, String description, String price, String brand, String material,
                        String season, Gender gender, Category category, String imageType,
                        String[] sizes, String[] colors, int qtyPerVariant) {
        Product p = new Product();
        p.setSku(sku);
        p.setName(name);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setBrand(brand);
        p.setMaterial(material);
        p.setSeason(season);
        p.setGender(gender);
        p.setCategory(category);
        p.setActive(true);
        p.getImages().add(new ProductImage(p, "/img/items/" + imageType + ".svg", true));
        int variant = 0;
        for (String color : colors) {
            for (String size : sizes) {
                // малко разнообразие в наличностите
                int qty = qtyPerVariant == 0 ? 0 : (variant % 7 == 6 ? 0 : Math.max(2, qtyPerVariant - (variant % 4) * 2));
                p.getInventory().add(new Inventory(p, size, color, qty));
                variant++;
            }
        }
        return products.save(p);
    }

    // ---------------- Отстъпки ----------------

    private void seedDiscounts() {
        discounts.save(new Discount("SUMMER10", "10% отстъпка върху цялата поръчка",
                DiscountType.PERCENT, new BigDecimal("10"), BigDecimal.ZERO));
        discounts.save(new Discount("MINUS20", "Фиксирана отстъпка от 20 лв.",
                DiscountType.FIXED, new BigDecimal("20"), BigDecimal.ZERO));
        discounts.save(new Discount("BIG15", "15% отстъпка при поръчка над 200 лв.",
                DiscountType.THRESHOLD, new BigDecimal("15"), new BigDecimal("200")));
    }
}
