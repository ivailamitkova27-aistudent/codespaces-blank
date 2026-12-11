package com.fashionshop.service;

import com.fashionshop.designpatterns.strategy.DiscountStrategy;
import com.fashionshop.designpatterns.strategy.DiscountStrategyFactory;
import com.fashionshop.dto.DiscountForm;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.Discount;
import com.fashionshop.repository.DiscountRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Управление на промо кодове и изчисляване на отстъпка чрез шаблона Strategy. */
@Service
@Transactional
public class DiscountService {

    /** Резултат от прилагане на код: самата отстъпка и изчислената сума. */
    public record Applied(Discount discount, BigDecimal amount, String description) {}

    private final DiscountRepository discounts;

    public DiscountService(DiscountRepository discounts) { this.discounts = discounts; }

    @Transactional(readOnly = true)
    public List<Discount> all() { return discounts.findAll(); }

    /** Прилага промо код върху междинна сума. Празен код -> без отстъпка (null). */
    @Transactional(readOnly = true)
    public Applied apply(String code, BigDecimal subtotal) {
        if (code == null || code.isBlank()) return null;
        Discount d = discounts.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BusinessException("Невалиден промо код."));
        if (!d.isUsableToday()) throw new BusinessException("Промо кодът е неактивен или с изтекъл срок.");

        DiscountStrategy strategy = DiscountStrategyFactory.create(d.getType(), d.getDiscountValue(), d.getMinOrderAmount());
        BigDecimal amount = strategy.calculate(subtotal);
        if (amount.signum() == 0) {
            throw new BusinessException("Кодът не може да се приложи към тази поръчка (" + strategy.describe() + ").");
        }
        return new Applied(d, amount, strategy.describe());
    }

    public Discount create(DiscountForm f) {
        if (discounts.existsByCodeIgnoreCase(f.getCode().trim())) {
            throw new BusinessException("Вече съществува отстъпка с този код.");
        }
        Discount d = new Discount(f.getCode().trim().toUpperCase(), f.getDescription(), f.getType(),
                f.getDiscountValue(), f.getMinOrderAmount() == null ? BigDecimal.ZERO : f.getMinOrderAmount());
        // Валидира параметрите чрез създаване на стратегията (хвърля изключение при невалидни данни)
        try {
            DiscountStrategyFactory.create(d.getType(), d.getDiscountValue(), d.getMinOrderAmount());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage());
        }
        return discounts.save(d);
    }

    public void toggle(Long id) {
        Discount d = discounts.findById(id).orElseThrow(() -> new BusinessException("Отстъпката не е намерена."));
        d.setActive(!d.isActive());
    }
}
