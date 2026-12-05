package com.example.blackjack.game;

import java.util.ArrayList;
import java.util.List;

public class Hand {

    private final List<Card> cards = new ArrayList<>();

    public void add(Card card) {
        cards.add(card);
    }

    public List<Card> cards() {
        return List.copyOf(cards);
    }

    /** Best total: one Ace counts as 11 if that does not bust the hand. */
    public int score() {
        return isSoft() ? hardScore() + 10 : hardScore();
    }

    public boolean isSoft() {
        return cards.stream().anyMatch(c -> c.rank() == Rank.ACE) && hardScore() <= 11;
    }

    public boolean isBust() {
        return score() > 21;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && score() == 21;
    }

    private int hardScore() {
        return cards.stream().mapToInt(c -> c.rank().value()).sum();
    }
}
