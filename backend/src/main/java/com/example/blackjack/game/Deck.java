package com.example.blackjack.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.random.RandomGenerator;

public class Deck {

    private final Deque<Card> cards;

    /** Cards are drawn in the order given. */
    public Deck(List<Card> ordered) {
        this.cards = new ArrayDeque<>(ordered);
    }

    public static Deck shuffled(RandomGenerator random) {
        List<Card> all = new ArrayList<>(52);
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                all.add(new Card(rank, suit));
            }
        }
        // Fisher-Yates
        for (int i = all.size() - 1; i > 0; i--) {
            Collections.swap(all, i, random.nextInt(i + 1));
        }
        return new Deck(all);
    }

    public Card draw() {
        return cards.pop();
    }

    public int size() {
        return cards.size();
    }
}
