package com.question.questionService.service;

import com.question.questionService.entities.QuestionEntity;
import org.springframework.stereotype.Service;

import java.util.List;


public interface QuestionService {


    QuestionEntity addQues(QuestionEntity questionEntity);

    QuestionEntity findById(Long id);

    List<QuestionEntity> get();

    List<QuestionEntity> findAllByQuizId(Long quizId);

}


