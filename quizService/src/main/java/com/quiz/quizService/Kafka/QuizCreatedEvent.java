package com.quiz.quizService.Kafka;

public record QuizCreatedEvent(Long quizId, String name) {}
