package com.example.blackjack.web;

import static com.example.blackjack.game.Rank.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.example.blackjack.game.Cards;
import com.example.blackjack.game.DeckFactory;
import com.example.blackjack.history.GameRecord;
import com.example.blackjack.history.GameRecordRepository;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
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
                .andExpect(jsonPath("$.hands[0].outcome").value("WIN"))
                .andExpect(jsonPath("$.balance").value(10));

        assertThat(savedRecords()).singleElement().extracting(GameRecord::getDealerHand).isEqualTo("10S,7S");
        mvc.perform(post("/api/game/stand")).andExpect(status().isConflict());
    }

    @Test
    void paysBlackjackThreeToTwo() throws Exception {
        when(decks.newDeck()).thenReturn(Cards.deck(ACE, NINE, KING, SEVEN));
        mvc.perform(post("/api/game/start").contentType(MediaType.APPLICATION_JSON).content("{\"bet\":25}"))
                .andExpect(jsonPath("$.hands[0].outcome").value("BLACKJACK"))
                .andExpect(jsonPath("$.scoreDelta").value(37.5));
        verify(records).saveAll(anyList());
    }

    @Test
    void rejectsBadBetsAndMovesWithoutAHand() throws Exception {
        mvc.perform(post("/api/game/start").contentType(MediaType.APPLICATION_JSON).content("{\"bet\":0}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/game/hit")).andExpect(status().isConflict());
    }

    @Test
    void splitsAPairAndRecordsBothHands() throws Exception {
        when(decks.newDeck()).thenReturn(Cards.deck(EIGHT, TEN, EIGHT, SEVEN, TEN, NINE));

        mvc.perform(post("/api/game/start")).andExpect(jsonPath("$.canSplit").value(true));
        mvc.perform(post("/api/game/split"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hands.length()").value(2))
                .andExpect(jsonPath("$.activeHand").value(0))
                .andExpect(jsonPath("$.canSplit").value(false))
                .andExpect(jsonPath("$.dealerHand.length()").value(1));
        mvc.perform(post("/api/game/split")).andExpect(status().isConflict());
        mvc.perform(post("/api/game/stand")).andExpect(jsonPath("$.activeHand").value(1));
        verify(records, never()).saveAll(anyList());
        mvc.perform(post("/api/game/stand"))
                .andExpect(jsonPath("$.hands[0].outcome").value("WIN"))
                .andExpect(jsonPath("$.hands[1].outcome").value("PUSH"))
                .andExpect(jsonPath("$.scoreDelta").value(10))
                .andExpect(jsonPath("$.balance").value(10));

        assertThat(savedRecords()).extracting(GameRecord::getPlayerHand).containsExactly("8S,10S", "8S,9S");
        assertThat(savedRecords()).extracting(r -> r.getRunningBalance().intValue()).containsExactly(10, 10);
    }

    @Test
    void rejectsSplittingUnequalValues() throws Exception {
        when(decks.newDeck()).thenReturn(Cards.deck(KING, TEN, NINE, SEVEN));
        mvc.perform(post("/api/game/start")).andExpect(jsonPath("$.canSplit").value(false));
        mvc.perform(post("/api/game/split")).andExpect(status().isConflict());
    }

    @Test
    void retriesRecordingASplitRoundThatFailedToSave() throws Exception {
        when(decks.newDeck()).thenReturn(Cards.deck(ACE, TEN, ACE, SEVEN, KING, FIVE),
                Cards.deck(TEN, TEN, NINE, SEVEN));
        when(records.saveAll(anyList()))
                .thenThrow(new DataAccessResourceFailureException("down"))
                .thenReturn(List.of());

        mvc.perform(post("/api/game/start"));
        assertThatThrownBy(() -> mvc.perform(post("/api/game/split")))
                .hasRootCauseInstanceOf(DataAccessResourceFailureException.class);
        mvc.perform(post("/api/game/start")).andExpect(status().isOk());

        verify(records, times(2)).saveAll(argThat((List<GameRecord> saved) -> saved.size() == 2));
    }

    @SuppressWarnings("unchecked")
    private List<GameRecord> savedRecords() {
        ArgumentCaptor<List<GameRecord>> saved = ArgumentCaptor.forClass(List.class);
        verify(records).saveAll(saved.capture());
        return saved.getValue();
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
