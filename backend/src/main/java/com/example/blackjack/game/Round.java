package com.example.blackjack.game;

/** One hand of Blackjack, from the deal to its outcome. */
public class Round {

    private final Deck deck;
    private final Hand player = new Hand();
    private final Hand dealer = new Hand();
    private Outcome outcome;

    public Round(Deck deck) {
        this.deck = deck;
        player.add(deck.draw());
        dealer.add(deck.draw());
        player.add(deck.draw());
        dealer.add(deck.draw());
        // A natural on either side ends the hand at once.
        if (player.isBlackjack() || dealer.isBlackjack()) {
            outcome = decide();
        }
    }

    public void hit() {
        requireInProgress();
        player.add(deck.draw());
        if (player.isBust()) {
            outcome = Outcome.LOSS;
        } else if (player.score() == 21) {
            stand();
        }
    }

    public void stand() {
        requireInProgress();
        // Dealer hits on 16 or less and stands on any 17, soft included.
        while (dealer.score() < 17) {
            dealer.add(deck.draw());
        }
        outcome = decide();
    }

    private Outcome decide() {
        if (player.isBlackjack()) {
            return dealer.isBlackjack() ? Outcome.PUSH : Outcome.BLACKJACK;
        }
        if (dealer.isBlackjack()) {
            return Outcome.LOSS;
        }
        if (dealer.isBust() || player.score() > dealer.score()) {
            return Outcome.WIN;
        }
        return player.score() < dealer.score() ? Outcome.LOSS : Outcome.PUSH;
    }

    private void requireInProgress() {
        if (isOver()) {
            throw new IllegalStateException("The hand is already over");
        }
    }

    public boolean isOver() {
        return outcome != null;
    }

    public Outcome outcome() {
        return outcome;
    }

    public Hand player() {
        return player;
    }

    public Hand dealer() {
        return dealer;
    }
}
