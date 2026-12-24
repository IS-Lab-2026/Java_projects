# AI Note Summarizer

A Java Swing desktop application that lets users register, log in, write and save notes locally with SQLite, and generate bullet-point summaries using Google's Gemini API.

## Features

- **User Authentication** — Register and sign in with salted password hashing (`PBKDF2WithHmacSHA256`).
- **Note Management** — Create, select, edit, and delete saved notes tied to your account.
- **AI Summarization** — Summarizes notes into simple English bullet points using the Gemini API (`ai api`).
- **Local Persistence** — Stores users and notes in a SQLite database created automatically on startup at `~/.ainotesummarizer/ainotes.db`.
- **Responsive UI** — Uses `SwingWorker` for background authentication and API calls so the interface stays responsive.

## Requirements

- **JDK 17** or newer
- **Apache NetBeans** (or any IDE with Maven support)
- A **Google Gemini API key**
- Internet access (required when generating summaries)

## Dependencies

Managed automatically by Maven in `pom.xml`:

- `com.google.genai:google-genai:2.10.0` — Google Gemini Java SDK
- `org.xerial:sqlite-jdbc:3.55.0.0` — SQLite JDBC driver

## Project Structure (MVC)

The project follows the **Model-View-Controller (MVC)** pattern with a `service` package for the external Gemini API integration:

```text
AINoteSummarizer/
├── pom.xml                           # Maven configuration and dependencies
├── README.md                         # Project documentation
└── src/main/java/com/notes/
    ├── Main.java                     # Application entry point
    ├── model/                        # Data entities and SQLite access
    │   ├── DatabaseManager.java      # SQLite connection and schema setup
    │   ├── Note.java                 # Note entity
    │   ├── NoteDao.java              # CRUD operations for notes
    │   ├── User.java                 # User entity
    │   └── UserDao.java              # Registration and login queries
    ├── view/                         # Swing GUI (no DB or API logic)
    │   ├── LoginFrame.java           # Login / registration window
    │   └── MainFrame.java            # Saved notes list, editor, and summary view
    ├── controller/                   # Coordinates views, models, and services
    │   ├── AuthController.java       # Handles login, registration, and logout
    │   └── NoteController.java       # Handles note selection, delete, and summarize
    └── service/                      # External API integration
        └── GeminiService.java        # Communicates with the Gemini API
```

## API Key Configuration

Before running the summarization feature, configure a Gemini API key using either method:

1. **Environment variable (recommended):** Set `GEMINI_API_KEY` on your system.
2. **In code:** Update `API_KEY` in `src/main/java/com/notes/service/GeminiService.java`.

> Avoid committing or sharing a real API key publicly. Replace it with `PASTE_YOUR_API_KEY_HERE` before pushing to a repository.

## How to Run in NetBeans

1. Open **Apache NetBeans**.
2. Go to **File → Open Project...** and select the `AINoteSummarizer` folder.
3. Wait for NetBeans to resolve and download Maven dependencies (first run requires internet).
4. Make sure your Gemini API key is configured (see above).
5. Click **Run Project** (executes `com.notes.Main`).

NetBeans will automatically generate the `target/` build directory when compiling and running.

## Database

On first launch, `DatabaseManager` creates `~/.ainotesummarizer/ainotes.db` with two tables:

- `users` (`id`, `username`, `password_hash`, `created_at`)
- `notes` (`id`, `user_id`, `title`, `content`, `summary`, `created_at`)

Each note references its owner via `user_id` with `ON DELETE CASCADE`.

## Usage

1. Enter a username (at least 3 characters) and password (at least 4 characters), then click **Register** (or **Login** if you already have an account).
2. Type or paste your notes in the **Your Notes** panel.
3. Click **Summarize & Save** to generate a summary and save the note to your list.
4. Click any entry in **Saved Notes** to view/update it, **New Note** / **Clear** to start fresh, **Delete Selected** to remove a note, or **Logout** to switch accounts.
