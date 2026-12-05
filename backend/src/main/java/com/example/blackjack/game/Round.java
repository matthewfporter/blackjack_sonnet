package com.example.blackjack.game;

import java.util.ArrayList;
import java.util.List;

/** One round of Blackjack, from the deal to its outcomes. A split gives the player two hands. */
public class Round {

    private final Deck deck;
    private final List<Hand> hands = new ArrayList<>();
    private final Hand dealer = new Hand();
    private List<Outcome> outcomes;
    private int active;

    public Round(Deck deck) {
        this.deck = deck;
        Hand player = new Hand();
        hands.add(player);
        player.add(deck.draw());
        dealer.add(deck.draw());
        player.add(deck.draw());
        dealer.add(deck.draw());
        // A natural on either side ends the round at once.
        if (player.isBlackjack() || dealer.isBlackjack()) {
            finish();
        }
    }

    /** Only the first two cards, of equal value, can be split, and only once. */
    public boolean canSplit() {
        if (isOver() || hands.size() != 1) {
            return false;
        }
        List<Card> cards = hands.getFirst().cards();
        return cards.size() == 2 && cards.get(0).rank().value() == cards.get(1).rank().value();
    }

    public void split() {
        requireInProgress();
        if (!canSplit()) {
            throw new IllegalStateException("This hand cannot be split");
        }
        List<Card> pair = hands.removeFirst().cards();
        for (Card card : pair) {
            Hand hand = new Hand();
            hand.add(card);
            hand.add(deck.draw());
            hands.add(hand);
        }
        // Split Aces get one card each and stand.
        if (pair.getFirst().rank() == Rank.ACE) {
            active = hands.size();
            finish();
        } else if (activeHand().score() == 21) {
            advance();
        }
    }

    public void hit() {
        requireInProgress();
        activeHand().add(deck.draw());
        if (activeHand().score() >= 21) {
            advance();
        }
    }

    public void stand() {
        requireInProgress();
        advance();
    }

    /** Moves to the next hand that can still be played, finishing the round if there is none. */
    private void advance() {
        do {
            active++;
        } while (active < hands.size() && activeHand().score() == 21);
        if (active == hands.size()) {
            // The dealer only draws if a player hand is still standing.
            if (hands.stream().anyMatch(h -> !h.isBust())) {
                // Dealer hits on 16 or less and stands on any 17, soft included.
                while (dealer.score() < 17) {
                    dealer.add(deck.draw());
                }
            }
            finish();
        }
    }

    private void finish() {
        outcomes = hands.stream().map(this::decide).toList();
    }

    private Outcome decide(Hand player) {
        // Two cards totalling 21 after a split are not a natural.
        if (hands.size() == 1 && player.isBlackjack()) {
            return dealer.isBlackjack() ? Outcome.PUSH : Outcome.BLACKJACK;
        }
        if (player.isBust() || dealer.isBlackjack()) {
            return Outcome.LOSS;
        }
        if (dealer.isBust() || player.score() > dealer.score()) {
            return Outcome.WIN;
        }
        return player.score() < dealer.score() ? Outcome.LOSS : Outcome.PUSH;
    }

    private Hand activeHand() {
        return hands.get(active);
    }

    private void requireInProgress() {
        if (isOver()) {
            throw new IllegalStateException("The hand is already over");
        }
    }

    public boolean isOver() {
        return outcomes != null;
    }

    /** Index of the hand being played; meaningful only while the round is in progress. */
    public int activeIndex() {
        return active;
    }

    /** One outcome per hand, in the order of {@link #hands()}; the round must be over. */
    public List<Outcome> outcomes() {
        return outcomes;
    }

    public List<Hand> hands() {
        return List.copyOf(hands);
    }

    public Hand dealer() {
        return dealer;
    }
}
