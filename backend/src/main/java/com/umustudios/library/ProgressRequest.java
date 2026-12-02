package com.umustudios.library;

import jakarta.validation.constraints.Min;

public record ProgressRequest(@Min(1) int chapter) {
}
