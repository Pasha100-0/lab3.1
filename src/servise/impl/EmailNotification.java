package servise.impl;

import servise.impl.NotificationServise;

public class EmailNotification implements NotificationServise {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.printf("[EMAIL] На адрес <%s> отправлено письмо: %s%n", recipient, message);
    }
}