import { Component, computed, input } from '@angular/core';

const SUITS: Record<string, { symbol: string; name: string }> = {
  C: { symbol: '♣', name: 'clubs' },
  D: { symbol: '♦', name: 'diamonds' },
  H: { symbol: '♥', name: 'hearts' },
  S: { symbol: '♠', name: 'spades' },
};

/** Draws a card from a code such as "AS" or "10H"; with no code it shows the back. */
@Component({
  selector: 'app-playing-card',
  template: `
    @if (face(); as card) {
      <div class="card" [class.red]="card.red" role="img" [attr.aria-label]="card.label">
        <span>{{ card.rank }}</span>
        <span class="suit">{{ card.symbol }}</span>
        <span class="bottom">{{ card.rank }}</span>
      </div>
    } @else {
      <div class="card back" role="img" aria-label="Face-down card"></div>
    }
  `,
  styles: `
    .card {
      width: clamp(3.5rem, 14vw, 5.5rem);
      aspect-ratio: 5 / 7;
      box-sizing: border-box;
      padding: 0.4rem;
      display: flex;
      flex-direction: column;
      justify-content: space-between;
      border-radius: 0.5rem;
      background: #fff;
      color: #1b1b1b;
      font-weight: 700;
      box-shadow: 0 3px 8px rgb(0 0 0 / 35%);
    }
    .red { color: #c0182b; }
    .suit { font-size: 2rem; text-align: center; line-height: 1; }
    .bottom { transform: rotate(180deg); }
    .back {
      border: 3px solid #fff;
      background: repeating-linear-gradient(45deg, #8d1f2d 0 6px, #a93a47 6px 12px);
    }
  `,
})
export class PlayingCard {
  readonly code = input<string>();

  protected readonly face = computed(() => {
    const code = this.code();
    if (!code) {
      return null;
    }
    const rank = code.slice(0, -1);
    const suit = code.slice(-1);
    const { symbol, name } = SUITS[suit];
    return { rank, symbol, red: suit === 'D' || suit === 'H', label: `${rank} of ${name}` };
  });
}
