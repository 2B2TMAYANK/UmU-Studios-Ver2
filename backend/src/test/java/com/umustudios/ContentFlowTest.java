package com.umustudios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Chapters, reviews and comments. */
class ContentFlowTest extends ApiTestBase {

    @Test
    void chapterLifecycle() throws Exception {
        String writer = writerToken(), other = writerToken();
        String story = newStory(writer);

        // a new chapter is a draft, numbered 1, and invisible to readers
        var created = call("POST", "/api/write/stories/" + story + "/chapters", writer, chapterJson("One", "First text"));
        assertEquals(201, created.statusCode());
        assertTrue(created.body().contains("\"status\":\"DRAFT\"") && created.body().contains("\"number\":1"));
        String c1 = field(created.body(), "id");
        assertFalse(call("GET", "/api/stories/" + story + "/chapters", null, null).body().contains("One"));
        assertEquals(404, call("GET", "/api/stories/" + story + "/chapters/1", null, null).statusCode());
        assertTrue(call("GET", "/api/write/chapters?status=DRAFT", writer, null).body().contains("One"));
        assertFalse(call("GET", "/api/write/chapters?status=PUBLISHED", writer, null).body().contains("One"));

        // only the owner can touch it, and readers cannot use /api/write at all
        assertEquals(403, call("PUT", "/api/write/chapters/" + c1, other, chapterJson("Hack", "x")).statusCode());
        assertEquals(403, call("GET", "/api/write/chapters?status=DRAFT", readerToken(), null).statusCode());
        assertEquals(401, call("GET", "/api/write/chapters?status=DRAFT", null, null).statusCode());

        // publish, then readers can see and read it
        assertEquals(200, call("PUT", "/api/write/chapters/" + c1, writer, chapterJson("One edited", "First text")).statusCode());
        var published = call("POST", "/api/write/chapters/" + c1 + "/publish", writer, null);
        assertEquals(200, published.statusCode());
        assertTrue(published.body().contains("\"status\":\"PUBLISHED\""));
        assertTrue(call("GET", "/api/stories/" + story + "/chapters", null, null).body().contains("One edited"));

        String c2 = newChapter(writer, story, "Two", "Second text");
        assertTrue(call("POST", "/api/write/chapters/" + c2 + "/publish", writer, null).body().contains("\"number\":2"));
        var read1 = call("GET", "/api/stories/" + story + "/chapters/1", null, null);
        assertEquals(200, read1.statusCode());
        assertTrue(read1.body().contains("First text") && read1.body().contains("\"nextNumber\":2") && read1.body().contains("\"previousNumber\":null"));
        assertTrue(call("GET", "/api/stories/" + story + "/chapters/2", null, null).body().contains("\"previousNumber\":1"));

        // each opened chapter counts as a view of the story
        assertEquals("2", field(call("GET", "/api/stories/" + story, null, null).body(), "views"));

        // an empty chapter cannot be published
        String c3 = newChapter(writer, story, "Three", "");
        assertEquals(400, call("POST", "/api/write/chapters/" + c3 + "/publish", writer, null).statusCode());

        // unpublish hides it again, delete removes it
        assertEquals(200, call("POST", "/api/write/chapters/" + c2 + "/unpublish", writer, null).statusCode());
        assertEquals(404, call("GET", "/api/stories/" + story + "/chapters/2", null, null).statusCode());
        assertEquals(403, call("DELETE", "/api/write/chapters/" + c2, other, null).statusCode());
        assertEquals(204, call("DELETE", "/api/write/chapters/" + c2, writer, null).statusCode());
        assertEquals(404, call("GET", "/api/write/chapters/" + c2, writer, null).statusCode());
    }

