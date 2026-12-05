---
name: api-contract-sync
description: Keeps the REST contract between the Spring backend and the Angular frontend in step. Use when adding or changing an endpoint, request or response field, enum value, error response, port or CORS setting.
---

# API contract sync

Base URL: `http://localhost:8082/api/game`. Allowed origin: `http://localhost:4201`.

| Endpoint | Request | Response |
|---|---|---|
| `POST /start` | optional `{ "bet": 1..1000 }` | `GameState` |
| `POST /hit` | none | `GameState` |
| `POST /stand` | none | `GameState` |
| `POST /split` | none | `GameState` |
| `GET /history` | none | `GameRecord[]`, newest first |

Errors are problem details: 400 for a bad bet, 409 for an invalid move. The frontend matches the 409 `detail` values "A hand is already in progress" and "This hand cannot be split".

`GameState` is `{ hands, activeHand, canSplit, dealerHand, dealerScore, finished, scoreDelta, balance }`. Each of `hands` is `{ cards, score, bet, outcome, scoreDelta }`. `activeHand` is null once finished; `outcome` and both `scoreDelta` fields are null until then.

## Where each side lives
| Contract | Backend (`backend/src/main/java/com/example/blackjack/`) | Frontend (`frontend/src/app/`) |
|---|---|---|
| Game state | `web/GameState.java` | `GameState`, `PlayerHand` in `game.service.ts` |
| History | `history/GameRecord.java` getters | `GameRecord` in `game.service.ts` |
| Outcome | `game/Outcome.java` | `Outcome` in `game.service.ts`, `@switch` in `app.html`, `data-outcome` styles |
| Card codes | `game/Card.java`, `Rank.java`, `Suit.java` | `playing-card.ts` |
| Routes and errors | `web/GameController.java`, `web/GameService.java` | `game.service.ts`, `app.ts` |

## Checklist
Each agent edits only its own side. Do your side's items and report the exact JSON change for the other.

Backend (`spring-backend-dev`):
- [ ] Endpoints stay under `/api/game/**`.
- [ ] No response reveals the hole card during a hand.
- [ ] A new HTTP method is added to `CorsConfig`.
- [ ] `GameControllerTests` updated; `./mvnw test` passes.

Frontend (`angular-frontend-dev`):
- [ ] Types match the backend names, types and nullability.
- [ ] No game logic added to derive a missing value; ask the backend for it.
- [ ] Specs updated; `npm test -- --watch=false` and `npm run build` pass.

Whoever coordinates:
- [ ] Both sides are done, and this file's tables are still accurate.
