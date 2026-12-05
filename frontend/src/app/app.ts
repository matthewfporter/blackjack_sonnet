import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';

import { GameRecord, GameService, GameState } from './game.service';
import { PlayingCard } from './playing-card';

@Component({
  imports: [DatePipe, PlayingCard],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly api = inject(GameService);

  protected readonly game = signal<GameState | null>(null);
  protected readonly history = signal<GameRecord[]>([]);
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly historyError = signal('');
  /** True when the server has an unfinished hand, even if this page has not seen its cards. */
  protected readonly inProgress = signal(false);
  protected readonly balance = computed(
    () => this.game()?.balance ?? this.history()[0]?.runningBalance ?? 0,
  );

  constructor() {
    this.loadHistory();
  }

  protected newHand() {
    this.play(this.api.start());
  }

  protected hit() {
    this.play(this.api.hit());
  }

  protected stand() {
    this.play(this.api.stand());
  }

  protected split() {
    this.play(this.api.split());
  }

  private play(request: Observable<GameState>) {
    this.busy.set(true);
    this.error.set('');
    request.subscribe({
      next: (state) => {
        this.game.set(state);
        this.inProgress.set(!state.finished);
        this.busy.set(false);
        if (state.finished) {
          this.loadHistory();
        }
      },
      error: (response: HttpErrorResponse) => {
        this.busy.set(false);
        this.handleError(response);
      },
    });
  }

  private handleError(response: HttpErrorResponse) {
    if (response.status !== 409) {
      this.error.set('The game server request failed. Check that the backend is running.');
      return;
    }
    if (response.error?.detail === 'This hand cannot be split') {
      // The hand is still live, so keep it on the table.
      this.game.update((state) => state && { ...state, canSplit: false });
      this.error.set('This hand cannot be split. Choose Hit or Stand.');
      return;
    }
    // The server and page disagree, e.g. after a reload or a backend restart.
    const handExists = response.error?.detail === 'A hand is already in progress'
      || this.game() === null && this.inProgress();
    this.inProgress.set(handExists);
    if (!handExists) {
      this.game.set(null);
    }
    this.error.set(handExists
      ? 'A hand is already in progress. Choose Hit or Stand to continue it.'
      : 'That hand is no longer active. Start a new hand.');
    this.loadHistory();
  }

  private loadHistory() {
    this.api.history().subscribe({
      next: (records) => {
        this.history.set(records);
        this.historyError.set('');
      },
      error: () => this.historyError.set('Could not load history.'),
    });
  }
}
