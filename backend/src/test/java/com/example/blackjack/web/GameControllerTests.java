package com.example.blackjack.web;

import static com.example.blackjack.game.Rank.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.blackjack.game.Cards;
import com.example.blackjack.game.DeckFactory;
import com.example.blackjack.history.GameRecord;
import com.example.blackjack.history.GameRecordRepository;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(GameController.class)
@Import(GameService.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GameControllerTests {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    DeckFactory decks;

    @MockitoBean
    GameRecordRepository records;

    @Test
    void hidesTheHoleCardThenRecordsTheFinishedHand() throws Exception {
        when(decks.newDeck()).thenReturn(Cards.deck(TEN, TEN, NINE, SEVEN));

        mvc.perform(post("/api/game/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dealerHand.length()").value(1))
                .andExpect(jsonPath("$.dealerScore").value(10))
                .andExpect(jsonPath("$.finished").value(false));
        mvc.perform(post("/api/game/start")).andExpect(status().isConflict());
        mvc.perform(post("/api/game/stand"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value("WIN"))
                .andExpect(jsonPath("$.balance").value(10));

        var saved = ArgumentCaptor.forClass(GameRecord.class);
        verify(records).save(saved.capture());
        assertThat(saved.getValue().getDealerHand()).isEqualTo("10S,7S");
        mvc.perform(post("/api/game/stand")).andExpect(status().isConflict());
    }

    @Test
    void paysBlackjackThreeToTwo() throws Exception {
        when(decks.newDeck()).thenReturn(Cards.deck(ACE, NINE, KING, SEVEN));
        mvc.perform(post("/api/game/start").contentType(MediaType.APPLICATION_JSON).content("{\"bet\":25}"))
                .andExpect(jsonPath("$.outcome").value("BLACKJACK"))
                .andExpect(jsonPath("$.scoreDelta").value(37.5));
        verify(records).save(any());
    }

    @Test
    void rejectsBadBetsAndMovesWithoutAHand() throws Exception {
        mvc.perform(post("/api/game/start").contentType(MediaType.APPLICATION_JSON).content("{\"bet\":0}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/game/hit")).andExpect(status().isConflict());
    }

    @Test
    void allowsOnlyTheFrontendOrigin() throws Exception {
        mvc.perform(options("/api/game/start").header("Origin", "http://localhost:4201")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4201"));
        mvc.perform(options("/api/game/start").header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
