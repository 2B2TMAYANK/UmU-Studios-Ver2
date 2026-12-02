package com.umustudios.story;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StoryRepository extends JpaRepository<Story, Long>, JpaSpecificationExecutor<Story> {

    /** Loads author and genres in the same query so listing stories does not run one query per story. */
    @Override
    @EntityGraph(attributePaths = {"author", "genres"})
    List<Story> findAll(Specification<Story> spec, Sort sort);

    @EntityGraph(attributePaths = {"author", "genres"})
    Optional<Story> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"author", "genres"})
    List<Story> findWithDetailsByIdIn(Collection<Long> ids);

    List<StoryRow> findByAuthor_IdOrderByCreatedAtDesc(Long authorId);

    @Modifying
    @Query("update Story s set s.views = s.views + 1 where s.id = :id")
    void incrementViews(@Param("id") Long id);
}
