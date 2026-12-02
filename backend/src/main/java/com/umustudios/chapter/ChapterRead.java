package com.umustudios.chapter;

import java.time.LocalDateTime;

/** A published chapter for the Reader page, with the numbers of the chapters before and after it. */
public record ChapterRead(Long id, Long storyId, String storyTitle, int number, String title, String body,
                          LocalDateTime publishedAt, Integer previousNumber, Integer nextNumber) {
}
