package com.example.blackjack.web;

import java.math.BigDecimal;
import java.util.List;

import com.example.blackjack.game.Outcome;

/**
 * While the round is in progress only the dealer's first card and its value are included.
 * {@code activeHand} is null once finished; {@code scoreDelta} is the total for the round.
 */
public record GameState(
        List<PlayerHand> hands,
        Integer activeHand,
        boolean canSplit,
        List<String> dealerHand,
        int dealerScore,
        boolean finished,
        BigDecimal scoreDelta,
        BigDecimal balance) {

    /** {@code outcome} and {@code scoreDelta} are null until the round is over. */
    public record PlayerHand(List<String> cards, int score, int bet, Outcome outcome, BigDecimal scoreDelta) {
    }
}
