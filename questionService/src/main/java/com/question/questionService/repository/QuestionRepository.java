package com.question.questionService.repository;

import com.question.questionService.entities.QuestionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<QuestionEntity,Long> {


    List<QuestionEntity> findAllByQuizId(Long quizId);

}
