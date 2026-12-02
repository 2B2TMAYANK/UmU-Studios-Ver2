package com.umustudios.chapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    List<PublicChapterRow> findByStory_IdAndStatusOrderByNumberAsc(Long storyId, ChapterStatus status);

    Optional<Chapter> findByStory_IdAndNumberAndStatus(Long storyId, int number, ChapterStatus status);

    List<WriterChapterRow> findByStory_Author_IdAndStatusOrderByUpdatedAtDesc(Long authorId, ChapterStatus status);

    boolean existsByIdAndStatus(Long id, ChapterStatus status);

    boolean existsByStory_IdAndNumberAndStatus(Long storyId, int number, ChapterStatus status);

    @EntityGraph(attributePaths = {"story", "story.author"})
    Optional<Chapter> findWithStoryById(Long id);

    @Query("select coalesce(max(c.number), 0) from Chapter c where c.story.id = :storyId")
    int maxNumber(@Param("storyId") Long storyId);

    @Query("select max(c.number) from Chapter c where c.story.id = :storyId "
            + "and c.status = com.umustudios.chapter.ChapterStatus.PUBLISHED and c.number < :number")
    Integer previousNumber(@Param("storyId") Long storyId, @Param("number") int number);

    @Query("select min(c.number) from Chapter c where c.story.id = :storyId "
            + "and c.status = com.umustudios.chapter.ChapterStatus.PUBLISHED and c.number > :number")
    Integer nextNumber(@Param("storyId") Long storyId, @Param("number") int number);

    /** Published and draft chapter counts for every story of one author. */
    @Query("select c.story.id as storyId, c.status as status, count(c) as total from Chapter c "
            + "where c.story.author.id = :authorId group by c.story.id, c.status")
    List<StatusCount> countsByStatus(@Param("authorId") Long authorId);

    interface StatusCount {
        Long getStoryId();
        ChapterStatus getStatus();
        Long getTotal();
    }
}
