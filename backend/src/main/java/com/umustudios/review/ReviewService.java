package com.umustudios.review;

import com.umustudios.common.ApiException;
import com.umustudios.story.Story;
import com.umustudios.story.StoryRepository;
import com.umustudios.user.UserRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    static final int MAX_WORDS = 100;

    private final ReviewRepository reviews;
    private final StoryRepository stories;
    private final UserRepository users;

    ReviewService(ReviewRepository reviews, StoryRepository stories, UserRepository users) {
        this.reviews = reviews;
        this.stories = stories;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public ReviewsResponse list(long storyId) {
        long authorId = story(storyId).getAuthor().getId();
        List<ReviewDto> list = reviews.findByStory_Id(storyId).stream()
                .sorted(Comparator
                        .comparing((Review r) -> r.getUser().getId() != authorId)
                        .thenComparing(Review::getCreatedAt, Comparator.reverseOrder()))
                .map(r -> ReviewDto.from(r, authorId))
                .toList();
        RatingSummary s = reviews.summary(storyId);
        Double average = s.average() == null ? null : Math.round(s.average() * 10) / 10.0;
        return new ReviewsResponse(average, s.count(), list);
    }

    /** Creates the user's review of this story, or replaces it if they already wrote one. */
    @Transactional
    public ReviewDto save(long userId, long storyId, ReviewRequest req) {
        Story story = story(storyId);
        long authorId = story.getAuthor().getId();
        boolean isAuthor = authorId == userId;
        String text = req.text() == null || req.text().isBlank() ? null : req.text().trim();

        if (isAuthor && req.rating() != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "rating: the author cannot rate their own story");
        }
        if (isAuthor && text == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "text: write a note for your readers");
        }
        if (!isAuthor && req.rating() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "rating: pick 1 to 5 stars");
        }
        if (text != null && text.split("\\s+").length > MAX_WORDS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "text: keep it to " + MAX_WORDS + " words");
        }

        Review review = reviews.findByStory_IdAndUser_Id(storyId, userId)
                .orElseGet(() -> new Review(story, users.getReferenceById(userId)));
        review.set(req.rating(), text);
        return ReviewDto.from(reviews.save(review), authorId);
    }

    @Transactional
    public void delete(long userId, long storyId) {
        Review review = reviews.findByStory_IdAndUser_Id(storyId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "You have not reviewed this story"));
        reviews.delete(review);
    }

    private Story story(long storyId) {
        return stories.findById(storyId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Story not found"));
    }
}
