package com.example.blackjack.web;

import java.math.BigDecimal;
import java.util.List;

import com.example.blackjack.game.Outcome;

/** While the hand is in progress only the dealer's first card and its value are included. */
public record GameState(
        List<String> playerHand,
        int playerScore,
        List<String> dealerHand,
        int dealerScore,
        boolean finished,
        Outcome outcome,
        int bet,
        BigDecimal scoreDelta,
        BigDecimal balance) {
}
