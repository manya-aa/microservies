package com.quiz.quizService.Kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class QuizEventProducer {

    private static final Logger log = LoggerFactory.getLogger(QuizEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public QuizEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${app.kafka.topic.quiz-created}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    public void publishQuizCreated(Long quizId, String name) {
        try {
            String payload = objectMapper.writeValueAsString(new QuizCreatedEvent(quizId, name));
            kafkaTemplate.send(topic, String.valueOf(quizId), payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish quiz-created event for quizId={}", quizId, ex);
                        } else {
                            log.info("Published quiz-created event: quizId={}, partition={}, offset={}",
                                    quizId, result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                        }
                    });
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize quiz-created event", ex);
        }
    }
}
