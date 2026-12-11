package com.fashionshop.designpatterns.facade;

import com.fashionshop.designpatterns.builder.OrderBuilder;
import com.fashionshop.designpatterns.decorator.BasePrice;
import com.fashionshop.designpatterns.decorator.GiftWrapDecorator;
import com.fashionshop.designpatterns.decorator.PriceComponent;
import com.fashionshop.designpatterns.decorator.ShippingFeeDecorator;
import com.fashionshop.designpatterns.factory.PaymentProcessorFactory;
import com.fashionshop.designpatterns.factory.PaymentRequest;
import com.fashionshop.designpatterns.factory.PaymentResult;
import com.fashionshop.designpatterns.observer.OrderEventPublisher;
import com.fashionshop.designpatterns.observer.OrderStatusEvent;
import com.fashionshop.dto.CheckoutRequest;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.*;
import com.fashionshop.repository.*;
import com.fashionshop.service.CartService;
import com.fashionshop.service.DiscountService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ШАБЛОН: Facade (структурен).
 * Предоставя един прост метод {@link #checkout}, който скрива координацията на
 * десетки стъпки между подсистеми: количка, наличности, отстъпки, ценообразуване,
 * Builder, плащане (Factory + Adapter), доставка, известия (Observer).
 * Целият процес е в една транзакция - при грешка нищо не се записва.
 */
@Service
public class CheckoutFacade {

    private final CustomerRepository customers;
    private final AddressRepository addresses;
    private final OrderRepository orders;
    private final PaymentRepository payments;
    private final ShipmentRepository shipments;
    private final CartService cartService;
    private final DiscountService discountService;
    private final OrderEventPublisher publisher;

    public CheckoutFacade(CustomerRepository customers, AddressRepository addresses, OrderRepository orders,
                          PaymentRepository payments, ShipmentRepository shipments, CartService cartService,
                          DiscountService discountService, OrderEventPublisher publisher) {
        this.customers = customers;
        this.addresses = addresses;
        this.orders = orders;
        this.payments = payments;
        this.shipments = shipments;
        this.cartService = cartService;
        this.discountService = discountService;
        this.publisher = publisher;
    }

    @Transactional
    public Order checkout(Long customerId, CheckoutRequest req) {
        // 1. Клиент, адрес и количка
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new BusinessException("Потребителят не е намерен."));
        Cart cart = cartService.getOrCreate(customerId);
        if (cart.isEmpty()) throw new BusinessException("Количката е празна.");
        if (req.addressId() == null) throw new BusinessException("Изберете адрес за доставка.");
        Address address = addresses.findByIdAndCustomerId(req.addressId(), customerId)
                .orElseThrow(() -> new BusinessException("Избраният адрес не е намерен."));
        if (req.paymentMethod() == null) throw new BusinessException("Изберете метод на плащане.");

        // 2. Проверка на наличностите и активността на продуктите
        for (CartItem item : cart.getItems()) {
            if (!item.getProduct().isActive()) {
                throw new BusinessException("Продуктът \"" + item.getProduct().getName() + "\" вече не се предлага.");
            }
            item.getInventory().ensureAvailable(item.getQuantity());
        }

        // 3. Отстъпка (Strategy)
        BigDecimal subtotal = cart.getSubtotal();
        DiscountService.Applied applied = discountService.apply(req.discountCode(), subtotal);
        BigDecimal discountAmount = applied == null ? BigDecimal.ZERO : applied.amount();

        // 4. Такси (Decorator)
        PriceComponent afterDiscount = new BasePrice(subtotal.subtract(discountAmount), "Артикули след отстъпка");
        PriceComponent withShipping = new ShippingFeeDecorator(afterDiscount);
        BigDecimal shippingFee = withShipping.price().subtract(afterDiscount.price());
        BigDecimal giftWrapFee = BigDecimal.ZERO;
        if (req.giftWrap()) {
            giftWrapFee = new GiftWrapDecorator(withShipping).price().subtract(withShipping.price());
        }

        // 5. Изграждане на поръчката (Builder)
        OrderBuilder builder = new OrderBuilder()
                .customer(customer)
                .discount(applied == null ? null : applied.discount(), discountAmount)
                .shippingFee(shippingFee)
                .giftWrapFee(giftWrapFee);
        for (CartItem item : cart.getItems()) {
            builder.addLine(item.getInventory(), item.getQuantity());
        }
        Order order = builder.build();

        // 6. Плащане (Factory + Adapter). При неуспех се хвърля изключение и транзакцията се връща назад.
        String orderRef = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        PaymentResult result = PaymentProcessorFactory.create(req.paymentMethod()).process(
                new PaymentRequest(order.getTotal(), orderRef, req.cardNumber(), req.expiry(), req.cvv()));
        if (!result.success()) {
            throw new BusinessException("Плащането е неуспешно: " + result.message());
        }

        // 7. Намаляване на наличностите
        for (OrderItem item : order.getItems()) {
            item.getInventory().decrease(item.getQuantity());
        }

        // 8. Записване на поръчка, плащане и доставка
        if (result.status() == PaymentStatus.PAID) {
            order.transitionTo(OrderStatus.CONFIRMED);   // платена с карта -> автоматично потвърдена (State)
        }
        order = orders.save(order);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setMethod(req.paymentMethod());
        payment.setStatus(result.status());
        payment.setAmount(order.getTotal());
        payment.setTransactionRef(result.transactionRef());
        payment.setCardLast4(result.cardLast4());
        if (result.status() == PaymentStatus.PAID) payment.setPaidAt(LocalDateTime.now());
        payments.save(payment);

        Shipment shipment = new Shipment();
        shipment.setOrder(order);
        shipment.setAddress(address);
        shipment.setAddressSnapshot(address.getFullText());
        shipment.setStatus(ShipmentStatus.PREPARING);
        shipments.save(shipment);

        order.setPayment(payment);
        order.setShipment(shipment);

        // 9. Изчистване на количката и известяване (Observer)
        cartService.clear(customerId);
        publisher.publish(new OrderStatusEvent(order.getId(), customerId, null, order.getStatus(), LocalDateTime.now()));
        return order;
    }

    /** Предварителен изчислен преглед на сумите за страницата за плащане (без запис). */
    @Transactional(readOnly = true)
    public Preview preview(Long customerId, String discountCode, boolean giftWrap) {
        Cart cart = cartService.getOrCreate(customerId);
        BigDecimal subtotal = cart.getSubtotal();
        BigDecimal discount = BigDecimal.ZERO;
        String info = null;
        String error = null;
        try {
            DiscountService.Applied a = discountService.apply(discountCode, subtotal);
            if (a != null) { discount = a.amount(); info = a.description(); }
        } catch (BusinessException e) {
            error = e.getMessage();
        }
        PriceComponent base = new BasePrice(subtotal.subtract(discount), "Артикули след отстъпка");
        PriceComponent withShipping = new ShippingFeeDecorator(base);
        PriceComponent total = giftWrap ? new GiftWrapDecorator(withShipping) : withShipping;
        return new Preview(subtotal, discount, withShipping.price().subtract(base.price()),
                giftWrap ? GiftWrapDecorator.GIFT_WRAP_FEE : BigDecimal.ZERO, total.price(), info, error);
    }

    /** Изчислени суми за страницата за плащане (клас с гетъри за Thymeleaf). */
    public static final class Preview {
        private final BigDecimal subtotal, discount, shipping, giftWrap, total;
        private final String discountInfo, discountError;

        public Preview(BigDecimal subtotal, BigDecimal discount, BigDecimal shipping, BigDecimal giftWrap,
                       BigDecimal total, String discountInfo, String discountError) {
            this.subtotal = subtotal; this.discount = discount; this.shipping = shipping;
            this.giftWrap = giftWrap; this.total = total;
            this.discountInfo = discountInfo; this.discountError = discountError;
        }

        public BigDecimal getSubtotal() { return subtotal; }
        public BigDecimal getDiscount() { return discount; }
        public BigDecimal getShipping() { return shipping; }
        public BigDecimal getGiftWrap() { return giftWrap; }
        public BigDecimal getTotal() { return total; }
        public String getDiscountInfo() { return discountInfo; }
        public String getDiscountError() { return discountError; }
    }
}
