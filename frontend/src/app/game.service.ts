import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

const API = 'http://localhost:8082/api/game';

export type Outcome = 'WIN' | 'LOSS' | 'PUSH' | 'BLACKJACK';

export interface GameState {
  playerHand: string[];
  playerScore: number;
  dealerHand: string[];
  dealerScore: number;
  finished: boolean;
  outcome: Outcome | null;
  bet: number;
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

  history() {
    return this.http.get<GameRecord[]>(`${API}/history`);
  }
}
