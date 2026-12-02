package com.umustudios.genre;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/genres")
class GenreController {

    private final GenreRepository genres;

    GenreController(GenreRepository genres) {
        this.genres = genres;
    }

    @GetMapping
    List<GenreDto> all() {
        return genres.findAll(Sort.by("name")).stream().map(GenreDto::from).toList();
    }
}
