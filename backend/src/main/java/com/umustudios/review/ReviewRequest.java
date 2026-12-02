package com.umustudios.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/** Readers send a rating and optionally a short text. The story's author sends text only. */
public record ReviewRequest(
        @Min(1) @Max(5) Integer rating,
        @Size(max = 1000) String text) {
}
