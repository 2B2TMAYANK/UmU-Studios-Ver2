package com.umustudios.review;

import java.util.List;

/** Everything the Reviews section needs: the average, the count, and the list with the author's note first. */
public record ReviewsResponse(Double average, long count, List<ReviewDto> reviews) {
}
