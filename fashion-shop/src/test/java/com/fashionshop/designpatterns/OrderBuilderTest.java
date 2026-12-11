package com.fashionshop.designpatterns;

import static org.junit.jupiter.api.Assertions.*;

import com.fashionshop.designpatterns.builder.OrderBuilder;
import com.fashionshop.exception.InsufficientStockException;
import com.fashionshop.model.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OrderBuilderTest {

    private static BigDecimal bd(String v) { return new BigDecimal(v); }

    private static Inventory variant(String price, String size, String color, int qty) {
        Product p = new Product();
        p.setName("Тениска");
        p.setPrice(bd(price));
        return new Inventory(p, size, color, qty);
    }

    @Test
    @DisplayName("Builder изчислява междинна сума, отстъпка, такси и крайна сума")
    void totals() {
        Order o = new OrderBuilder()
                .customer(new Customer())
                .addLine(variant("40.00", "M", "Черен", 10), 2)
                .addLine(variant("25.50", "L", "Бял", 5), 1)
                .discount(null, bd("10.55"))
                .shippingFee(bd("5.99"))
                .giftWrapFee(bd("3.00"))
                .build();
        assertEquals(bd("105.50"), o.getSubtotal());
        assertEquals(bd("10.55"), o.getDiscountAmount());
        assertEquals(bd("103.94"), o.getTotal());
        assertEquals(2, o.getItems().size());
        assertEquals(OrderStatus.PENDING, o.getStatus());
    }

    @Test
    @DisplayName("Отстъпката не може да надвиши междинната сума")
    void discountCapped() {
        Order o = new OrderBuilder().customer(new Customer())
                .addLine(variant("20.00", "S", "Син", 3), 1)
                .discount(null, bd("50.00")).build();
        assertEquals(bd("20.00"), o.getDiscountAmount());
        assertEquals(bd("0.00"), o.getTotal());
    }

    @Test
    @DisplayName("Редът в поръчката пази размер, цвят и цена към момента на поръчката")
    void orderItemSnapshot() {
        Inventory inv = variant("40.00", "M", "Черен", 10);
        Order o = new OrderBuilder().customer(new Customer()).addLine(inv, 1).build();
        inv.getProduct().setPrice(bd("99.00"));
        OrderItem item = o.getItems().get(0);
        assertEquals("M", item.getSizeLabel());
        assertEquals("Черен", item.getColorName());
        assertEquals(bd("40.00"), item.getUnitPrice());
    }

    @Test
    @DisplayName("Поръчка без клиент или без артикули не може да бъде изградена")
    void validation() {
        assertThrows(IllegalStateException.class, () -> new OrderBuilder().addLine(variant("10", "S", "Червен", 1), 1).build());
        assertThrows(IllegalStateException.class, () -> new OrderBuilder().customer(new Customer()).build());
        assertThrows(IllegalArgumentException.class, () -> new OrderBuilder().addLine(variant("10", "S", "Червен", 1), 0));
    }

    // ---- Тестове за проверка на наличности ----

    @Test
    @DisplayName("Наличност: успешно намаляване след поръчка")
    void stockDecrease() {
        Inventory inv = variant("10", "M", "Черен", 5);
        inv.decrease(3);
        assertEquals(2, inv.getQuantity());
    }

    @Test
    @DisplayName("Наличност: не може да се поръчат повече бройки от наличните")
    void stockNotOversold() {
        Inventory inv = variant("10", "M", "Черен", 2);
        assertThrows(InsufficientStockException.class, () -> inv.decrease(3));
        assertEquals(2, inv.getQuantity());
    }

    @Test
    @DisplayName("Наличност: поръчка на точно наличното количество е допустима")
    void stockExactAmount() {
        Inventory inv = variant("10", "M", "Черен", 4);
        inv.decrease(4);
        assertEquals(0, inv.getQuantity());
        assertThrows(InsufficientStockException.class, () -> inv.ensureAvailable(1));
    }

    @Test
    @DisplayName("Наличност: възстановяване при анулиране")
    void stockRestore() {
        Inventory inv = variant("10", "M", "Черен", 1);
        inv.decrease(1);
        inv.increase(1);
        assertEquals(1, inv.getQuantity());
        assertThrows(IllegalArgumentException.class, () -> inv.increase(0));
    }

    @Test
    @DisplayName("Количка: изчисляване на междинна стойност")
    void cartSubtotal() {
        Cart cart = new Cart();
        cart.getItems().add(new CartItem(cart, variant("30.00", "M", "Черен", 9), 2));
        cart.getItems().add(new CartItem(cart, variant("12.50", "L", "Бял", 9), 1));
        assertEquals(bd("72.50"), cart.getSubtotal());
        assertEquals(3, cart.getItemCount());
    }
}
