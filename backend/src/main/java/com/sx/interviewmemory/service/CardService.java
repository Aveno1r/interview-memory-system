package com.sx.interviewmemory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sx.interviewmemory.model.Card;
import com.sx.interviewmemory.model.CreateCardRequest;

import java.util.List;

public interface CardService extends IService<Card> {
    Card create(CreateCardRequest request);

    List<Card> listNewestFirst();
}
