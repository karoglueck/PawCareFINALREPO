package com.pawcare.service;

import com.pawcare.notification.NotificationSender;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Sends a message through every NotificationSender the application has (ConsoleSender and
 * FileSender). Spring finds all classes that implement the interface and gives them to us as a list.
 */
@Service
public class NotificationService {

    private final List<NotificationSender> senders;

    public NotificationService(List<NotificationSender> senders) {
        this.senders = senders;
    }

    public void notify(String recipient, String message) {
        for (NotificationSender sender : senders) {
            sender.send(recipient, message); // each sender does it in its own way (polymorphism)
        }
    }
}
