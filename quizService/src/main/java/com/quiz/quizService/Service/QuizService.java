package com.quiz.quizService.Service;

import com.quiz.quizService.Entity.QuizEntity;

import java.util.List;

public interface QuizService {
    public QuizEntity getQuiz(Long id);

    public QuizEntity addQuiz(QuizEntity quiz);

    public List<QuizEntity> getAllQuiz();

}


