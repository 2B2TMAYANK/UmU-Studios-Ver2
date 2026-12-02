package com.umustudios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.umustudios.genre.Genre;
import com.umustudios.genre.GenreRepository;
import com.umustudios.user.Role;
import com.umustudios.user.User;
import com.umustudios.user.UserRepository;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

/** Shared helpers: start the app on a random port and call it over HTTP, the way the React app will. */
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class ApiTestBase {

    @LocalServerPort int port;
    @Autowired UserRepository users;
    @Autowired GenreRepository genres;
    @Autowired PasswordEncoder encoder;

    final HttpClient http = HttpClient.newHttpClient();

    HttpResponse<String> call(String method, String path, String token, String json) throws Exception {
        var b = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json");
        if (token != null) {
            b.header("Authorization", "Bearer " + token);
        }
        b.method(method, json == null ? BodyPublishers.noBody() : BodyPublishers.ofString(json));
        return http.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    /** The first value of a JSON field, found with a regex (enough for these tests). */
    String field(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\":\"?([^\",}]+)").matcher(json);
        assertTrue(m.find(), "missing " + name + " in " + json);
        return m.group(1);
    }

    /** A new writer, inserted straight into the database like the SQL file does. */
    String writerToken() throws Exception {
        String id = UUID.randomUUID().toString().substring(0, 8);
        users.save(new User("Writer " + id, "w_" + id, id + "@test.local", encoder.encode("secret123"), Role.WRITER));
        var r = call("POST", "/api/auth/login", null, "{\"email\":\"" + id + "@test.local\",\"password\":\"secret123\"}");
        assertEquals(200, r.statusCode());
        return field(r.body(), "token");
    }

    String readerToken() throws Exception {
        String id = UUID.randomUUID().toString().substring(0, 8);
        var r = call("POST", "/api/auth/register", null,
                "{\"name\":\"Reader\",\"handle\":\"r_" + id + "\",\"email\":\"" + id + "@test.local\",\"password\":\"secret123\"}");
        assertEquals(201, r.statusCode());
        return field(r.body(), "token");
    }

    long genre(String name) {
        return genres.findAll().stream().filter(g -> g.getName().equals(name)).findFirst()
                .orElseGet(() -> genres.save(new Genre(name))).getId();
    }

    String storyJson(String title, String type, String fandom, long... genreIds) {
        StringBuilder ids = new StringBuilder();
        for (long g : genreIds) {
            ids.append(ids.length() == 0 ? "" : ",").append(g);
        }
        return "{\"title\":\"" + title + "\",\"type\":\"" + type + "\",\"fandom\":" + (fandom == null ? "null" : "\"" + fandom + "\"")
                + ",\"synopsis\":\"A synopsis.\",\"genreIds\":[" + ids + "]}";
    }

    /** Creates a story as the given writer and returns its id. */
    String newStory(String writerToken) throws Exception {
        var r = call("POST", "/api/stories", writerToken, storyJson("Story " + UUID.randomUUID(), "ORIGINAL", null, genre("Fantasy")));
        assertEquals(201, r.statusCode());
        return field(r.body(), "id");
    }

    String chapterJson(String title, String body) {
        return "{\"title\":\"" + title + "\",\"body\":\"" + body + "\"}";
    }

    /** Creates a chapter as the writer and returns its id. */
    String newChapter(String writer, String storyId, String title, String body) throws Exception {
        var r = call("POST", "/api/write/stories/" + storyId + "/chapters", writer, chapterJson(title, body));
        assertEquals(201, r.statusCode());
        return field(r.body(), "id");
    }
}
