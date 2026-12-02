package com.umustudios.story;

import com.umustudios.genre.Genre;
import com.umustudios.genre.GenreDto;
import com.umustudios.user.AuthorDto;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record StoryResponse(Long id, String title, StoryType type, String fandom, String synopsis,
                            String coverUrl, long views, LocalDateTime createdAt,
                            AuthorDto author, List<GenreDto> genres) {

    public static StoryResponse from(Story s) {
        List<GenreDto> genres = s.getGenres().stream()
                .sorted(Comparator.comparing(Genre::getName))
                .map(GenreDto::from)
                .toList();
        return new StoryResponse(s.getId(), s.getTitle(), s.getType(), s.getFandom(), s.getSynopsis(),
                s.getCoverUrl(), s.getViews(), s.getCreatedAt(), AuthorDto.from(s.getAuthor()), genres);
    }
}
