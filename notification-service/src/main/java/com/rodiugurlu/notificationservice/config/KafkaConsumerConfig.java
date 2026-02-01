package com.rodiugurlu.notificationservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// ... (Diğer servislerdeki config'in aynısı, sadece Bean oluştur yeter)

@Configuration
public class KafkaConsumerConfig {
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
    // ConsumerFactory vb. default ayarlarda StringDeserializer yapsan yeter
    // veya application.yml hallediyor zaten.
}