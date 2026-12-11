package com.fashionshop.designpatterns;

import static org.junit.jupiter.api.Assertions.*;

import com.fashionshop.designpatterns.strategy.*;
import com.fashionshop.model.DiscountType;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DiscountStrategyTest {

    private static BigDecimal bd(String v) { return new BigDecimal(v); }

    @Test
    @DisplayName("Процентна отстъпка: 10% от 150.00 = 15.00")
    void percentage() {
        assertEquals(bd("15.00"), new PercentageDiscountStrategy(bd("10")).calculate(bd("150.00")));
    }

    @Test
    @DisplayName("Процентна отстъпка закръглява до 2 знака")
    void percentageRounding() {
        assertEquals(bd("3.33"), new PercentageDiscountStrategy(bd("10")).calculate(bd("33.33")));
    }

    @Test
    @DisplayName("Фиксирана отстъпка: 20 лв. от 150 лв.")
    void fixed() {
        assertEquals(bd("20.00"), new FixedAmountDiscountStrategy(bd("20")).calculate(bd("150.00")));
    }

    @Test
    @DisplayName("Фиксираната отстъпка не надвишава стойността на поръчката")
    void fixedCapped() {
        assertEquals(bd("12.50"), new FixedAmountDiscountStrategy(bd("20")).calculate(bd("12.50")));
    }

    @Test
    @DisplayName("Прагова отстъпка: не се прилага под минималната стойност")
    void thresholdBelow() {
        assertEquals(0, BigDecimal.ZERO.compareTo(
                new ThresholdDiscountStrategy(bd("200"), bd("15")).calculate(bd("199.99"))));
    }

    @Test
    @DisplayName("Прагова отстъпка: прилага се при достигане на прага")
    void thresholdReached() {
        assertEquals(bd("30.00"), new ThresholdDiscountStrategy(bd("200"), bd("15")).calculate(bd("200.00")));
    }

    @Test
    @DisplayName("Невалидни параметри предизвикват изключение")
    void invalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new PercentageDiscountStrategy(bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new PercentageDiscountStrategy(bd("101")));
        assertThrows(IllegalArgumentException.class, () -> new FixedAmountDiscountStrategy(bd("-5")));
        assertThrows(IllegalArgumentException.class, () -> new ThresholdDiscountStrategy(bd("0"), bd("10")));
    }

    @Test
    @DisplayName("Фабриката избира правилната стратегия според типа")
    void factorySelectsStrategy() {
        assertTrue(DiscountStrategyFactory.create(DiscountType.PERCENT, bd("10"), null) instanceof PercentageDiscountStrategy);
        assertTrue(DiscountStrategyFactory.create(DiscountType.FIXED, bd("20"), null) instanceof FixedAmountDiscountStrategy);
        assertTrue(DiscountStrategyFactory.create(DiscountType.THRESHOLD, bd("15"), bd("200")) instanceof ThresholdDiscountStrategy);
    }
}
