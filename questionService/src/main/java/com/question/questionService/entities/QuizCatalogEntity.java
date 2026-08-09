package com.question.questionService.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class QuizCatalogEntity {

    @Id
    private Long quizId;

    private String name;

    public QuizCatalogEntity() {}

    public QuizCatalogEntity(Long quizId, String name) {
        this.quizId = quizId;
        this.name = name;
    }

    public Long getQuizId() {
        return quizId;
    }

    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
