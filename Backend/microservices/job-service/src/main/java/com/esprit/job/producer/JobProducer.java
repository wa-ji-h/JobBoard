
package com.esprit.job.producer;

import com.esprit.job.JobEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class JobProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public JobProducer(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper) {

        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void envoyerNotification(String message) {
        rabbitTemplate.convertAndSend("jobQueue", message);

        System.out.println(
                "Notification envoyée à RabbitMQ : " + message
        );
    }

    public void sendMessage(JobEntity savedJob) {

        try {
            // Convertir le Job en JSON
            String message = objectMapper.writeValueAsString(
                    savedJob.toDto()
            );

            // Envoyer le message à RabbitMQ
            envoyerNotification(message);

        } catch (JsonProcessingException e) {
            throw new RuntimeException(
                    "Erreur lors de la conversion du Job en JSON", e
            );
        }
    }
}
