# Student Life Organizer

**Student Life Organizer** is a Java-based application designed to help university students organize their academic life in one place.

## Features

- **Dashboard:** View task statistics, academic events, and overall progress.
- **Task Management:** Add, edit, delete, and update task status.
- **Academic Events Management:** Organize academic events and deadlines.
- **Lecture Schedule:** Manage weekly lectures, including days, times, instructors, and rooms.
- **Progress Charts:** Visualize completed and pending tasks.

## Technologies Used

- Java
- HTML
- CSS
- JavaScript
- Java HTTP Server
- File-based Data Storage

## Project Structure

```text
Student-Life-Organizer/
├── src/
│   ├── model/
│   ├── manager/
│   └── server/
├── web/
├── data/
├── .gitignore
└── README.md
```

## How to Run

1. Open the project folder in Visual Studio Code.
2. Open the terminal in the project root.
3. Compile the Java source files:

```bash
javac -d out src/model/*.java src/manager/*.java src/server/*.java
```

4. Start the server:

```bash
java -cp out server.StudentLifeServer
```

5. Open your browser and visit:

```text
http://localhost:8080
```

## Development Model

The project follows the **Incremental Process Model**, where the application is developed and improved through successive increments.

---

**Student Life Organizer — Stay organized, stay focused.**