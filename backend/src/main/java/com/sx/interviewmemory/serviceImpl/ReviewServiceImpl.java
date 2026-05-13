package com.sx.interviewmemory.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sx.interviewmemory.exception.BusinessException;
import com.sx.interviewmemory.mapper.CardMapper;
import com.sx.interviewmemory.mapper.ReviewLogMapper;
import com.sx.interviewmemory.mapper.UserCardMapper;
import com.sx.interviewmemory.model.Card;
import com.sx.interviewmemory.model.ReviewCard;
import com.sx.interviewmemory.model.ReviewLog;
import com.sx.interviewmemory.model.ReviewResult;
import com.sx.interviewmemory.model.SubmitReviewRequest;
import com.sx.interviewmemory.model.UserCard;
import com.sx.interviewmemory.service.ReviewService;
import com.sx.interviewmemory.util.ReviewScheduleUtil;
import com.sx.interviewmemory.util.TimeUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {
    private static final long DEFAULT_USER_ID = 1L;

    private final CardMapper cardMapper;
    private final UserCardMapper userCardMapper;
    private final ReviewLogMapper reviewLogMapper;
    private final Clock clock;

    public ReviewServiceImpl(CardMapper cardMapper, UserCardMapper userCardMapper, ReviewLogMapper reviewLogMapper, Clock clock) {
        this.cardMapper = cardMapper;
        this.userCardMapper = userCardMapper;
        this.reviewLogMapper = reviewLogMapper;
        this.clock = clock;
    }

    @Override
    public List<ReviewCard> today() {
        LocalDateTime now = TimeUtil.now(clock);
        List<UserCard> dueStates = userCardMapper.selectList(new LambdaQueryWrapper<UserCard>()
                .le(UserCard::getNextReviewTime, now)
                .orderByAsc(UserCard::getNextReviewTime));

        List<ReviewCard> result = new ArrayList<ReviewCard>();
        for (UserCard state : dueStates) {
            Card card = cardMapper.selectById(state.getCardId());
            if (card == null) {
                continue;
            }
            result.add(new ReviewCard(
                    card.getId(),
                    card.getTitle(),
                    card.getQuestion(),
                    card.getAnswer(),
                    card.getTag(),
                    card.getDifficulty(),
                    state.getReviewCount()
            ));
        }
        return result;
    }

    @Override
    @Transactional
    public ReviewResult submit(SubmitReviewRequest request) {
        if (request == null || request.getCardId() == null) {
            throw new IllegalArgumentException("cardId 不能为空");
        }
        boolean known = Boolean.TRUE.equals(request.getKnown());
        Card card = cardMapper.selectById(request.getCardId());
        if (card == null) {
            throw new BusinessException("卡片不存在");
        }
        UserCard current = userCardMapper.selectOne(new LambdaQueryWrapper<UserCard>()
                .eq(UserCard::getCardId, request.getCardId())
                .last("limit 1"));
        if (current == null) {
            throw new BusinessException("复习状态不存在");
        }

        LocalDateTime now = TimeUtil.now(clock);
        int reviewCount = known ? current.getReviewCount() + 1 : 0;
        int intervalDay = known ? ReviewScheduleUtil.intervalFor(reviewCount) : 1;
        current.setReviewCount(reviewCount);
        current.setIntervalDay(intervalDay);
        current.setNextReviewTime(now.plusDays(intervalDay));

        reviewLogMapper.insert(new ReviewLog(null, DEFAULT_USER_ID, request.getCardId(), known ? 1 : 0, now));
        userCardMapper.updateById(current);
        return new ReviewResult(current.getCardId(), current.getNextReviewTime(), current.getIntervalDay(), current.getReviewCount());
    }
}
