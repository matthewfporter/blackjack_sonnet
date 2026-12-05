package com.example.blackjack.web;

import java.util.List;

import com.example.blackjack.history.GameRecord;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game")
public class GameController {

    static final int DEFAULT_BET = 10;

    private final GameService game;

    public GameController(GameService game) {
        this.game = game;
    }

    @PostMapping("/start")
    public GameState start(@Valid @RequestBody(required = false) StartRequest request) {
        return game.start(request == null || request.bet() == null ? DEFAULT_BET : request.bet());
    }

    @PostMapping("/hit")
    public GameState hit() {
        return game.hit();
    }

    @PostMapping("/stand")
    public GameState stand() {
        return game.stand();
    }

    @PostMapping("/split")
    public GameState split() {
        return game.split();
    }

    @GetMapping("/history")
    public List<GameRecord> history() {
        return game.history();
    }
}
