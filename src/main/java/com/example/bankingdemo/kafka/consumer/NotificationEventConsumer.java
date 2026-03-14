package com.example.bankingdemo.kafka.consumer;

import com.example.bankingdemo.Service.EmailService;
import com.example.bankingdemo.event.TransactionCreatedEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class NotificationEventConsumer {

    @Autowired
    private EmailService emailService;

    @KafkaListener(topics = "transaction-events", groupId = "bank-group")
    public void handleTransactionEvent(TransactionCreatedEvent event) {
        String toEmail = "customer@example.com";
        String subject = "Transaction Notification";
        String text = String.format(
                "A new %s transaction of %s occurred.\n" +
                        "Balance: %s -> %s\n" +
                        "Description: %s",
                event.transactionType(),
                event.amount(),
                event.balanceBefore(),
                event.balanceAfter(),
                event.description()
        );
        emailService.sendSimpleMessage(toEmail, subject, text);
    }
}
