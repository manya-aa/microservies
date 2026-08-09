package com.question.questionService.kafka;

public record QuizCreatedEvent(Long quizId, String name) {}
