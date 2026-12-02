package com.umustudios.genre;

public record GenreDto(Integer id, String name) {

    public static GenreDto from(Genre g) {
        return new GenreDto(g.getId(), g.getName());
    }
}
