package com.sx.interviewmemory.controller;

import com.sx.interviewmemory.model.Card;
import com.sx.interviewmemory.model.CreateCardRequest;
import com.sx.interviewmemory.service.CardService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping({"/api/card", "/card"})
public class CardController {
    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping("/create")
    public Card create(@RequestBody CreateCardRequest request) {
        return cardService.create(request);
    }

    @GetMapping("/list")
    public List<Card> list() {
        return cardService.listNewestFirst();
    }
}
