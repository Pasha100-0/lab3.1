import billing.Billing;
import exception.*;
import model.*;
import servise.impl.NotificationServise;
import servise.impl.EmailNotification;
import servise.impl.SmsNotification;
import servise.impl.ContactPr;

import java.time.LocalDate;
import java.util.Scanner;

public class Servise {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Billing emailBilling = new Billing(new EmailNotification());
        Billing smsBilling = new Billing(new SmsNotification());

        System.out.println("=== СИСТЕМА CLOUDS ===");


        System.out.println("\n--- Процесс 1: Регистрация по Email ---");
        System.out.print("Введите Email: ");
        String email = sc.nextLine();
        try {
            ContactPr.validateEmail(email);
            System.out.println("Email корректен.");
        } catch (InvalidEmailException e) {
            System.err.println(e.getMessage());
            System.out.println("Программа завершает работу из-за плохого email.");
            return;
        }

        System.out.print("Введите базовую стоимость подписки: ");
        double price = Double.parseDouble(sc.nextLine());

        System.out.print("Введите объем хранилища (100 / 512 / 2048): ");
        int gb = Integer.parseInt(sc.nextLine());

        System.out.print("Введите частоту: ");
        int freq = Integer.parseInt(sc.nextLine());

        UserClouds userCloud = null;
        try {
            userCloud = new UserClouds("Пользователь", price, gb, freq);
            System.out.println("Подписка создана.");
        } catch (InvalidSubscriptionException e) {
            System.err.println(e.getMessage());
            return;
        }

        System.out.print("Введите промокод: ");
        String promoCode = sc.nextLine();
        try {
            PromoCode promo = new PromoCode(promoCode, 50, LocalDate.now().plusDays(10));
            userCloud.addPromo(promo);
            System.out.println("Промокод успешно применен.");
        } catch (InvalidPromoCodeException | PromoCodeExpiredException e) {
            System.err.println(e.getMessage());
        }
        System.out.print("\n");
        System.out.print("Введите баланс для оплаты: ");
        double balance = Double.parseDouble(sc.nextLine());
        try {
            emailBilling.registerSubscription(email, userCloud, balance);
        } catch (DuplicateSubscriptionException | InvalidEmailException e) {
            System.err.println(e.getMessage());
        }

        String payEmail = email;

        try {
            boolean isSuccess = emailBilling.processPaymentByEmail(payEmail);
            if (isSuccess) {
                System.out.println("Оплата по Email прошла успешно!");
            }
        } catch (InsufficientFundsException e) {
            System.err.println("ОШИБКА: " + e.getMessage());
            System.out.println("Оплата не проведена.");
        }


        System.out.println("\nРегистрация по Телефону");
        System.out.print("Введите номер телефона");
        String phone = sc.nextLine();
        try {
            ContactPr.validatePhone(phone);
            System.out.println("Телефон корректен.");
        } catch (InvalidEmailException e) {
            System.err.println(e.getMessage());
            System.out.println("Программа завершает работу из-за плохого email.");
            return;
        }
        System.out.print("Введите базовую стоимость подписки: ");
        double phonePrice = Double.parseDouble(sc.nextLine());

        // ДОБАВЛЯЕМ ВВОД ОБЪЕМА И ЧАСТОТЫ ДЛЯ ТЕЛЕФОНА
        System.out.print("Введите объем хранилища (100 / 512 / 2048): ");
        int phoneGb = Integer.parseInt(sc.nextLine());

        System.out.print("Введите частоту (frequency): ");
        int phoneFreq = Integer.parseInt(sc.nextLine());

        UserClouds phoneCloud = null;
        try {
            phoneCloud = new UserClouds("Пользователь по SMS", phonePrice, phoneGb, phoneFreq);
            System.out.println("Подписка создана.");
        } catch (InvalidSubscriptionException e) {
            System.err.println(e.getMessage());
            return;
        }

        System.out.print("Введите промокод: ");
        String phonePromoCode = sc.nextLine();
        try {
            PromoCode promo = new PromoCode(phonePromoCode, 50, LocalDate.now().plusDays(10));
            phoneCloud.addPromo(promo);
            System.out.println("Промокод успешно применен.");
        } catch (InvalidPromoCodeException | PromoCodeExpiredException e) {
            System.err.println(e.getMessage());
        }

        System.out.print("Введите баланс для оплаты: ");
        double phoneBalance = Double.parseDouble(sc.nextLine());
        try {
            smsBilling.registerSubscriptionByPhone(phone, phoneCloud, phoneBalance);
        } catch (DuplicateSubscriptionException | IllegalArgumentException e) {
            System.err.println("ошибка регистрации: " + e.getMessage());
        }

        String payPhone = sc.nextLine();
        if (payPhone.isEmpty()) payPhone = phone;

        try {
            boolean isSuccess = smsBilling.processPaymentByPhone(payPhone);
            if (isSuccess) {
                System.out.println("Оплата по Телефону прошла успешно!");
            }
        } catch (InsufficientFundsException e) {
            System.err.println("ОШИБКА: " + e.getMessage());
            System.out.println("Оплата не проведена.");
        }

        System.out.println("\nПрограмма закончена");
        sc.close();
    }
}