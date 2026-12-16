package model;

import exception.InvalidPromoCodeException;
import java.time.LocalDate;

public class PromoCode {
    private final String code;
    private final double discountPercent;
    private final LocalDate expirationDate;

    public PromoCode(String code, double discountPercent, LocalDate expirationDate) {
        if (code == null || code.isBlank() || code.contains(" ")) {
            throw new InvalidPromoCodeException("Некорректный промокод: пустой или содержит пробелы!");
        }
        if (!"student13".equalsIgnoreCase(code)) {
            throw new InvalidPromoCodeException("Неверный промокод");
        }
        if (discountPercent <= 0 || discountPercent > 100) {
            throw new InvalidPromoCodeException("Некорректная скидка: " + discountPercent);
        }
        this.code = code;
        this.discountPercent = discountPercent;
        this.expirationDate = expirationDate;
    }

    public boolean isExpired() {
        return expirationDate != null && expirationDate.isBefore(LocalDate.now());
    }

    public double apply(double price) {
        return price * (1 - discountPercent / 100.0);
    }

    public String getCode() { return code; }
    public double getDiscountPercent() { return discountPercent; }
    public LocalDate getExpirationDate() { return expirationDate; }
}