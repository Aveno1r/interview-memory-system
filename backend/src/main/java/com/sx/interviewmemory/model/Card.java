package com.sx.interviewmemory.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("card")
public class Card {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String question;
    private String answer;
    private String tag;
    private String difficulty;
    private LocalDateTime createTime;
}
