package com.rodiugurlu.notificationservice.entity;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Builder
@Document(collection = "notifications")
public class Notification {
    @Id
    private String id; // Mongo ID'leri genelde String olur (UUID benzeri)
    private Long userId;
    private String message;
    private String recipientEmail;
    private LocalDateTime sentAt;
}