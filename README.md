# UmU Studios

A story-publishing platform for original novels and fan fiction. Writers create stories and publish chapters; readers browse, read, rate, review, comment and keep a library, and get an alert when a story they follow gets a new chapter.

Minor project, BCA. Built with **Spring Boot**, **MySQL** and plain **HTML / CSS / JavaScript**.

## Features

- **Readers:** sign up, browse and search by type or genre, read chapters (adjustable text size), rate 1 to 5 stars with a short review (100 words max), comment under chapters, keep a library with reading progress, and get a red dot and an inbox alert when a new chapter is published.
- **Writers:** create and edit stories (original or fan fiction, with genres), write chapters as drafts, publish or unpublish them, see a dashboard with views, chapters and how many libraries each story is in, and leave an author's note on their own story.
- **Everyone:** public author pages, dark and light theme.
- **Security:** passwords are stored as BCrypt hashes, login uses JWT tokens, and only a story's owner can change it.

## Tech stack

| Part | Technology |
|---|---|
| Frontend | HTML, CSS, JavaScript (no framework), served by Spring Boot |
| Backend | Java 21, Spring Boot 4, Spring Security (JWT), Spring Data JPA / Hibernate |
| Database | MySQL (XAMPP) |
| Tests | JUnit with an in-memory H2 database, 9 automated tests |

## Where is what

```
umu-studios-v2/
  database/                       SQL files: 01_schema.sql, then 02_sample_data.sql
  backend/
    src/main/java/com/umustudios/ BACKEND: controllers, services, repositories, security
    src/main/resources/static/    FRONTEND: all pages, app.js, style.css, assets/avatar.jpg
    src/main/resources/application.properties   database login, token secret
    src/test/                     automated tests
```

The frontend is not a separate app. Its files are in `backend/src/main/resources/static`, and Spring Boot serves them together with the API, so one command starts everything.

## Run it

1. Open XAMPP and start **MySQL**.
2. In phpMyAdmin, import `database/01_schema.sql`, then `database/02_sample_data.sql` (only once; the first file erases the database).
3. In PowerShell:
   ```
   cd umu-studios-v2\backend
   .\mvnw.cmd spring-boot:run
   ```
4. Wait for `Started UmuStudiosApplication`, then open **http://localhost:8080** in the browser.
5. Stop it with Ctrl+C, then `y`.

Demo logins created by the sample data (for local use only): writer `mayank@umu.local` / `umu12345`, reader `reader@umu.local` / `reader12345`.

Run the automatic tests (no MySQL needed): `.\mvnw.cmd test`

## Website pages (backend/src/main/resources/static)

| File | Page |
|---|---|
| `index.html` | Home |
| `browse.html` | Search, type and genre filters |
| `book.html?id=` | Story page: chapters, rating, reviews, add to library |
| `reader.html?id=&n=` | Chapter reader and comments |
| `library.html` | My library with the red dot |
| `profile.html` | Profile and inbox |
| `author.html?id=` | Public author page |
| `login.html` | Sign in and create account |
| `write.html` | Writer dashboard |
| `newstory.html` | Create or edit a story |
| `editor.html` | Write, publish or unpublish a chapter |
| `app.js`, `style.css` | Shared code (API calls, header, theme) and styles |

The landing picture is `static/assets/avatar.jpg`. Replace that file to change it.

## API so far

| Method and path | Who | Does |
|---|---|---|
| POST `/api/auth/register` | anyone | Sign up as a reader, returns a token |
| POST `/api/auth/login` | anyone | Returns a token |
| GET `/api/auth/me` | logged in | Current user |
| GET `/api/genres` | anyone | Genre list |
| GET `/api/stories` | anyone | Story list. Optional `?type=ORIGINAL`, `genre=`, `q=`, `authorId=` |
| GET `/api/stories/{id}` | anyone | One story |
| GET `/api/stories/mine` | writer | Your stories |
| POST `/api/stories` | writer | Create a story |
| PUT `/api/stories/{id}` | writer, owner | Edit a story |
| DELETE `/api/stories/{id}` | writer, owner | Delete a story |
| GET `/api/stories/{id}/chapters` | anyone | Published chapters (no text) |
| GET `/api/stories/{id}/chapters/{number}` | anyone | Read a chapter. Counts one view. |
| GET `/api/write/chapters?status=DRAFT` or `PUBLISHED` | writer | Dashboard tabs |
| POST `/api/write/stories/{id}/chapters` | writer, owner | New chapter (starts as a draft) |
| GET, PUT, DELETE `/api/write/chapters/{id}` | writer, owner | Open, edit or delete a chapter |
| POST `/api/write/chapters/{id}/publish` or `/unpublish` | writer, owner | Publish or hide a chapter |
| GET `/api/stories/{id}/reviews` | anyone | Average, count, reviews (author's note first) |
| PUT `/api/stories/{id}/reviews/mine` | logged in | Rate and review (replaces your old one). Max 100 words. |
| DELETE `/api/stories/{id}/reviews/mine` | logged in | Delete your review |
| GET `/api/chapters/{id}/comments` | anyone | Comments under a published chapter |
| POST `/api/chapters/{id}/comments` | logged in | Comment |
| DELETE `/api/comments/{id}` | the commenter or the story's author | Delete a comment |
| GET `/api/library` | logged in | My library: progress, red dot (`hasUpdate`), chapter to continue |
| PUT, DELETE `/api/library/{storyId}` | logged in | Add or remove a story |
| PUT `/api/library/{storyId}/progress` | logged in | Body `{"chapter": 3}`. Call when a chapter is opened. |
| GET `/api/notifications` | logged in | Inbox: `unread` count and the newest 50 |
| POST `/api/notifications/{id}/read` or `/read-all` | logged in | Mark read |
| GET `/api/authors/{id}` | anyone | Author page header and totals |
| GET `/api/write/stats` | writer | Dashboard totals and one row per story |

Send the token as the header `Authorization: Bearer <token>`.
Errors always look like `{"error": "message"}`.

## Settings

`backend/src/main/resources/application.properties` holds the database login, the token secret and the allowed frontend address.

## Known limits

- Cover images are a link, not an upload.
- Profile bio and avatar cannot be edited yet.
- Signing up creates a reader account; writer accounts are created by the site owner.
- Runs locally. Hosting needs a Java host and a cloud MySQL database.
