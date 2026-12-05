package com.example.blackjack.history;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.blackjack.game.Outcome;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

/** Runs against the local PostgreSQL database; the test transaction is rolled back. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class GameRecordRepositoryTests {

    @Autowired
    GameRecordRepository records;

    @Test
    void returnsTheNewestRecordFirst() {
        records.save(record("10.00"));
        GameRecord newest = records.save(record("20.00"));

        assertThat(records.findTopByOrderByIdDesc()).contains(newest);
        assertThat(records.findAllByOrderByIdDesc()).first().isEqualTo(newest);
    }

    private static GameRecord record(String balance) {
        return new GameRecord("10S,9S", "10H,7H", Outcome.WIN, 10, BigDecimal.TEN,
                new BigDecimal(balance), Instant.now());
    }
}
