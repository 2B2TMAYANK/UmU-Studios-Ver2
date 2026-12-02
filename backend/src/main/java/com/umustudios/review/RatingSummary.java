package com.umustudios.review;

/** Average rating and number of ratings. Average is null when nobody has rated yet. */
public record RatingSummary(Double average, Long count) {
}
