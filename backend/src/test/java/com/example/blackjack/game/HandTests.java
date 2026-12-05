package com.example.blackjack.game;

import static com.example.blackjack.game.Rank.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HandTests {

    private static Hand hand(Rank... ranks) {
        Hand hand = new Hand();
        Cards.of(ranks).forEach(hand::add);
        return hand;
    }

    private static void assertScore(Hand hand, int score, boolean soft) {
        assertThat(hand.score()).isEqualTo(score);
        assertThat(hand.isSoft()).isEqualTo(soft);
    }

    @Test
    void scoresHardHands() {
        assertScore(hand(), 0, false);
        assertScore(hand(TWO, NINE), 11, false);
        assertScore(hand(JACK, QUEEN, KING), 30, false);
    }

    @Test
    void countsAnAceAsElevenWhenItFits() {
        assertScore(hand(ACE), 11, true);
        assertScore(hand(ACE, SIX), 17, true);
        assertScore(hand(ACE, FIVE, FIVE), 21, true);
    }

    @Test
    void countsAnAceAsOneWhenElevenWouldBust() {
        assertScore(hand(ACE, SIX, KING), 17, false);
        assertScore(hand(KING, QUEEN, ACE), 21, false);
    }

    @Test
    void countsAtMostOneAceAsEleven() {
        assertScore(hand(ACE, ACE), 12, true);
        assertScore(hand(ACE, ACE, NINE), 21, true);
        assertScore(hand(ACE, ACE, ACE, ACE, KING), 14, false);
    }

    @Test
    void detectsBustAndNaturalBlackjack() {
        assertThat(hand(KING, QUEEN, TWO).isBust()).isTrue();
        assertThat(hand(ACE, KING).isBlackjack()).isTrue();
        assertThat(hand(SEVEN, SEVEN, SEVEN).isBlackjack()).isFalse();
    }
}
