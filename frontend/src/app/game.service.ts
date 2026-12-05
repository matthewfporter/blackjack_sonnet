import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

const API = 'http://localhost:8082/api/game';

export type Outcome = 'WIN' | 'LOSS' | 'PUSH' | 'BLACKJACK';

export interface PlayerHand {
  cards: string[];
  score: number;
  bet: number;
  outcome: Outcome | null;
  scoreDelta: number | null;
}

export interface GameState {
  hands: PlayerHand[];
  activeHand: number | null;
  canSplit: boolean;
  dealerHand: string[];
  dealerScore: number;
  finished: boolean;
  scoreDelta: number | null;
  balance: number;
}

export interface GameRecord {
  id: number;
  playerHand: string;
  dealerHand: string;
  outcome: Outcome;
  bet: number;
  scoreDelta: number;
  runningBalance: number;
  playedAt: string;
}

@Injectable({ providedIn: 'root' })
export class GameService {
  private readonly http = inject(HttpClient);

  start() {
    return this.http.post<GameState>(`${API}/start`, null);
  }

  hit() {
    return this.http.post<GameState>(`${API}/hit`, null);
  }

  stand() {
    return this.http.post<GameState>(`${API}/stand`, null);
  }

  split() {
    return this.http.post<GameState>(`${API}/split`, null);
  }

  history() {
    return this.http.get<GameRecord[]>(`${API}/history`);
  }
}
