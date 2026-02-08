package com.example.imageapp.controller;

import com.example.imageapp.service.NotificationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/subscribe")
    public String subscribe(@RequestParam String email) {

        notificationService.subscribeEmail(email);
        return "Subscription request sent. Please confirm via email.";
    }
    @PostMapping("/unsubscribe")
    public String unsubscribe(@RequestParam String email) {

        notificationService.unsubscribeEmail(email);
        return "Unsubscribed successfully (if subscription existed).";
    }
}