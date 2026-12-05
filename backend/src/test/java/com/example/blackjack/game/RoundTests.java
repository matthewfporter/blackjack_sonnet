package com.example.blackjack.game;

import static com.example.blackjack.game.Cards.deck;
import static com.example.blackjack.game.Rank.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.HashSet;
import java.util.Random;

import org.junit.jupiter.api.Test;

class RoundTests {

    @Test
    void shuffledDeckHas52DistinctCards() {
        Deck deck = Deck.shuffled(new Random(1));
        var seen = new HashSet<Card>();
        while (deck.size() > 0) {
            seen.add(deck.draw());
        }
        assertThat(seen).hasSize(52);
    }

    @Test
    void dealerHitsOnSixteen() {
        Round round = new Round(deck(TEN, TEN, NINE, SIX, TWO));
        round.stand();
        assertThat(round.dealer().score()).isEqualTo(18);
        assertThat(round.outcome()).isEqualTo(Outcome.WIN);
    }

    @Test
    void dealerStandsOnHardAndSoftSeventeen() {
        for (Round round : new Round[] {
                new Round(deck(TEN, TEN, EIGHT, SEVEN)),
                new Round(deck(TEN, ACE, EIGHT, SIX)) }) {
            round.stand();
            assertThat(round.dealer().cards()).hasSize(2);
            assertThat(round.outcome()).isEqualTo(Outcome.WIN);
        }
    }

    @Test
    void naturalsEndTheHandOnTheDeal() {
        assertThat(new Round(deck(ACE, NINE, KING, SEVEN)).outcome()).isEqualTo(Outcome.BLACKJACK);
        assertThat(new Round(deck(NINE, ACE, SEVEN, KING)).outcome()).isEqualTo(Outcome.LOSS);
        assertThat(new Round(deck(ACE, ACE, KING, KING)).outcome()).isEqualTo(Outcome.PUSH);
    }

    @Test
    void bustingLosesAndEndsTheHand() {
        Round round = new Round(deck(TEN, TEN, SIX, SEVEN, KING));
        round.hit();
        assertThat(round.outcome()).isEqualTo(Outcome.LOSS);
        assertThatIllegalStateException().isThrownBy(round::hit);
        assertThatIllegalStateException().isThrownBy(round::stand);
    }

    @Test
    void reachingTwentyOneStandsAutomatically() {
        Round round = new Round(deck(TEN, TEN, SIX, SEVEN, FIVE));
        round.hit();
        assertThat(round.outcome()).isEqualTo(Outcome.WIN);
    }

    @Test
    void equalScoresPushAndLowerScoreLoses() {
        Round push = new Round(deck(TEN, TEN, EIGHT, EIGHT));
        push.stand();
        assertThat(push.outcome()).isEqualTo(Outcome.PUSH);
        Round loss = new Round(deck(TEN, TEN, SEVEN, NINE));
        loss.stand();
        assertThat(loss.outcome()).isEqualTo(Outcome.LOSS);
    }
}
