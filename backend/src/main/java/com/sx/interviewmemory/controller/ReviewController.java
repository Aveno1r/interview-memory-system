package com.sx.interviewmemory.controller;

import com.sx.interviewmemory.model.ReviewCard;
import com.sx.interviewmemory.model.ReviewResult;
import com.sx.interviewmemory.model.SubmitReviewRequest;
import com.sx.interviewmemory.service.ReviewService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping({"/api/review", "/review"})
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/today")
    public List<ReviewCard> today() {
        return reviewService.today();
    }

    @PostMapping("/submit")
    public ReviewResult submit(@RequestBody SubmitReviewRequest request) {
        return reviewService.submit(request);
    }
}
