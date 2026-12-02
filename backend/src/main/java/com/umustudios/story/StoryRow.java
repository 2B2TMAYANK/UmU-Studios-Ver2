package com.umustudios.story;

/** Query projection: the few story fields the statistics need. */
public interface StoryRow {
    Long getId();
    String getTitle();
    long getViews();
}
