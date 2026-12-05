import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { App } from './app';

const API = 'http://localhost:8082/api/game';

const hand = (cards: string[], score: number) =>
  ({ cards, score, bet: 10, outcome: null, scoreDelta: null });

const pair = {
  hands: [hand(['8S', '8H'], 16)], activeHand: 0, canSplit: true,
  dealerHand: ['KD'], dealerScore: 10, finished: false, scoreDelta: null, balance: 0,
};

describe('App', () => {
  async function setup() {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(App);
    const http = TestBed.inject(HttpTestingController);
    http.expectOne(`${API}/history`).flush([]);
    await fixture.whenStable();
    const element = fixture.nativeElement as HTMLElement;
    const button = (name: string) =>
      Array.from(element.querySelectorAll('button')).find((b) => b.textContent?.trim() === name)!;
    return { fixture, http, element, button };
  }

  it('deals a hand and hides the dealer hole card', async () => {
    const { fixture, http, element, button } = await setup();
    button('New Hand').click();
    http.expectOne(`${API}/start`).flush({
      hands: [hand(['10S', '9H'], 19)], activeHand: 0, canSplit: false,
      dealerHand: ['KD'], dealerScore: 10, finished: false, scoreDelta: null, balance: 0,
    });
    await fixture.whenStable();

    expect(element.querySelectorAll('app-playing-card').length).toBe(4);
    expect(element.querySelector('[aria-label="Face-down card"]')).not.toBeNull();
    expect(button('Hit').disabled).toBe(false);
    expect(button('New Hand').disabled).toBe(true);
  });

  it('lets the player resume a hand left on the server', async () => {
    const { fixture, http, button } = await setup();
    button('New Hand').click();
    http.expectOne(`${API}/start`).flush(
      { detail: 'A hand is already in progress' },
      { status: 409, statusText: 'Conflict' },
    );
    http.expectOne(`${API}/history`).flush([]);
    await fixture.whenStable();

    expect(button('Hit').disabled).toBe(false);
    expect(button('Stand').disabled).toBe(false);
  });

  it('splits a pair into two hands and marks the active one', async () => {
    const { fixture, http, element, button } = await setup();
    expect(button('Split').disabled).toBe(true);
    button('New Hand').click();
    http.expectOne(`${API}/start`).flush(pair);
    await fixture.whenStable();

    button('Split').click();
    http.expectOne(`${API}/split`).flush({
      ...pair, canSplit: false, hands: [hand(['8S', '3H'], 11), hand(['8H', 'KC'], 18)],
    });
    await fixture.whenStable();

    const hands = element.querySelectorAll('.player-hand');
    expect(hands.length).toBe(2);
    expect(hands[0].classList).toContain('active');
    expect(hands[1].classList).not.toContain('active');
    expect(button('Split').disabled).toBe(true);
  });

  it('keeps the hand on the table when a split is rejected', async () => {
    const { fixture, http, element, button } = await setup();
    button('New Hand').click();
    http.expectOne(`${API}/start`).flush(pair);
    await fixture.whenStable();

    button('Split').click();
    http.expectOne(`${API}/split`).flush(
      { detail: 'This hand cannot be split' },
      { status: 409, statusText: 'Conflict' },
    );
    await fixture.whenStable();

    expect(element.querySelectorAll('.player-hand app-playing-card').length).toBe(2);
    expect(button('Hit').disabled).toBe(false);
    expect(button('Split').disabled).toBe(true);
  });
});
