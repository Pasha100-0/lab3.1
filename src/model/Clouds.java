package model;

import exception.InvalidSubscriptionException;
import exception.PromoCodeExpiredException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


public abstract class Clouds {
    private final String name;
    private final double basePrice;
    private final int type;
    private final int frequency;

    private final List<Option> appliedOptions = new ArrayList<>();

    private final List<PromoCode> appliedPromos = new ArrayList<>();

    private static final Pattern EMPTY_PATTERN = Pattern.compile("^\\s*$");

    public Clouds(String name, double basePrice, int type, int frequency) {
        if (name == null || EMPTY_PATTERN.matcher(name).matches()) {
            throw new InvalidSubscriptionException("Имя подписки не может быть пустым!");
        }
        if (basePrice <= 0) {
            throw new InvalidSubscriptionException(
                    "Базовая стоимость подписки должна быть больше нуля! Передано: " + basePrice);
        }
        if (frequency <= 0) {
            throw new InvalidSubscriptionException("Частота должна быть больше нуля!");
        }
        this.name = name;
        this.basePrice = basePrice;
        this.type = type;
        this.frequency = frequency;
    }

    public Clouds(String name, double basePrice, int type) {
        this(name, basePrice, type, 1);
    }

    public static int getCoeff(int type) {
        return switch (type) {
            case 100 -> 1;
            case 512 -> 2;
            case 2048 -> 4;
            default -> 1;
        };
    }

    public void addOption(Option option) {
        if (option == null) {
            throw new IllegalArgumentException("Нельзя добавить пустую опцию (null)!");
        }
        this.appliedOptions.add(option);
    }

    public void addPromo(PromoCode promo) throws PromoCodeExpiredException {
        if (promo == null) {
            throw new IllegalArgumentException("Промокод не может быть null!");
        }
        if (promo.isExpired()) {
            throw new PromoCodeExpiredException("Промокод " + promo.getCode() + " истёк!");
        }
        this.appliedPromos.add(promo);
    }

    protected double optionsCost() {
        double sum = 0;
        for (Option option : appliedOptions) {
            sum += option.getPrice();
        }
        return sum;
    }

    public double calculateBillingPrice() {
        double price = calculatePrice();
        for (PromoCode promo : appliedPromos) {
            price = promo.apply(price);
        }
        return price;
    }

    public abstract double calculatePrice();

    public String getName() { return name; }
    public double getBasePrice() { return basePrice; }
    public int getType() { return type; }
    public int getFrequency() { return frequency; }
}