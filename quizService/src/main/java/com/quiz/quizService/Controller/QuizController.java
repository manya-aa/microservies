package com.quiz.quizService.Controller;
import com.quiz.quizService.Entity.QuizEntity;
import com.quiz.quizService.Service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quiz")
public class QuizController {

    QuizService quizService;

    @Autowired
    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

@GetMapping("/get/{id}")
public QuizEntity getQuiz(@PathVariable Long id) {
        return quizService.getQuiz(id);
}

    @GetMapping("/getAllQuiz")
    public List<QuizEntity> getQuiz() {
        return quizService.getAllQuiz();
    }

@PostMapping("/addQuiz")
public QuizEntity addQuiz(@RequestBody QuizEntity quizEntity) {
       return quizService.addQuiz(quizEntity);
}

}
