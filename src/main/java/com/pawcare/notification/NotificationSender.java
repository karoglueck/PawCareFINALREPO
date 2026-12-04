package com.pawcare.notification;

/**
 * Something that can deliver a message to a person (reminders, booking confirmations).
 * ConsoleSender and FileSender implement it in two different ways.
 */
public interface NotificationSender {

    void send(String recipient, String message);
}
