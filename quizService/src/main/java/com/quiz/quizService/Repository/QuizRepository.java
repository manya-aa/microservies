package com.quiz.quizService.Repository;

import com.quiz.quizService.Entity.QuizEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizRepository extends JpaRepository<QuizEntity,Long> {

    QuizEntity findByQuizId(Long id);

}
