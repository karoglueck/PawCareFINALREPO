package com.pawcare.notification;

import org.springframework.stereotype.Component;

/** Prints the message in the terminal where the application runs. */
@Component
public class ConsoleSender implements NotificationSender {

    @Override
    public void send(String recipient, String message) {
        System.out.println("[PawCare notification] To " + recipient + ": " + message);
    }
}
