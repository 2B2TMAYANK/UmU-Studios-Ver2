package com.umustudios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Login, signup, genres and stories. */
class ApiFlowTest extends ApiTestBase {

    // ---------- tests ----------

    @Test
    void registerLoginAndMe() throws Exception {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String body = "{\"name\":\"Ann\",\"handle\":\"ann_" + id + "\",\"email\":\"" + id + "@test.local\",\"password\":\"secret123\"}";
        var created = call("POST", "/api/auth/register", null, body);
        assertEquals(201, created.statusCode());
        assertTrue(created.body().contains("\"role\":\"READER\""));
        assertFalse(created.body().contains("passwordHash"), "password hash must never be sent");

        assertEquals(409, call("POST", "/api/auth/register", null, body).statusCode(), "duplicate email");
        assertEquals(401, call("POST", "/api/auth/login", null,
                "{\"email\":\"" + id + "@test.local\",\"password\":\"wrongpass1\"}").statusCode());
        assertEquals(400, call("POST", "/api/auth/register", null,
                "{\"name\":\"X\",\"handle\":\"bad handle\",\"email\":\"x@test.local\",\"password\":\"secret123\"}").statusCode());

        var login = call("POST", "/api/auth/login", null, "{\"email\":\"" + id + "@test.local\",\"password\":\"secret123\"}");
        var me = call("GET", "/api/auth/me", field(login.body(), "token"), null);
        assertEquals(200, me.statusCode());
        assertTrue(me.body().contains("ann_" + id));
        assertEquals(401, call("GET", "/api/auth/me", null, null).statusCode());
    }

    @Test
    void onlyWritersCanCreateStories() throws Exception {
        long fantasy = genre("Fantasy");
        String json = storyJson("Nope", "ORIGINAL", null, fantasy);
        assertEquals(401, call("POST", "/api/stories", null, json).statusCode(), "no token");
        assertEquals(403, call("POST", "/api/stories", readerToken(), json).statusCode(), "reader");
        assertEquals(201, call("POST", "/api/stories", writerToken(), json).statusCode(), "writer");
    }

    @Test
    void writerStoryLifecycle() throws Exception {
        long fantasy = genre("Fantasy"), mystery = genre("Mystery");
        String owner = writerToken(), other = writerToken();

        var created = call("POST", "/api/stories", owner, storyJson("Lantern Ledger", "ORIGINAL", null, fantasy, mystery));
        assertEquals(201, created.statusCode());
        String id = field(created.body(), "id");
        assertTrue(created.body().contains("Mystery") && created.body().contains("Fantasy"));

        // public reading, with filters
        assertEquals(200, call("GET", "/api/stories/" + id, null, null).statusCode());
        assertTrue(call("GET", "/api/stories?genre=Mystery", null, null).body().contains("Lantern Ledger"));
        assertTrue(call("GET", "/api/stories?q=lantern&type=ORIGINAL", null, null).body().contains("Lantern Ledger"));
        assertFalse(call("GET", "/api/stories?type=FANFIC", null, null).body().contains("Lantern Ledger"));
        assertFalse(call("GET", "/api/stories?genre=Comedy", null, null).body().contains("Lantern Ledger"));
        assertTrue(call("GET", "/api/stories/mine", owner, null).body().contains("Lantern Ledger"));
        assertFalse(call("GET", "/api/stories/mine", other, null).body().contains("Lantern Ledger"));

        // only the owner can change it
        String edited = storyJson("Lantern Ledger 2", "FANFIC", "Some Fandom", fantasy);
        assertEquals(403, call("PUT", "/api/stories/" + id, other, edited).statusCode());
        var updated = call("PUT", "/api/stories/" + id, owner, edited);
        assertEquals(200, updated.statusCode());
        assertTrue(updated.body().contains("Lantern Ledger 2") && updated.body().contains("Some Fandom"));
        assertEquals(403, call("DELETE", "/api/stories/" + id, other, null).statusCode());
        assertEquals(204, call("DELETE", "/api/stories/" + id, owner, null).statusCode());
        assertEquals(404, call("GET", "/api/stories/" + id, null, null).statusCode());
    }

    @Test
    void storyValidation() throws Exception {
        long fantasy = genre("Fantasy");
        String writer = writerToken();
        assertEquals(400, call("POST", "/api/stories", writer, storyJson("Fic", "FANFIC", null, fantasy)).statusCode(), "fanfic needs fandom");
        assertEquals(400, call("POST", "/api/stories", writer, storyJson("", "ORIGINAL", null, fantasy)).statusCode(), "blank title");
        assertEquals(400, call("POST", "/api/stories", writer, storyJson("X", "ORIGINAL", null, 999999)).statusCode(), "unknown genre");
        assertEquals(400, call("POST", "/api/stories", writer, storyJson("X", "ORIGINAL", null)).statusCode(), "no genres");
        assertEquals(200, call("GET", "/api/genres", null, null).statusCode());
    }
}
