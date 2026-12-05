package com.example.blackjack.history;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.blackjack.game.Outcome;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "game_record")
public class GameRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Comma-separated card codes, e.g. "AS,10H". */
    @Column(nullable = false)
    private String playerHand;

    @Column(nullable = false)
    private String dealerHand;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Outcome outcome;

    @Column(nullable = false)
    private int bet;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal scoreDelta;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal runningBalance;

    @Column(nullable = false)
    private Instant playedAt;

    protected GameRecord() {
    }

    public GameRecord(String playerHand, String dealerHand, Outcome outcome, int bet,
            BigDecimal scoreDelta, BigDecimal runningBalance, Instant playedAt) {
        this.playerHand = playerHand;
        this.dealerHand = dealerHand;
        this.outcome = outcome;
        this.bet = bet;
        this.scoreDelta = scoreDelta;
        this.runningBalance = runningBalance;
        this.playedAt = playedAt;
    }

    public Long getId() { return id; }
    public String getPlayerHand() { return playerHand; }
    public String getDealerHand() { return dealerHand; }
    public Outcome getOutcome() { return outcome; }
    public int getBet() { return bet; }
    public BigDecimal getScoreDelta() { return scoreDelta; }
    public BigDecimal getRunningBalance() { return runningBalance; }
    public Instant getPlayedAt() { return playedAt; }
}
