---
name: blackjack-rules
description: Game rules and invariants for this Blackjack app. Use when changing or reviewing dealing, shuffling, hand scoring, hit/stand, dealer play, outcomes, bets, payouts or balance.
---

# Blackjack rules

These describe current behavior. Change one only when the task asks, and update this file in the same change.

## Rules
- A fresh 52-card deck is shuffled (Fisher-Yates, `SecureRandom`) for every hand.
- Deal order: player, dealer, player, dealer.
- An Ace counts as 11 if that does not bust the hand, otherwise 1. J, Q and K count as 10.
- A natural (two-card 21) on either side ends the hand at once. Both naturals is a `PUSH`.
- A player bust is a `LOSS`; the dealer draws no more.
- Reaching 21 by hitting stands automatically.
- The dealer hits on 16 or less and stands on every 17, including soft 17.
- Outcomes and balance change: `BLACKJACK` +1.5 x bet, `WIN` +bet, `LOSS` -bet, `PUSH` 0.
- Bets are 1 to 1000, default 10. The balance starts at 0 and may go negative.
- Split: only the first two cards, of equal value (10, J, Q and K all match each other, e.g. K+Q), once per round. The second hand carries the same bet.
- On a split each hand gets its second card at once, then the hands are played in order. A hand on 21 stands automatically.
- Split Aces get one card each and stand. 21 after a split is not a `BLACKJACK`.
- The dealer plays after all player hands, and draws nothing if they all bust.
- Each player hand has its own outcome and its own history record.
- No double down, insurance or surrender.

## Checklist
- [ ] Logic is in `backend/` only (`game/` for rules, `web/GameService` for payouts and state). None in `frontend/`.
- [ ] `game/` has no web or persistence dependencies.
- [ ] The dealer's hole card and full score stay hidden until the hand is over.
- [ ] A finished round records each player hand exactly once, in one `saveAll`; play methods stay `synchronized`.
- [ ] Invalid moves still return 409.
- [ ] Money uses `BigDecimal`.
- [ ] Tests cover the change with fixed deals from the `Cards` helper (`HandTests`, `RoundTests`, `GameControllerTests`).
- [ ] `./mvnw test` passes (run from `backend/`).
- [ ] If a response field or outcome value changed, follow `api-contract-sync`. A new `Outcome` value also needs a database constraint check (`postgres-blackjack-db`).
