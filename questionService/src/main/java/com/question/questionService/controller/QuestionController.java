package com.question.questionService.controller;

import com.question.questionService.entities.QuestionEntity;
import com.question.questionService.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ques")
public class QuestionController {

    QuestionService questionService;
@Autowired
    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/addQues")
    public QuestionEntity addQues(@RequestBody QuestionEntity questionEntity) {
        return questionService.addQues(questionEntity);
    }

    @GetMapping("/get/{id}")
    public QuestionEntity findById(@PathVariable Long id) {
        return questionService.findById(id);
    }
    @GetMapping("/getQues")
    public List<QuestionEntity> getAll(){
        return questionService.get();
        }
    @GetMapping("/get/{quiz_id}")
    public List<QuestionEntity> findByQuizId(@PathVariable Long quiz_id) {
        return questionService.findAllByQuizId(quiz_id);
    }

}
