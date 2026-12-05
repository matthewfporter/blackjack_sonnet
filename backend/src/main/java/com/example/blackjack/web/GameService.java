package com.example.blackjack.web;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.example.blackjack.game.Card;
import com.example.blackjack.game.DeckFactory;
import com.example.blackjack.game.Hand;
import com.example.blackjack.game.Outcome;
import com.example.blackjack.game.Round;
import com.example.blackjack.history.GameRecord;
import com.example.blackjack.history.GameRecordRepository;
import com.example.blackjack.web.GameState.PlayerHand;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Holds the single user's current hand in memory, so an unfinished hand is lost on restart.
 * Methods are synchronized so that concurrent requests cannot play or record a hand twice.
 */
@Service
public class GameService {

    private final DeckFactory decks;
    private final GameRecordRepository records;

    private Round round;
    private int bet;
    private boolean unsaved;

    public GameService(DeckFactory decks, GameRecordRepository records) {
        this.decks = decks;
        this.records = records;
    }

    public synchronized GameState start(int newBet) {
        if (unsaved) {
            settle(); // retry recording the previous hand before dealing a new one
        }
        if (round != null && !round.isOver()) {
            throw conflict("A hand is already in progress");
        }
        round = new Round(decks.newDeck());
        bet = newBet;
        return settle();
    }

    public synchronized GameState hit() {
        activeRound().hit();
        return settle();
    }

    public synchronized GameState stand() {
        activeRound().stand();
        return settle();
    }

    public synchronized GameState split() {
        Round current = activeRound();
        if (!current.canSplit()) {
            throw conflict("This hand cannot be split");
        }
        current.split();
        return settle();
    }

    public List<GameRecord> history() {
        return records.findAllByOrderByIdDesc();
    }

    private Round activeRound() {
        if (round == null) {
            throw conflict("No hand in progress");
        }
        if (round.isOver()) {
            throw conflict("The hand is already over");
        }
        return round;
    }

    /** Records the round if it has just finished, and describes the current state. */
    private GameState settle() {
        BigDecimal balance = records.findTopByOrderByIdDesc()
                .map(GameRecord::getRunningBalance)
                .orElse(BigDecimal.ZERO);
        Hand dealer = round.dealer();
        if (!round.isOver()) {
            Card upCard = dealer.cards().getFirst();
            Hand visible = new Hand();
            visible.add(upCard);
            List<PlayerHand> hands = round.hands().stream()
                    .map(h -> new PlayerHand(codes(h), h.score(), bet, null, null))
                    .toList();
            return new GameState(hands, round.activeIndex(), round.canSplit(), List.of(upCard.code()),
                    visible.score(), false, null, balance);
        }
        // One record per player hand, each carrying the running balance forward.
        List<PlayerHand> hands = new ArrayList<>();
        List<GameRecord> finished = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        Instant now = Instant.now();
        for (int i = 0; i < round.hands().size(); i++) {
            Hand player = round.hands().get(i);
            Outcome outcome = round.outcomes().get(i);
            BigDecimal delta = delta(outcome, bet);
            total = total.add(delta);
            balance = balance.add(delta);
            hands.add(new PlayerHand(codes(player), player.score(), bet, outcome, delta));
            finished.add(new GameRecord(String.join(",", codes(player)), String.join(",", codes(dealer)),
                    outcome, bet, delta, balance, now));
        }
        unsaved = true;
        records.saveAll(finished); // one transaction, so a split is never half recorded
        unsaved = false;
        return new GameState(hands, null, false, codes(dealer), dealer.score(), true, total, balance);
    }

    private static BigDecimal delta(Outcome outcome, int bet) {
        BigDecimal stake = BigDecimal.valueOf(bet);
        return switch (outcome) {
            case BLACKJACK -> stake.multiply(new BigDecimal("1.5"));
            case WIN -> stake;
            case LOSS -> stake.negate();
            case PUSH -> BigDecimal.ZERO;
        };
    }

    private static List<String> codes(Hand hand) {
        return hand.cards().stream().map(Card::code).collect(Collectors.toList());
    }

    private static ResponseStatusException conflict(String reason) {
        return new ResponseStatusException(HttpStatus.CONFLICT, reason);
    }
}
