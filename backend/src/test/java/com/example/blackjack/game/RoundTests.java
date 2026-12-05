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
        assertThat(round.outcomes().getFirst()).isEqualTo(Outcome.WIN);
    }

    @Test
    void dealerStandsOnHardAndSoftSeventeen() {
        for (Round round : new Round[] {
                new Round(deck(TEN, TEN, EIGHT, SEVEN)),
                new Round(deck(TEN, ACE, EIGHT, SIX)) }) {
            round.stand();
            assertThat(round.dealer().cards()).hasSize(2);
            assertThat(round.outcomes().getFirst()).isEqualTo(Outcome.WIN);
        }
    }

    @Test
    void naturalsEndTheHandOnTheDeal() {
        assertThat(new Round(deck(ACE, NINE, KING, SEVEN)).outcomes().getFirst()).isEqualTo(Outcome.BLACKJACK);
        assertThat(new Round(deck(NINE, ACE, SEVEN, KING)).outcomes().getFirst()).isEqualTo(Outcome.LOSS);
        assertThat(new Round(deck(ACE, ACE, KING, KING)).outcomes().getFirst()).isEqualTo(Outcome.PUSH);
    }

    @Test
    void bustingLosesAndEndsTheHand() {
        Round round = new Round(deck(TEN, TEN, SIX, SEVEN, KING));
        round.hit();
        assertThat(round.outcomes().getFirst()).isEqualTo(Outcome.LOSS);
        assertThatIllegalStateException().isThrownBy(round::hit);
        assertThatIllegalStateException().isThrownBy(round::stand);
    }

    @Test
    void reachingTwentyOneStandsAutomatically() {
        Round round = new Round(deck(TEN, TEN, SIX, SEVEN, FIVE));
        round.hit();
        assertThat(round.outcomes().getFirst()).isEqualTo(Outcome.WIN);
    }

    @Test
    void equalScoresPushAndLowerScoreLoses() {
        Round push = new Round(deck(TEN, TEN, EIGHT, EIGHT));
        push.stand();
        assertThat(push.outcomes().getFirst()).isEqualTo(Outcome.PUSH);
        Round loss = new Round(deck(TEN, TEN, SEVEN, NINE));
        loss.stand();
        assertThat(loss.outcomes().getFirst()).isEqualTo(Outcome.LOSS);
    }

    @Test
    void onlyEqualValuesCanBeSplit() {
        assertThat(new Round(deck(EIGHT, TEN, EIGHT, SEVEN)).canSplit()).isTrue();
        assertThat(new Round(deck(TEN, TEN, KING, SEVEN)).canSplit()).isTrue();
        assertThat(new Round(deck(QUEEN, TEN, KING, SEVEN)).canSplit()).isTrue();
        Round unequal = new Round(deck(KING, TEN, NINE, SEVEN));
        assertThat(unequal.canSplit()).isFalse();
        assertThatIllegalStateException().isThrownBy(unequal::split);
        // A dealer natural ends the round before a split is possible.
        assertThat(new Round(deck(EIGHT, ACE, EIGHT, KING)).canSplit()).isFalse();
    }

    @Test
    void splitHandsArePlayedInTurnBeforeTheDealer() {
        Round round = new Round(deck(EIGHT, TEN, EIGHT, SIX, THREE, TEN, KING, TWO));
        round.split();
        assertThat(round.hands()).extracting(Hand::score).containsExactly(11, 18);
        round.hit();
        assertThat(round.activeIndex()).isEqualTo(1);
        assertThat(round.dealer().cards()).hasSize(2);
        round.stand();
        assertThat(round.dealer().score()).isEqualTo(18);
        assertThat(round.outcomes()).containsExactly(Outcome.WIN, Outcome.PUSH);
    }

    @Test
    void pairsCannotBeSplitAgain() {
        Round round = new Round(deck(EIGHT, TEN, EIGHT, SEVEN, EIGHT, EIGHT));
        round.split();
        assertThat(round.canSplit()).isFalse();
        assertThatIllegalStateException().isThrownBy(round::split);
    }

    @Test
    void dealerDoesNotDrawWhenBothSplitHandsBust() {
        Round round = new Round(deck(EIGHT, TEN, EIGHT, SIX, SEVEN, SIX, KING, QUEEN));
        round.split();
        round.hit();
        assertThat(round.isOver()).isFalse();
        round.hit();
        assertThat(round.dealer().cards()).hasSize(2);
        assertThat(round.outcomes()).containsExactly(Outcome.LOSS, Outcome.LOSS);
    }

    @Test
    void aBustedHandLosesEvenIfTheDealerBusts() {
        Round round = new Round(deck(EIGHT, TEN, EIGHT, SIX, SEVEN, TEN, KING, QUEEN));
        round.split();
        round.hit();
        round.stand();
        assertThat(round.dealer().isBust()).isTrue();
        assertThat(round.outcomes()).containsExactly(Outcome.LOSS, Outcome.WIN);
    }

    @Test
    void splitAcesGetOneCardEachAndTwentyOneIsNotBlackjack() {
        Round round = new Round(deck(ACE, TEN, ACE, SEVEN, KING, FIVE));
        round.split();
        assertThat(round.isOver()).isTrue();
        assertThat(round.hands()).extracting(h -> h.cards().size()).containsExactly(2, 2);
        assertThat(round.outcomes()).containsExactly(Outcome.WIN, Outcome.LOSS);
    }

    @Test
    void splitHandsOnTwentyOneStandAutomatically() {
        Round first = new Round(deck(TEN, TEN, TEN, SEVEN, ACE, FIVE));
        first.split();
        assertThat(first.activeIndex()).isEqualTo(1);

        Round second = new Round(deck(TEN, TEN, TEN, SEVEN, FIVE, ACE));
        second.split();
        second.stand();
        assertThat(second.isOver()).isTrue();

        Round both = new Round(deck(TEN, TEN, TEN, SEVEN, ACE, ACE));
        both.split();
        assertThat(both.outcomes()).containsExactly(Outcome.WIN, Outcome.WIN);
    }
}
