package com.sx.interviewmemory.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResult {
    private Long cardId;
    private LocalDateTime nextReviewTime;
    private Integer intervalDay;
    private Integer reviewCount;
}
