package com.example.quizapp.controller;

import com.example.quizapp.model.Score;
import com.example.quizapp.model.Student;
import com.example.quizapp.model.SubmitForm;
import com.example.quizapp.repository.ScoreRepository;
import com.example.quizapp.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class QuizController {

    @Autowired
    private StudentRepository studentRepo;

    @Autowired
    private ScoreRepository scoreRepo;

    // Show login page
    @GetMapping("/")
    public String home() {
        return "login";
    }

    // Validate student ID and start quiz
    @PostMapping("/start")
    public String startQuiz(@RequestParam String studentId, Model model) {
        // প্রথমে শেষ ডিজিট চেক করুন
        if (!studentId.endsWith("9")) {
            model.addAttribute("error", "শুধু যেসব Student ID '9' দিয়ে শেষ হয়, কেবল তারা কুইজে অংশ নিতে পারবে।");
            return "login";
        }

        // তারপর ডাটাবেজে Student খুঁজুন
        Student student = studentRepo.findByStudentId(studentId);
        if (student == null) {
            model.addAttribute("error", "ভুল Student ID, আবার চেষ্টা করুন।");
            return "login";
        }

        // সব ঠিক থাকলে quiz form তৈরি করুন
        SubmitForm form = new SubmitForm();
        form.setStudentId(studentId);
        model.addAttribute("form", form);
        return "quiz";
    }


    // Process quiz submission
    @PostMapping("/submit")
    public String submitQuiz(@ModelAttribute SubmitForm form, Model model) {
        int score = 0;
        if ("কৃষি".equals(form.getQ1())) score++;
        if ("পণ্যের দামের ঊর্ধ্বগতি".equals(form.getQ2())) score++;
        scoreRepo.save(new Score(form.getStudentId(), score));
        model.addAttribute("score", score);
        return "result";
    }
}
