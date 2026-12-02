package com.umustudios.library;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LibraryRepository extends JpaRepository<LibraryEntry, LibraryEntry.Key> {

    List<LibraryEntry> findByUserIdOrderByAddedAtDesc(Long userId);

    /** Everyone who has this story in their library, except the given user (the author). */
    @Query("select l.userId from LibraryEntry l where l.storyId = :storyId and l.userId <> :exceptUserId")
    List<Long> readerIds(@Param("storyId") Long storyId, @Param("exceptUserId") Long exceptUserId);

    /** For each library story: how many chapters are published and the number of the first one. */
    @Query("select l.storyId as storyId, count(c) as published, min(c.number) as first "
            + "from LibraryEntry l, Chapter c "
            + "where l.userId = :userId and c.story.id = l.storyId "
            + "and c.status = com.umustudios.chapter.ChapterStatus.PUBLISHED group by l.storyId")
    List<PublishedCount> publishedCounts(@Param("userId") Long userId);

    /** For each library story: the number of the first published chapter after the last one read. */
    @Query("select l.storyId as storyId, min(c.number) as next "
            + "from LibraryEntry l, Chapter c "
            + "where l.userId = :userId and c.story.id = l.storyId "
            + "and c.status = com.umustudios.chapter.ChapterStatus.PUBLISHED and c.number > l.lastReadChapter "
            + "group by l.storyId")
    List<NextUnread> nextUnread(@Param("userId") Long userId);

    /** How many libraries each story of one author is in. */
    @Query("select l.storyId as storyId, count(l) as total from LibraryEntry l, Story s "
            + "where l.storyId = s.id and s.author.id = :authorId group by l.storyId")
    List<LibraryCount> countsForAuthor(@Param("authorId") Long authorId);

    interface LibraryCount {
        Long getStoryId();
        Long getTotal();
    }

    interface PublishedCount {
        Long getStoryId();
        Long getPublished();
        Integer getFirst();
    }

    interface NextUnread {
        Long getStoryId();
        Integer getNext();
    }
}
