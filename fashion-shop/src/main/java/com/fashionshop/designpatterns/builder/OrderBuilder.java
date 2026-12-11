package com.fashionshop.designpatterns.builder;

import com.fashionshop.model.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * ШАБЛОН: Builder (пораждащ).
 * Поръчката е сложен обект (клиент, редове, отстъпка, такси, общa сума). Builder-ът
 * събира частите стъпка по стъпка, валидира ги и изчислява сумите на едно място.
 */
public class OrderBuilder {

    private record Line(Inventory inventory, int quantity) {}

    private Customer customer;
    private Discount discount;
    private BigDecimal discountAmount = BigDecimal.ZERO;
    private BigDecimal shippingFee = BigDecimal.ZERO;
    private BigDecimal giftWrapFee = BigDecimal.ZERO;
    private final List<Line> lines = new ArrayList<>();

    public OrderBuilder customer(Customer customer) { this.customer = customer; return this; }

    public OrderBuilder addLine(Inventory inventory, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Количеството трябва да е положително число.");
        lines.add(new Line(inventory, quantity));
        return this;
    }

    public OrderBuilder discount(Discount discount, BigDecimal amount) {
        this.discount = discount;
        this.discountAmount = amount == null ? BigDecimal.ZERO : amount;
        return this;
    }

    public OrderBuilder shippingFee(BigDecimal fee) { this.shippingFee = fee; return this; }

    public OrderBuilder giftWrapFee(BigDecimal fee) { this.giftWrapFee = fee; return this; }

    public Order build() {
        if (customer == null) throw new IllegalStateException("Поръчката трябва да има клиент.");
        if (lines.isEmpty()) throw new IllegalStateException("Поръчката трябва да съдържа поне един артикул.");

        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus(OrderStatus.PENDING);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (Line line : lines) {
            OrderItem item = new OrderItem(line.inventory(), line.quantity());
            order.addItem(item);
            subtotal = subtotal.add(item.getLineTotal());
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountCapped = discountAmount.min(subtotal).setScale(2, RoundingMode.HALF_UP);

        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setDiscountAmount(discountCapped);
        order.setShippingFee(shippingFee.setScale(2, RoundingMode.HALF_UP));
        order.setGiftWrapFee(giftWrapFee.setScale(2, RoundingMode.HALF_UP));
        order.setTotal(subtotal.subtract(discountCapped).add(order.getShippingFee()).add(order.getGiftWrapFee()));
        return order;
    }
}
