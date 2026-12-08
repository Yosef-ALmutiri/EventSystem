# Event Management System 🎟️

A desktop application for creating events and booking tickets, built with **Java Swing** and **SQLite**.
It has three user roles, each with its own dashboard.

## Features

### 👤 All users
- Sign up as an **Attendee** or an **Organizer**
- Log in with a username and password (passwords are stored as SHA-256 hashes)

### 🎫 Attendee
- Browse events that still have seats
- Book a ticket (one ticket per event, never more tickets than seats)
- View my tickets

### 📅 Organizer
- Create events with a title, location, date, category and capacity
- View my events and the seats left

### 🛠️ Admin
- Search, delete and switch the role of users (Organizer ⇄ Attendee)
- Reports:
  - Total registrations per event
  - Most attended categories
  - Capacity utilization (%)

## Database Design

```
users                 events                      tickets
─────────────         ────────────────────        ─────────────────
id (PK)          ┌──► id (PK)               ┌──── id (PK)
username (UNIQUE)│    title                 │     user_id  (FK → users)
password (hash)  │    location              │     event_id (FK → events)
role             │    date_time             │     status
       ▲         │    category              │
       │         │    capacity (seats left) │
       └─────────┼─── organizer_id (FK)     │
                 └──────────────────────────┘
```

The database file `events.db` is created automatically the first time the app runs.

## Project Structure

| File | Description |
| :--- | :--- |
| `Main.java` | Entry point: creates the database, then opens the login window |
| `DatabaseHelper.java` | Database connection, table creation, password hashing, default admin |
| `LoginFrame.java` | Login window |
| `RegisterFrame.java` | Sign-up window |
| `AdminDashboard.java` | User management and reports |
| `OrganizerDashboard.java` | Create and list events |
| `AttendeeDashboard.java` | Browse events, book tickets, view my tickets |
| `User.java` | User model |
| `lib/sqlite-jdbc-3.51.1.0.jar` | SQLite JDBC driver |

## How to Run
Requires **Java 17** or later.

**macOS / Linux**
```bash
javac -cp lib/sqlite-jdbc-3.51.1.0.jar -d bin *.java
java -cp "bin:lib/sqlite-jdbc-3.51.1.0.jar" Main
```

**Windows**
```bash
javac -cp lib\sqlite-jdbc-3.51.1.0.jar -d bin *.java
java -cp "bin;lib\sqlite-jdbc-3.51.1.0.jar" Main
```

Or open the folder in **VS Code** with the Java Extension Pack and run `Main.java`.

### Default Admin Account
| Username | Password |
| :--- | :--- |
| `admin` | `1234` |

> ⚠️ This is a demo account for testing. Change the password in `DatabaseHelper.java` before using the app for anything real.

## Tools
Java · Swing · SQLite · JDBC

## Author
**Yosef Almutiri** — [GitHub](https://github.com/Yosef-ALmutiri)
