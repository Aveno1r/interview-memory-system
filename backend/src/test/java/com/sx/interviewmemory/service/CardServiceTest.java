package com.sx.interviewmemory.service;

import com.sx.interviewmemory.model.Card;
import com.sx.interviewmemory.model.CreateCardRequest;
import com.sx.interviewmemory.model.UserCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CardServiceTest {
    @Autowired
    private CardService cardService;

    @Autowired
    private UserCardServiceProbe userCardServiceProbe;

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
    void createCardStoresCardAndInitialReviewState() {
        Card first = cardService.create(new CreateCardRequest(
                "Redis 持久化",
                "Redis RDB 和 AOF 有什么区别？",
                "RDB 是快照，AOF 是追加日志。",
                "Redis",
                "medium"
        ));
        Card second = cardService.create(new CreateCardRequest(
                "Java 线程池",
                "线程池的核心参数有哪些？",
                "corePoolSize、maximumPoolSize、keepAliveTime、queue、threadFactory、handler。",
                "Java",
                "hard"
        ));

        List<Card> cards = cardService.listNewestFirst();
        List<UserCard> states = userCardServiceProbe.listStates();

        assertThat(cards).extracting(Card::getId).containsExactly(second.getId(), first.getId());
        assertThat(cards.get(0).getTag()).isEqualTo("Java");
        assertThat(states).extracting(UserCard::getCardId).containsExactlyInAnyOrder(first.getId(), second.getId());
    }
}
