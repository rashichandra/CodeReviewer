package com.codereview.javareview.controller;

import com.codereview.javareview.controller.service.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/review")
public class CodeReviewController {

    @Autowired
    private GeminiService geminiService;

    @PostMapping("")
    public String reviewCode(@RequestBody String code) throws Exception {
        return geminiService.getJavaCodeReviewResult(code);
    }
}
