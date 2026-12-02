package com.umustudios.comment;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = "user")
    List<Comment> findByChapter_IdOrderByCreatedAtDesc(Long chapterId);

    @EntityGraph(attributePaths = {"user", "chapter", "chapter.story", "chapter.story.author"})
    Optional<Comment> findWithOwnersById(Long id);
}
