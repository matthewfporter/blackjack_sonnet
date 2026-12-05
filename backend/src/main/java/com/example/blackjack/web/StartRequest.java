package com.example.blackjack.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record StartRequest(@Min(1) @Max(1000) Integer bet) {
}
