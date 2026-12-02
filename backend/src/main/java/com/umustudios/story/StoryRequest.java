package com.umustudios.story;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record StoryRequest(
        @NotBlank @Size(max = 150) String title,
        @NotNull StoryType type,
        @Size(max = 120) String fandom,
        @NotBlank @Size(max = 5000) String synopsis,
        @Size(max = 255) String coverUrl,
        @NotNull @Size(min = 1, max = 5, message = "pick 1 to 5 genres") List<Long> genreIds) {
}
