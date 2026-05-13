package com.sx.interviewmemory.service;

import com.sx.interviewmemory.mapper.ReviewLogMapper;
import com.sx.interviewmemory.model.Card;
import com.sx.interviewmemory.model.CreateCardRequest;
import com.sx.interviewmemory.model.ReviewCard;
import com.sx.interviewmemory.model.ReviewResult;
import com.sx.interviewmemory.model.SubmitReviewRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ReviewServiceTest {
    @Autowired
    private CardService cardService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ReviewLogMapper reviewLogMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockBean
    private Clock clock;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM review_log");
        jdbcTemplate.execute("DELETE FROM user_card");
        jdbcTemplate.execute("DELETE FROM card");
        Mockito.when(clock.instant()).thenReturn(Instant.parse("2026-05-13T12:00:00Z"));
    }

    @Test
    void todayReturnsCardsDueForReview() {
        Card card = cardService.create(new CreateCardRequest(
                "MySQL 索引",
                "什么是覆盖索引？",
                "查询字段都能从索引中取得，无需回表。",
                "MySQL",
                "medium"
        ));

        List<ReviewCard> today = reviewService.today();

        assertThat(today).hasSize(1);
        assertThat(today.get(0).getCardId()).isEqualTo(card.getId());
        assertThat(today.get(0).getTitle()).isEqualTo("MySQL 索引");
    }

    @Test
    void submitKnownAnswerSchedulesNextReviewByInterval() {
        Card card = cardService.create(new CreateCardRequest(
                "Java volatile",
                "volatile 解决了什么问题？",
                "保证可见性和禁止指令重排。",
                "Java",
                "medium"
        ));

        ReviewResult result = reviewService.submit(new SubmitReviewRequest(card.getId(), true));

        assertThat(result.getReviewCount()).isEqualTo(1);
        assertThat(result.getIntervalDay()).isEqualTo(1);
        assertThat(result.getNextReviewTime().toString()).isEqualTo("2026-05-14T12:00");
        assertThat(reviewService.today()).isEmpty();
        assertThat(reviewLogMapper.selectCount(null)).isEqualTo(1);
    }

    @Test
    void submitUnknownAnswerResetsReviewProgressAndKeepsCardDueTomorrow() {
        Card card = cardService.create(new CreateCardRequest(
                "Redis 缓存穿透",
                "如何处理缓存穿透？",
                "缓存空值或使用布隆过滤器。",
                "Redis",
                "hard"
        ));

        reviewService.submit(new SubmitReviewRequest(card.getId(), true));
        ReviewResult result = reviewService.submit(new SubmitReviewRequest(card.getId(), false));

        assertThat(result.getReviewCount()).isEqualTo(0);
        assertThat(result.getIntervalDay()).isEqualTo(1);
        assertThat(result.getNextReviewTime().toString()).isEqualTo("2026-05-14T12:00");
        assertThat(reviewLogMapper.selectCount(null)).isEqualTo(2);
    }
}
