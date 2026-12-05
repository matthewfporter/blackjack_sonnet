package com.example.blackjack.game;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

@Component
public class DeckFactory {

    private final SecureRandom random = new SecureRandom();

    public Deck newDeck() {
        return Deck.shuffled(random);
    }
}
