package com.example.demo.model;

import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
public class LogProducer {

    private final JmsTemplate jmsTemplate;

    public LogProducer(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void sendLog(String logMessage) {
        jmsTemplate.convertAndSend("logs-queue", logMessage);
    }

    public void sendTicket(String ticketJson) {
        jmsTemplate.convertAndSend("tickets-queue", ticketJson);
    }
}
