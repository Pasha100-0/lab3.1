package billing;

import model.Clouds;
import servise.impl.NotificationServise;
import exception.DuplicateSubscriptionException;
import exception.InvalidEmailException;
import exception.InsufficientFundsException;

import java.util.HashMap;
import java.util.Map;

public class Billing {
    private final NotificationServise notificationServise;
    private final Map<String, Clouds> database = new HashMap<>();
    private final Map<String, Double> balances = new HashMap<>();

    public Billing(NotificationServise notificationServise) {
        this.notificationServise = notificationServise;
    }

    public void registerSubscription(String email, Clouds cloud, double balance)
            throws DuplicateSubscriptionException, InvalidEmailException {

        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new InvalidEmailException("Некорректный формат email при регистрации");
        }

        if (database.containsKey(email)) {
            throw new DuplicateSubscriptionException("Пользователь с таким email уже существует!");
        }

        database.put(email, cloud);
        balances.put(email, balance);
        System.out.println("Пользователь " + email + " успешно зарегистрирован в базе.");
    }

    public boolean processPaymentByEmail(String email) throws InsufficientFundsException {
        if (email == null || !email.contains("@") || !email.contains(".")) {
            System.out.println("Ошибка: некорректный формат email (нужны символы '@' и '.').");
            return false;
        }

        Clouds cloud = database.get(email);
        if (cloud == null) {
            System.out.println("Ошибка: Пользователь с email " + email + " не найден в базе. Оплата отклонена.");
            return false;
        }

        double price = cloud.calculateBillingPrice();
        double balance = balances.get(email);

        if (balance < price) {
            throw new InsufficientFundsException("Недостаточно средств! Баланс: " + balance + ", Требуется: " + price);
        }

        balances.put(email, balance - price);
        String message = "Подписка успешно оплачена. Остаток на балансе: " + (balance - price);
        notificationServise.sendNotification(message, email);
        return true;
    }

    public void registerSubscriptionByPhone(String phone, Clouds cloud, double balance)
            throws DuplicateSubscriptionException, IllegalArgumentException {

        String cleaned = phone.replaceAll("[\\s\\-()]", "");
        if (!(cleaned.startsWith("+7") || cleaned.startsWith("8")) || cleaned.length() < 11) {
            throw new IllegalArgumentException("Некорректный формат телефона (должен начинаться с +7 или 8 и содержать не менее 11 цифр)");
        }

        if (database.containsKey(phone)) {
            throw new DuplicateSubscriptionException("Пользователь с таким телефоном уже существует!");
        }

        database.put(phone, cloud);
        balances.put(phone, balance);
        System.out.println("Телефон " + phone + " успешно зарегистрирован в базе.");
    }

    public boolean processPaymentByPhone(String phone) throws InsufficientFundsException {
        String cleaned = phone.replaceAll("[\\s\\-()]", "");
        if (!(cleaned.startsWith("+7") || cleaned.startsWith("8")) || cleaned.length() < 11) {
            System.out.println("Ошибка: некорректный формат телефона.");
            return false;
        }

        Clouds cloud = database.get(phone);
        if (cloud == null) {
            System.out.println("Ошибка: Пользователь с телефоном " + phone + " не найден в базе. Оплата отклонена.");
            return false;
        }

        double price = cloud.calculateBillingPrice();
        double balance = balances.get(phone);

        if (balance < price) {
            throw new InsufficientFundsException("Недостаточно средств! Баланс: " + balance + ", Требуется: " + price);
        }

        balances.put(phone, balance - price);
        String message = "Подписка успешно оплачена. Остаток на балансе: " + (balance - price);
        notificationServise.sendNotification(message, phone);
        return true;
    }
}