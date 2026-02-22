package com.quiz.quizService.Service.Impl;

import com.quiz.quizService.Entity.QuestionEntity;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

//@FeignClient(url="http://localhost:8082/ques", value="Question-Client")
@FeignClient(name="questionService")
public interface QuestionClient {

@GetMapping("/ques/get/{quiz_id}")
List<QuestionEntity> findByQuizId(@PathVariable Long quiz_id);

}
