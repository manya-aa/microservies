package com.question.questionService.repository;

import com.question.questionService.entities.QuizCatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizCatalogRepository extends JpaRepository<QuizCatalogEntity, Long> {
}
