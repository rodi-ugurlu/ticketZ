package com.rodiugurlu.notificationservice.repository;

import com.rodiugurlu.notificationservice.entity.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotificationRepository extends MongoRepository<Notification,String> {
}
