package com.sx.interviewmemory.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCardRequest {
    private String title;
    private String question;
    private String answer;
    private String tag;
    private String difficulty;
}
