package com.umustudios.chapter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Title and text. A draft may have an empty text; publishing needs text. */
public record ChapterRequest(
        @NotBlank @Size(max = 150) String title,
        @NotNull @Size(max = 100000) String body) {
}
