package com.sx.interviewmemory.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sx.interviewmemory.mapper.CardMapper;
import com.sx.interviewmemory.mapper.UserCardMapper;
import com.sx.interviewmemory.model.Card;
import com.sx.interviewmemory.model.CreateCardRequest;
import com.sx.interviewmemory.model.UserCard;
import com.sx.interviewmemory.service.CardService;
import com.sx.interviewmemory.util.TimeUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CardServiceImpl extends ServiceImpl<CardMapper, Card> implements CardService {
    private static final long DEFAULT_USER_ID = 1L;

    private final UserCardMapper userCardMapper;
    private final Clock clock;

    public CardServiceImpl(UserCardMapper userCardMapper, Clock clock) {
        this.userCardMapper = userCardMapper;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Card create(CreateCardRequest request) {
        validate(request);
        LocalDateTime now = TimeUtil.now(clock);
        Card card = new Card(
                null,
                request.getTitle().trim(),
                request.getQuestion().trim(),
                request.getAnswer().trim(),
                defaultText(request.getTag(), "未分类"),
                defaultText(request.getDifficulty(), "medium"),
                now
        );
        save(card);
        userCardMapper.insert(new UserCard(
                null,
                DEFAULT_USER_ID,
                card.getId(),
                now,
                0,
                new BigDecimal("2.50"),
                0
        ));
        return card;
    }

    @Override
    public List<Card> listNewestFirst() {
        return list(new LambdaQueryWrapper<Card>()
                .orderByDesc(Card::getCreateTime)
                .orderByDesc(Card::getId));
    }

    private void validate(CreateCardRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("卡片内容不能为空");
        }
        requireText(request.getTitle(), "标题不能为空");
        requireText(request.getQuestion(), "问题不能为空");
        requireText(request.getAnswer(), "答案不能为空");
    }

    private void requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    private String defaultText(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
