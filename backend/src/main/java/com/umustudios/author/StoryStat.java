package com.umustudios.author;

/** Numbers for one story on the Write dashboard. */
public record StoryStat(Long id, String title, long views, long inLibraries, int publishedChapters, int draftChapters) {
}
