import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { App } from './app';

const API = 'http://localhost:8082/api/game';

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
      playerHand: ['10S', '9H'], playerScore: 19, dealerHand: ['KD'], dealerScore: 10,
      finished: false, outcome: null, bet: 10, scoreDelta: null, balance: 0,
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
});
