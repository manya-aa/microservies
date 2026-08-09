package com.quiz.quizService.Kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic quizCreatedTopic(@Value("${app.kafka.topic.quiz-created}") String topicName) {
        return new NewTopic(topicName, 3, (short) 1);
    }
}
