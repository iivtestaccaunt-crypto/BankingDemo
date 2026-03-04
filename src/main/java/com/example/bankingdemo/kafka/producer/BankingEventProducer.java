package com.example.bankingdemo.kafka.producer;

import com.example.bankingdemo.event.TransactionCreatedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class BankingEventProducer {

    @Value("${spring.kafka.producer.transaction-topic:transaction-events}")
    private String transactionTopic;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public BankingEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendTransactionEvent(TransactionCreatedEvent event) {
        kafkaTemplate.send(transactionTopic, "card-" + event.cardId(), event);
    }
}
