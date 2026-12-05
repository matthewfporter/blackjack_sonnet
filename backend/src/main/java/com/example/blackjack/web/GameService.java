package com.example.blackjack.web;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import com.example.blackjack.game.Card;
import com.example.blackjack.game.DeckFactory;
import com.example.blackjack.game.Hand;
import com.example.blackjack.game.Outcome;
import com.example.blackjack.game.Round;
import com.example.blackjack.history.GameRecord;
import com.example.blackjack.history.GameRecordRepository;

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

    /** Records the hand if it has just finished, and describes the current state. */
    private GameState settle() {
        BigDecimal balance = records.findTopByOrderByIdDesc()
                .map(GameRecord::getRunningBalance)
                .orElse(BigDecimal.ZERO);
        Hand player = round.player();
        Hand dealer = round.dealer();
        if (!round.isOver()) {
            Card upCard = dealer.cards().getFirst();
            Hand visible = new Hand();
            visible.add(upCard);
            return new GameState(codes(player), player.score(), List.of(upCard.code()), visible.score(),
                    false, null, bet, null, balance);
        }
        BigDecimal delta = delta(round.outcome(), bet);
        balance = balance.add(delta);
        unsaved = true;
        records.save(new GameRecord(String.join(",", codes(player)), String.join(",", codes(dealer)),
                round.outcome(), bet, delta, balance, Instant.now()));
        unsaved = false;
        return new GameState(codes(player), player.score(), codes(dealer), dealer.score(),
                true, round.outcome(), bet, delta, balance);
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
