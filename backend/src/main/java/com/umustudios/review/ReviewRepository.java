package com.umustudios.review;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @EntityGraph(attributePaths = "user")
    List<Review> findByStory_Id(Long storyId);

    Optional<Review> findByStory_IdAndUser_Id(Long storyId, Long userId);

    @Query("select new com.umustudios.review.RatingSummary(avg(r.rating), count(r.rating)) "
            + "from Review r where r.story.id = :storyId")
    RatingSummary summary(@Param("storyId") Long storyId);
}