    @Test
    void reviews() throws Exception {
        String writer = writerToken(), r1 = readerToken(), r2 = readerToken();
        String story = newStory(writer);
        String path = "/api/stories/" + story + "/reviews";

        assertTrue(call("GET", path, null, null).body().contains("\"count\":0"));
        assertEquals(401, call("PUT", path + "/mine", null, "{\"rating\":4}").statusCode());
        assertEquals(400, call("PUT", path + "/mine", r1, "{\"text\":\"no stars\"}").statusCode(), "reader needs a rating");
        assertEquals(400, call("PUT", path + "/mine", r1, "{\"rating\":9}").statusCode());
        assertEquals(400, call("PUT", path + "/mine", r1, "{\"rating\":4,\"text\":\"" + "word ".repeat(101) + "\"}").statusCode(), "over 100 words");

        assertEquals(200, call("PUT", path + "/mine", r1, "{\"rating\":4,\"text\":\"Good\"}").statusCode());
        assertTrue(call("GET", path, null, null).body().contains("\"average\":4.0"));
        // writing again replaces the review instead of adding a second one
        call("PUT", path + "/mine", r1, "{\"rating\":2}");
        var one = call("GET", path, null, null).body();
        assertTrue(one.contains("\"count\":1") && one.contains("\"average\":2.0"));
        call("PUT", path + "/mine", r2, "{\"rating\":5}");
        assertTrue(call("GET", path, null, null).body().contains("\"average\":3.5"));

        // the author leaves a note without stars: pinned first, not part of the average
        assertEquals(400, call("PUT", path + "/mine", writer, "{\"rating\":5,\"text\":\"mine\"}").statusCode());
        assertEquals(400, call("PUT", path + "/mine", writer, "{}").statusCode());
        assertEquals(200, call("PUT", path + "/mine", writer, "{\"text\":\"Thanks for reading\"}").statusCode());
        var all = call("GET", path, null, null).body();
        assertTrue(all.contains("\"average\":3.5") && all.contains("\"count\":2"));
        assertTrue(all.indexOf("Thanks for reading") < all.indexOf("\"rating\":2"), "author note first");
        assertTrue(all.contains("\"byAuthor\":true"));

        assertEquals(204, call("DELETE", path + "/mine", r1, null).statusCode());
        assertEquals(404, call("DELETE", path + "/mine", r1, null).statusCode());
        assertTrue(call("GET", path, null, null).body().contains("\"average\":5.0"));
    }

    @Test
    void comments() throws Exception {
        String writer = writerToken(), r1 = readerToken(), r2 = readerToken();
        String story = newStory(writer);
        String draft = newChapter(writer, story, "Draft", "text");
        String live = newChapter(writer, story, "Live", "text");
        call("POST", "/api/write/chapters/" + live + "/publish", writer, null);

        // comments only exist under published chapters
        assertEquals(404, call("GET", "/api/chapters/" + draft + "/comments", null, null).statusCode());
        assertEquals(404, call("POST", "/api/chapters/" + draft + "/comments", r1, "{\"body\":\"hi\"}").statusCode());

        assertEquals(401, call("POST", "/api/chapters/" + live + "/comments", null, "{\"body\":\"hi\"}").statusCode());
        assertEquals(400, call("POST", "/api/chapters/" + live + "/comments", r1, "{\"body\":\"  \"}").statusCode());
        var posted = call("POST", "/api/chapters/" + live + "/comments", r1, "{\"body\":\"Great chapter\"}");
        assertEquals(201, posted.statusCode());
        String id = field(posted.body(), "id");
        assertTrue(call("GET", "/api/chapters/" + live + "/comments", null, null).body().contains("Great chapter"));

        assertEquals(403, call("DELETE", "/api/comments/" + id, r2, null).statusCode(), "another reader");
        assertEquals(204, call("DELETE", "/api/comments/" + id, r1, null).statusCode(), "its writer");

        String again = field(call("POST", "/api/chapters/" + live + "/comments", r1, "{\"body\":\"Another\"}").body(), "id");
        assertEquals(204, call("DELETE", "/api/comments/" + again, writer, null).statusCode(), "the story's author");
        assertFalse(call("GET", "/api/chapters/" + live + "/comments", null, null).body().contains("Another"));
    }
}
