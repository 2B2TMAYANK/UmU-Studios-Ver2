package com.umustudios.story;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/** Optional filters for the story list. A filter left empty is ignored. */
final class StorySpecs {

    private StorySpecs() {
    }

    static Specification<Story> filter(StoryType type, String genre, String q, Long authorId) {
        return (root, query, cb) -> {
            List<Predicate> all = new ArrayList<>();
            if (type != null) {
                all.add(cb.equal(root.get("type"), type));
            }
            if (authorId != null) {
                all.add(cb.equal(root.get("author").get("id"), authorId));
            }
            if (q != null && !q.isBlank()) {
                String text = q.trim().toLowerCase().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
                all.add(cb.like(cb.lower(root.get("title")), "%" + text + "%", '\\'));
            }
            if (genre != null && !genre.isBlank()) {
                all.add(cb.equal(root.join("genres").get("name"), genre));
                query.distinct(true);
            }
            return cb.and(all.toArray(Predicate[]::new));
        };
    }
}
