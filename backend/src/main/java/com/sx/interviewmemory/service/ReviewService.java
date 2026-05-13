package com.sx.interviewmemory.service;

import com.sx.interviewmemory.model.ReviewCard;
import com.sx.interviewmemory.model.ReviewResult;
import com.sx.interviewmemory.model.SubmitReviewRequest;

import java.util.List;

public interface ReviewService {
    List<ReviewCard> today();

    ReviewResult submit(SubmitReviewRequest request);
}
