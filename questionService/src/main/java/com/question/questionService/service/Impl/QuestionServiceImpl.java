package com.question.questionService.service.Impl;

import com.question.questionService.entities.QuestionEntity;
import com.question.questionService.repository.QuestionRepository;
import com.question.questionService.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuestionServiceImpl implements QuestionService {

QuestionRepository questionRepository;
@Autowired
public QuestionServiceImpl(QuestionRepository questionRepository) {
    this.questionRepository = questionRepository;
}
    @Override
    public QuestionEntity addQues(QuestionEntity questionEntity) {
        return questionRepository.save(questionEntity);
    }

    @Override
    public QuestionEntity findById(Long id) {
       return questionRepository.findById(id)
.orElseThrow(() -> new RuntimeException("Question not found"));    }


    @Override
    public List<QuestionEntity> get(){
       return questionRepository.findAll();
    }

    @Override
    public List<QuestionEntity> findAllByQuizId(Long quizId) {
        return questionRepository.findAllByQuizId(quizId);
    }
}
