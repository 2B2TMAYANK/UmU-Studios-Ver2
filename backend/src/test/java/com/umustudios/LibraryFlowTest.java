package com.umustudios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Library, new-chapter notifications, author page and dashboard numbers. */
class LibraryFlowTest extends ApiTestBase {

    private void publish(String writer, String chapterId) throws Exception {
        assertEquals(200, call("POST", "/api/write/chapters/" + chapterId + "/publish", writer, null).statusCode());
    }

    @Test
    void libraryProgressAndNotifications() throws Exception {
        String writer = writerToken(), reader = readerToken(), other = readerToken();
        String story = newStory(writer);
        publish(writer, newChapter(writer, story, "One", "First text"));

        // library needs a login and starts empty
        assertEquals(401, call("GET", "/api/library", null, null).statusCode());
        assertEquals("[]", call("GET", "/api/library", reader, null).body());

        // adding twice is fine; a new story shows the red dot and opens at chapter 1
        assertEquals(204, call("PUT", "/api/library/" + story, reader, null).statusCode());
        assertEquals(204, call("PUT", "/api/library/" + story, reader, null).statusCode());
        assertEquals(404, call("PUT", "/api/library/999999", reader, null).statusCode());
        var list = call("GET", "/api/library", reader, null).body();
        assertTrue(list.contains("\"publishedChapters\":1") && list.contains("\"hasUpdate\":true")
                && list.contains("\"lastReadChapter\":0") && list.contains("\"continueNumber\":1"), list);

        // reading chapter 1 clears the dot; unknown chapters and strangers are rejected
        assertEquals(204, call("PUT", "/api/library/" + story + "/progress", reader, "{\"chapter\":1}").statusCode());
        assertEquals(404, call("PUT", "/api/library/" + story + "/progress", reader, "{\"chapter\":5}").statusCode());
        assertEquals(404, call("PUT", "/api/library/" + story + "/progress", other, "{\"chapter\":1}").statusCode());
        assertEquals(400, call("PUT", "/api/library/" + story + "/progress", reader, "{\"chapter\":0}").statusCode());
        list = call("GET", "/api/library", reader, null).body();
        assertTrue(list.contains("\"hasUpdate\":false") && list.contains("\"lastReadChapter\":1"), list);

        // a drafted chapter tells nobody; publishing it notifies the library readers, not the author
        String c2 = newChapter(writer, story, "Two", "Second text");
        assertTrue(call("GET", "/api/notifications", reader, null).body().contains("\"unread\":0"));
        publish(writer, c2);
        var inbox = call("GET", "/api/notifications", reader, null).body();
        assertTrue(inbox.contains("\"unread\":1") && inbox.contains("\"chapterNumber\":2") && inbox.contains("\"chapterTitle\":\"Two\""), inbox);
        assertTrue(call("GET", "/api/notifications", writer, null).body().contains("\"unread\":0"));
        assertTrue(call("GET", "/api/notifications", other, null).body().contains("\"unread\":0"));

        // the red dot is back and Continue opens the new chapter
        list = call("GET", "/api/library", reader, null).body();
        assertTrue(list.contains("\"hasUpdate\":true") && list.contains("\"continueNumber\":2"), list);

        // an unpublished chapter disappears from the inbox; publishing it again does not notify twice
        call("POST", "/api/write/chapters/" + c2 + "/unpublish", writer, null);
        assertTrue(call("GET", "/api/notifications", reader, null).body().contains("\"unread\":0"));
        publish(writer, c2);
        inbox = call("GET", "/api/notifications", reader, null).body();
        assertTrue(inbox.contains("\"unread\":1"), inbox);

        // marking read: only your own notifications
        String noteId = field(inbox, "id");
        assertEquals(404, call("POST", "/api/notifications/" + noteId + "/read", other, null).statusCode());
        assertEquals(204, call("POST", "/api/notifications/" + noteId + "/read", reader, null).statusCode());
        assertTrue(call("GET", "/api/notifications", reader, null).body().contains("\"unread\":0"));
        assertEquals(204, call("POST", "/api/notifications/read-all", reader, null).statusCode());

        // removing from the library
        assertEquals(204, call("DELETE", "/api/library/" + story, reader, null).statusCode());
        assertEquals("[]", call("GET", "/api/library", reader, null).body());
    }

    @Test
    void authorPageAndDashboardStats() throws Exception {
        String writer = writerToken(), reader = readerToken();
        String writerId = field(call("GET", "/api/auth/me", writer, null).body(), "id");
        String story = newStory(writer);
        publish(writer, newChapter(writer, story, "One", "First text"));
        newChapter(writer, story, "Draft", "Not yet");
        call("PUT", "/api/library/" + story, reader, null);
        call("GET", "/api/stories/" + story + "/chapters/1", null, null); // one view

        // the public Author page shows totals but never drafts
        var profile = call("GET", "/api/authors/" + writerId, null, null);
        assertEquals(200, profile.statusCode());
        assertTrue(profile.body().contains("\"stories\":1") && profile.body().contains("\"publishedChapters\":1")
                && profile.body().contains("\"views\":1") && profile.body().contains("\"inLibraries\":1"), profile.body());
        assertEquals(404, call("GET", "/api/authors/999999", null, null).statusCode());

        // the dashboard adds the per-story rows, drafts included, for writers only
        var stats = call("GET", "/api/write/stats", writer, null).body();
        assertTrue(stats.contains("\"draftChapters\":1") && stats.contains("\"publishedChapters\":1"), stats);
        assertEquals(403, call("GET", "/api/write/stats", reader, null).statusCode());
    }
}
