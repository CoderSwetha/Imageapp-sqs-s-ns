package com.example.imageapp.controller;

import com.example.imageapp.service.NotificationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/images")
public class ImageUploadController {

    private final NotificationService notificationService;

    public ImageUploadController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/upload")
    public String uploadImage(@RequestParam String name,
                              @RequestParam String type,
                              @RequestParam long size) {

        notificationService.sendImageUploadEvent(name, type, size);
        return "Image uploaded and event sent to SQS";
    }
}