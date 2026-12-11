package com.fashionshop.designpatterns;

import static org.junit.jupiter.api.Assertions.*;

import com.fashionshop.designpatterns.decorator.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PriceDecoratorTest {

    private static BigDecimal bd(String v) { return new BigDecimal(v); }

    @Test
    @DisplayName("Под 100 лв. се добавя такса за доставка 5.99")
    void shippingAdded() {
        PriceComponent p = new ShippingFeeDecorator(new BasePrice(bd("80.00"), "Артикули"));
        assertEquals(bd("85.99"), p.price());
    }

    @Test
    @DisplayName("От 100 лв. нагоре доставката е безплатна")
    void freeShipping() {
        PriceComponent p = new ShippingFeeDecorator(new BasePrice(bd("100.00"), "Артикули"));
        assertEquals(bd("100.00"), p.price());
        assertTrue(p.description().contains("безплатна доставка"));
    }

    @Test
    @DisplayName("Декораторите се комбинират: доставка + подаръчна опаковка")
    void stackedDecorators() {
        PriceComponent p = new GiftWrapDecorator(new ShippingFeeDecorator(new BasePrice(bd("50.00"), "Артикули")));
        assertEquals(bd("58.99"), p.price());
        assertTrue(p.description().contains("подаръчна опаковка"));
    }

    @Test
    @DisplayName("Основната цена се закръглява до 2 знака")
    void baseRounded() {
        assertEquals(bd("10.13"), new BasePrice(bd("10.125"), "x").price());
    }
}
