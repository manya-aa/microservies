package com.quiz.quizService.Service.Impl;

import com.quiz.quizService.Entity.QuestionEntity;
import com.quiz.quizService.Entity.QuizEntity;
import com.quiz.quizService.Repository.QuizRepository;
import com.quiz.quizService.Service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizServiceImpl implements QuizService {

    QuizRepository quizRepository;
QuestionClient questionClient;
    @Autowired
    public QuizServiceImpl(QuizRepository quizRepository,  QuestionClient questionClient)  {
        this.quizRepository = quizRepository;
        this.questionClient = questionClient;
    }

    @Override
    public QuizEntity getQuiz(Long id) {
        QuizEntity quiz = quizRepository.findById(id).orElseThrow(() -> new RuntimeException("Quiz not found"));
        quiz.setQuestions(questionClient.findByQuizId(quiz.getQuizId()));
        return quiz;
    }

    @Override
    public QuizEntity addQuiz(QuizEntity quiz) {
        return quizRepository.save(quiz);
    }

    @Override
    public List<QuizEntity> getAllQuiz() {
        return quizRepository.findAll();
    }

}
