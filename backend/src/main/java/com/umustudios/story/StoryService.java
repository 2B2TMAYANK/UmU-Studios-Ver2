package com.umustudios.story;

import com.umustudios.common.ApiException;
import com.umustudios.genre.Genre;
import com.umustudios.genre.GenreRepository;
import com.umustudios.user.UserRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoryService {

    private final StoryRepository stories;
    private final GenreRepository genres;
    private final UserRepository users;

    StoryService(StoryRepository stories, GenreRepository genres, UserRepository users) {
        this.stories = stories;
        this.genres = genres;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<StoryResponse> list(StoryType type, String genre, String q, Long authorId) {
        return stories.findAll(StorySpecs.filter(type, genre, q, authorId), Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().map(StoryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public StoryResponse get(long id) {
        return StoryResponse.from(find(id));
    }

    @Transactional
    public StoryResponse create(long userId, StoryRequest req) {
        var author = users.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account no longer exists"));
        Story story = new Story(author);
        fill(story, req);
        return StoryResponse.from(stories.save(story));
    }

    @Transactional
    public StoryResponse update(long id, long userId, StoryRequest req) {
        Story story = ownedBy(id, userId);
        fill(story, req);
        return StoryResponse.from(story);
    }

    @Transactional
    public void delete(long id, long userId) {
        stories.delete(ownedBy(id, userId));
    }

    private Story find(long id) {
        return stories.findWithDetailsById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Story not found"));
    }

    private Story ownedBy(long id, long userId) {
        Story story = find(id);
        if (!story.getAuthor().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This is not your story");
        }
        return story;
    }

    private void fill(Story story, StoryRequest req) {
        boolean fanfic = req.type() == StoryType.FANFIC;
        String fandom = req.fandom() == null ? "" : req.fandom().trim();
        if (fanfic && fandom.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "fandom: required for fan fiction");
        }
        Set<Long> wanted = new HashSet<>(req.genreIds());
        List<Genre> found = genres.findAllById(wanted.stream().map(Long::intValue).toList());
        if (found.size() != wanted.size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "genreIds: unknown genre");
        }
        String cover = req.coverUrl() == null || req.coverUrl().isBlank() ? null : req.coverUrl().trim();
        story.apply(req.title().trim(), req.type(), fanfic ? fandom : null, req.synopsis().trim(), cover, Set.copyOf(found));
    }
}
