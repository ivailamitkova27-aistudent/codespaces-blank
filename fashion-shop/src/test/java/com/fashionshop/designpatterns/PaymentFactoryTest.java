package com.fashionshop.designpatterns;

import static org.junit.jupiter.api.Assertions.*;

import com.fashionshop.designpatterns.adapter.*;
import com.fashionshop.designpatterns.adapter.PaymentGateway.CardDetails;
import com.fashionshop.designpatterns.factory.*;
import com.fashionshop.model.PaymentMethod;
import com.fashionshop.model.PaymentStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PaymentFactoryTest {

    private static PaymentRequest card(String number, String expiry, String cvv) {
        return new PaymentRequest(new BigDecimal("59.90"), "ORD-1", number, expiry, cvv);
    }

    @Test
    @DisplayName("Фабриката връща правилния процесор за всеки метод")
    void factoryCreatesProcessors() {
        assertTrue(PaymentProcessorFactory.create(PaymentMethod.CARD) instanceof CardPaymentProcessor);
        assertTrue(PaymentProcessorFactory.create(PaymentMethod.CASH_ON_DELIVERY) instanceof CashOnDeliveryProcessor);
        assertThrows(IllegalArgumentException.class, () -> PaymentProcessorFactory.create(null));
    }

    @Test
    @DisplayName("Валидна карта -> статус PAID и последни 4 цифри")
    void validCard() {
        PaymentResult r = PaymentProcessorFactory.create(PaymentMethod.CARD)
                .process(card("4111 1111 1111 1111", "12/30", "123"));
        assertTrue(r.success());
        assertEquals(PaymentStatus.PAID, r.status());
        assertEquals("1111", r.cardLast4());
        assertNotNull(r.transactionRef());
    }

    @Test
    @DisplayName("Карта, завършваща на 0000, е отказана -> FAILED")
    void declinedCard() {
        PaymentResult r = PaymentProcessorFactory.create(PaymentMethod.CARD)
                .process(card("4111111111110000", "12/30", "123"));
        assertFalse(r.success());
        assertEquals(PaymentStatus.FAILED, r.status());
    }

    @Test
    @DisplayName("Невалидни данни за карта се отхвърлят преди извикване на шлюза")
    void invalidCardData() {
        PaymentProcessor p = PaymentProcessorFactory.create(PaymentMethod.CARD);
        assertFalse(p.process(card("1234", "12/30", "123")).success());
        assertFalse(p.process(card("4111111111111111", "13/30", "123")).success());
        assertFalse(p.process(card("4111111111111111", "12/30", "1")).success());
    }

    @Test
    @DisplayName("Наложен платеж: успех, но плащането остава PENDING")
    void cashOnDelivery() {
        PaymentResult r = PaymentProcessorFactory.create(PaymentMethod.CASH_ON_DELIVERY)
                .process(new PaymentRequest(new BigDecimal("40.00"), "ORD-2", null, null, null));
        assertTrue(r.success());
        assertEquals(PaymentStatus.PENDING, r.status());
        assertEquals("COD-ORD-2", r.transactionRef());
    }

    @Test
    @DisplayName("Adapter превежда кодовете на външния шлюз към нашия интерфейс")
    void adapterTranslatesCodes() {
        PaymentGateway gw = new CardGatewayAdapter(new ExternalCardGateway());
        assertTrue(gw.charge(new CardDetails("4111111111111111", "12/30", "123"), new BigDecimal("10.00")).approved());
        assertFalse(gw.charge(new CardDetails("4111111111110000", "12/30", "123"), new BigDecimal("10.00")).approved());
        assertFalse(gw.charge(new CardDetails("4111111111111111", "12/30", "123"), BigDecimal.ZERO).approved());
    }
}
