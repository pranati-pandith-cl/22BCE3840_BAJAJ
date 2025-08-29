package com.bajajfinserv.webhook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class WebhookAppApplication {
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(WebhookAppApplication.class, args);

        WebhookService webhookService = context.getBean(WebhookService.class);
        webhookService.executeWorkflow();
    }
}
