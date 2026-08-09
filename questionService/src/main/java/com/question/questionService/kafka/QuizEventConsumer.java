package com.question.questionService.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.question.questionService.entities.QuizCatalogEntity;
import com.question.questionService.repository.QuizCatalogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class QuizEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(QuizEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final QuizCatalogRepository quizCatalogRepository;

    public QuizEventConsumer(ObjectMapper objectMapper, QuizCatalogRepository quizCatalogRepository) {
        this.objectMapper = objectMapper;
        this.quizCatalogRepository = quizCatalogRepository;
    }

    @KafkaListener(topics = "${app.kafka.topic.quiz-created}", groupId = "question-service")
    public void consumeQuizCreated(String message) {
        try {
            QuizCreatedEvent event = objectMapper.readValue(message, QuizCreatedEvent.class);
            quizCatalogRepository.save(new QuizCatalogEntity(event.quizId(), event.name()));
            log.info("Consumed quiz-created event: quizId={}, name={}", event.quizId(), event.name());
        } catch (Exception ex) {
            log.error("Failed to process quiz-created event: {}", message, ex);
            throw new IllegalStateException("Could not process quiz-created event", ex);
        }
    }
}
