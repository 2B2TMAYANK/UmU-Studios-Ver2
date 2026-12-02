package com.umustudios.library;

import com.umustudios.story.StoryResponse;

/**
 * One row of "My library".
 * hasUpdate is the red dot: a published chapter exists after the last one read.
 * continueNumber is the chapter the Continue button should open.
 */
public record LibraryItem(StoryResponse story, int lastReadChapter, int publishedChapters,
                          boolean hasUpdate, Integer continueNumber) {
}
