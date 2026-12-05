package com.example.blackjack.game;

import java.util.Arrays;
import java.util.List;

public final class Cards {

    private Cards() {
    }

    public static List<Card> of(Rank... ranks) {
        return Arrays.stream(ranks).map(r -> new Card(r, Suit.SPADES)).toList();
    }

    /** Deal order is player, dealer, player, dealer, then any draws. */
    public static Deck deck(Rank... ranks) {
        return new Deck(of(ranks));
    }
}
