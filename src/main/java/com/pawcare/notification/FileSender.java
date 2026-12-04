package com.pawcare.notification;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** Writes every message as one line at the end of the file notifications.txt (in the folder you start the app from). */
@Component
public class FileSender implements NotificationSender {

    private static final String FILE_NAME = "notifications.txt";

    @Override
    public void send(String recipient, String message) {
        // "true" means: add to the end of the file instead of overwriting it
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            out.println(LocalDateTime.now() + " | to " + recipient + " | " + message);
        } catch (IOException e) {
            // A notification that cannot be written must not stop the booking itself.
            System.out.println("Could not write notification to file: " + e.getMessage());
        }
    }
}
