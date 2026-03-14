package com.example.bankingdemo.kafka.producer;

import com.example.bankingdemo.event.TransactionCreatedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class BankingEventProducer {

    private static final Logger log = LoggerFactory.getLogger(BankingEventProducer.class);

    @Value("${spring.kafka.producer.transaction-topic:transaction-events}")
    private String transactionTopic;

    @Value("${app.kafka.enabled:false}")
    private boolean kafkaEnabled;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public BankingEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendTransactionEvent(TransactionCreatedEvent event) {
        if (!kafkaEnabled) {
            log.debug("Kafka disabled (app.kafka.enabled=false); skipping transaction event publish");
            return;
        }
        kafkaTemplate.send(transactionTopic, "card-" + event.cardId(), event);
    }
}
