
package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import model.Task;
import model.AcademicEvent;
import manager.AcademicEventManager;
import manager.DashboardManager;
import manager.TaskManager;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import model.Lecture;
import manager.LectureManager;


public class StudentLifeServer {

    private static final TaskManager taskManager = new TaskManager();
    private static final AcademicEventManager eventManager = new AcademicEventManager();
    private static final DashboardManager dashboardManager = new DashboardManager(taskManager, eventManager);
    private static final LectureManager lectureManager = new LectureManager();

    private static final Path DATA_FOLDER = Path.of("data");
    private static final Path TASKS_FILE = DATA_FOLDER.resolve("tasks.txt");
    private static final Path EVENTS_FILE = DATA_FOLDER.resolve("events.txt");
    private static final Path LECTURES_FILE = DATA_FOLDER.resolve("lectures.txt");

    private static int nextTaskId = 1;
    private static int nextEventId = 1;
    private static int nextLectureId = 1;

    public static void main(String[] args) throws IOException {

        loadTasks();
        loadEvents();
        loadLectures();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Task endpoints
        server.createContext("/api/tasks/status", StudentLifeServer::handleTaskStatus);
        server.createContext("/api/tasks/delete", StudentLifeServer::handleTaskDelete);
        server.createContext("/api/tasks/update", StudentLifeServer::handleTaskUpdate);
        server.createContext("/api/tasks", StudentLifeServer::handleTasks);

        // Academic event endpoints
        server.createContext("/api/events/delete", StudentLifeServer::handleEventDelete);
        server.createContext("/api/events/update", StudentLifeServer::handleEventUpdate);
        server.createContext("/api/events", StudentLifeServer::handleEvents);

        // Lecture endpoints
        server.createContext("/api/lectures/delete", StudentLifeServer::handleLectureDelete);
        server.createContext("/api/lectures/update", StudentLifeServer::handleLectureUpdate);
        server.createContext("/api/lectures", StudentLifeServer::handleLectures);

        // Dashboard endpoint
        server.createContext("/api/dashboard", StudentLifeServer::handleDashboard);

        // Frontend files
        server.createContext("/", StudentLifeServer::handleFiles);

        server.start();

        System.out.println("Student Life Organizer is running!");
        System.out.println("Open: http://localhost:8080");
    }

    // -------------------- TASK STORAGE --------------------

    // Load saved tasks
    private static void loadTasks() throws IOException {

        Files.createDirectories(DATA_FOLDER);

        if (!Files.exists(TASKS_FILE)) {
            return;
        }

        int maxId = 0;

        for (String line : Files.readAllLines(TASKS_FILE)) {

            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.split("\\t", -1);

            if (parts.length != 5) {
                continue;
            }

            try {
                int id = Integer.parseInt(parts[0]);
                String title = decode(parts[1]);
                String description = decode(parts[2]);
                String dueDate = decode(parts[3]);
                boolean completed = Boolean.parseBoolean(parts[4]);

                Task task = new Task(id, title, description, dueDate);
                task.setCompleted(completed);
                taskManager.addTask(task);

                if (id > maxId) {
                    maxId = id;
                }

            } catch (Exception e) {
                System.out.println("Could not load one task.");
            }
        }

        nextTaskId = maxId + 1;
    }

    // Save tasks
    private static void saveTasks() throws IOException {

        Files.createDirectories(DATA_FOLDER);
        StringBuilder content = new StringBuilder();

        for (Task task : taskManager.getAllTasks()) {
            content.append(task.getId()).append("\t")
                    .append(encode(task.getTitle())).append("\t")
                    .append(encode(task.getDescription())).append("\t")
                    .append(encode(task.getDueDate())).append("\t")
                    .append(task.isCompleted()).append("\n");
        }

        Files.writeString(TASKS_FILE, content.toString());
    }

    // -------------------- ACADEMIC EVENT STORAGE --------------------

    // Load saved academic events
    private static void loadEvents() throws IOException {

        Files.createDirectories(DATA_FOLDER);

        if (!Files.exists(EVENTS_FILE)) {
            return;
        }

        int maxId = 0;

        for (String line : Files.readAllLines(EVENTS_FILE)) {

            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.split("\\t", -1);

            if (parts.length != 6) {
                continue;
            }

            try {
                int id = Integer.parseInt(parts[0]);
                String title = decode(parts[1]);
                String type = decode(parts[2]);
                String date = decode(parts[3]);
                String time = decode(parts[4]);
                String description = decode(parts[5]);

                AcademicEvent event = new AcademicEvent(
                        id, title, type, date, time, description);
                eventManager.addEvent(event);

                if (id > maxId) {
                    maxId = id;
                }

            } catch (Exception e) {
                System.out.println("Could not load one academic event.");
            }
        }

        nextEventId = maxId + 1;
    }

    // Save academic events
    private static void saveEvents() throws IOException {

        Files.createDirectories(DATA_FOLDER);
        StringBuilder content = new StringBuilder();

        for (AcademicEvent event : eventManager.getAllEvents()) {
            content.append(event.getId()).append("\t")
                    .append(encode(event.getTitle())).append("\t")
                    .append(encode(event.getType())).append("\t")
                    .append(encode(event.getDate())).append("\t")
                    .append(encode(event.getTime())).append("\t")
                    .append(encode(event.getDescription())).append("\n");
        }

        Files.writeString(EVENTS_FILE, content.toString());
    }

    // -------------------- LECTURE STORAGE --------------------

    // Load saved lectures
    private static void loadLectures() throws IOException {

        Files.createDirectories(DATA_FOLDER);

        if (!Files.exists(LECTURES_FILE)) {
            return;
        }

        int maxId = 0;

        for (String line : Files.readAllLines(LECTURES_FILE)) {

            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.split("\\t", -1);

            if (parts.length != 7) {
                continue;
            }

            try {
                int id = Integer.parseInt(parts[0]);
                String courseName = decode(parts[1]);
                String day = decode(parts[2]);
                String startTime = decode(parts[3]);
                String endTime = decode(parts[4]);
                String instructor = decode(parts[5]);
                String room = decode(parts[6]);

                Lecture lecture = new Lecture(
                        id, courseName, day, startTime,
                        endTime, instructor, room);

                lectureManager.addLecture(lecture);

                if (id > maxId) {
                    maxId = id;
                }

            } catch (Exception e) {
                System.out.println("Could not load one lecture.");
            }
        }

        nextLectureId = maxId + 1;
    }

    // Save lectures
    private static void saveLectures() throws IOException {

        Files.createDirectories(DATA_FOLDER);
        StringBuilder content = new StringBuilder();

        for (Lecture lecture : lectureManager.getAllLectures()) {

            content.append(lecture.getId()).append("\t")
                    .append(encode(lecture.getCourseName())).append("\t")
                    .append(encode(lecture.getDay())).append("\t")
                    .append(encode(lecture.getStartTime())).append("\t")
                    .append(encode(lecture.getEndTime())).append("\t")
                    .append(encode(lecture.getInstructor())).append("\t")
                    .append(encode(lecture.getRoom())).append("\n");
        }

        Files.writeString(LECTURES_FILE, content.toString());
    }


    // -------------------- COMMON HELPERS --------------------

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    // Read form data sent by the frontend
    private static Map<String, String> readForm(HttpExchange exchange)
            throws IOException {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

        return parseForm(body);
    }

    private static Map<String, String> parseForm(String body) {

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                data.put(key, value);
            }
        }

        return data;
    }

    // Escape special characters for JSON
    private static String escape(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    // -------------------- TASK API --------------------

    // Get all tasks or add a task
    private static void handleTasks(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();

        if (method.equals("GET")) {

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            for (Task task : taskManager.getAllTasks()) {
                if (!first) {
                    json.append(",");
                }

                json.append("{")
                        .append("\"id\":").append(task.getId()).append(",")
                        .append("\"title\":\"").append(escape(task.getTitle())).append("\",")
                        .append("\"description\":\"").append(escape(task.getDescription())).append("\",")
                        .append("\"dueDate\":\"").append(escape(task.getDueDate())).append("\",")
                        .append("\"completed\":").append(task.isCompleted())
                        .append("}");

                first = false;
            }

            json.append("]");
            sendResponse(exchange, 200, json.toString(),
                    "application/json; charset=UTF-8");

        } else if (method.equals("POST")) {

            Map<String, String> data = readForm(exchange);
            String title = data.get("title");
            String description = data.getOrDefault("description", "");
            String dueDate = data.get("dueDate");

            if (title == null || title.isBlank()
                    || dueDate == null || dueDate.isBlank()) {
                sendResponse(exchange, 400,
                        "{\"error\":\"Title and due date are required\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            Task task = new Task(nextTaskId++, title, description, dueDate);
            taskManager.addTask(task);
            saveTasks();

            sendResponse(exchange, 201,
                    "{\"message\":\"Task added successfully\"}",
                    "application/json; charset=UTF-8");

        } else {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
        }
    }

    // Update task information
    private static void handleTaskUpdate(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
            return;
        }

        Map<String, String> data = readForm(exchange);

        try {
            int taskId = Integer.parseInt(data.get("taskId"));
            String title = data.get("title");
            String description = data.getOrDefault("description", "");
            String dueDate = data.get("dueDate");

            if (title == null || title.isBlank()
                    || dueDate == null || dueDate.isBlank()) {
                sendResponse(exchange, 400,
                        "{\"error\":\"Title and due date are required\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            Task task = taskManager.findTaskById(taskId);
            if (task == null) {
                sendResponse(exchange, 404,
                        "{\"error\":\"Task not found\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            taskManager.updateTask(taskId, title, description, dueDate);
            saveTasks();

            sendResponse(exchange, 200,
                    "{\"message\":\"Task updated successfully\"}",
                    "application/json; charset=UTF-8");

        } catch (NumberFormatException | NullPointerException e) {
            sendResponse(exchange, 400,
                    "{\"error\":\"Invalid task ID\"}",
                    "application/json; charset=UTF-8");
        }
    }

    // Update task completion status
    private static void handleTaskStatus(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
            return;
        }

        Map<String, String> data = readForm(exchange);

        try {
            int taskId = Integer.parseInt(data.get("taskId"));
            String completedValue = data.get("completed");

            if (!"true".equals(completedValue) && !"false".equals(completedValue)) {
                throw new IllegalArgumentException();
            }

            Task task = taskManager.findTaskById(taskId);
            if (task == null) {
                sendResponse(exchange, 404,
                        "{\"error\":\"Task not found\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            taskManager.updateTaskStatus(taskId, Boolean.parseBoolean(completedValue));
            saveTasks();

            sendResponse(exchange, 200,
                    "{\"message\":\"Task status updated\"}",
                    "application/json; charset=UTF-8");

        } catch (Exception e) {
            sendResponse(exchange, 400,
                    "{\"error\":\"Invalid task data\"}",
                    "application/json; charset=UTF-8");
        }
    }

    // Delete a task
    private static void handleTaskDelete(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
            return;
        }

        Map<String, String> data = readForm(exchange);

        try {
            int taskId = Integer.parseInt(data.get("taskId"));
            Task task = taskManager.findTaskById(taskId);

            if (task == null) {
                sendResponse(exchange, 404,
                        "{\"error\":\"Task not found\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            taskManager.deleteTask(taskId);
            saveTasks();

            sendResponse(exchange, 200,
                    "{\"message\":\"Task deleted successfully\"}",
                    "application/json; charset=UTF-8");

        } catch (Exception e) {
            sendResponse(exchange, 400,
                    "{\"error\":\"Invalid task ID\"}",
                    "application/json; charset=UTF-8");
        }
    }

    // -------------------- ACADEMIC EVENT API --------------------

    // Get all academic events or add an event
    private static void handleEvents(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();

        if (method.equals("GET")) {

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            for (AcademicEvent event : eventManager.getAllEvents()) {
                if (!first) {
                    json.append(",");
                }

                json.append("{")
                        .append("\"id\":").append(event.getId()).append(",")
                        .append("\"title\":\"").append(escape(event.getTitle())).append("\",")
                        .append("\"type\":\"").append(escape(event.getType())).append("\",")
                        .append("\"date\":\"").append(escape(event.getDate())).append("\",")
                        .append("\"time\":\"").append(escape(event.getTime())).append("\",")
                        .append("\"description\":\"").append(escape(event.getDescription()))
                        .append("\"}");

                first = false;
            }

            json.append("]");
            sendResponse(exchange, 200, json.toString(),
                    "application/json; charset=UTF-8");

        } else if (method.equals("POST")) {

            Map<String, String> data = readForm(exchange);
            String title = data.get("title");
            String type = data.get("type");
            String date = data.get("date");
            String time = data.getOrDefault("time", "");
            String description = data.getOrDefault("description", "");

            if (title == null || title.isBlank()
                    || type == null || type.isBlank()
                    || date == null || date.isBlank()) {
                sendResponse(exchange, 400,
                        "{\"error\":\"Title, type and date are required\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            AcademicEvent event = new AcademicEvent(
                    nextEventId++, title, type, date, time, description);
            eventManager.addEvent(event);
            saveEvents();

            sendResponse(exchange, 201,
                    "{\"message\":\"Academic event added successfully\"}",
                    "application/json; charset=UTF-8");

        } else {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
        }
    }

    // Update an academic event
    private static void handleEventUpdate(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
            return;
        }

        Map<String, String> data = readForm(exchange);

        try {
            int eventId = Integer.parseInt(data.get("eventId"));
            String title = data.get("title");
            String type = data.get("type");
            String date = data.get("date");
            String time = data.getOrDefault("time", "");
            String description = data.getOrDefault("description", "");

            if (title == null || title.isBlank()
                    || type == null || type.isBlank()
                    || date == null || date.isBlank()) {
                sendResponse(exchange, 400,
                        "{\"error\":\"Title, type and date are required\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            AcademicEvent event = eventManager.findEventById(eventId);
            if (event == null) {
                sendResponse(exchange, 404,
                        "{\"error\":\"Academic event not found\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            eventManager.updateEvent(eventId, title, type, date, time, description);
            saveEvents();

            sendResponse(exchange, 200,
                    "{\"message\":\"Academic event updated successfully\"}",
                    "application/json; charset=UTF-8");

        } catch (NumberFormatException | NullPointerException e) {
            sendResponse(exchange, 400,
                    "{\"error\":\"Invalid academic event ID\"}",
                    "application/json; charset=UTF-8");
        }
    }

    // Delete an academic event
    private static void handleEventDelete(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
            return;
        }

        Map<String, String> data = readForm(exchange);

        try {
            int eventId = Integer.parseInt(data.get("eventId"));
            AcademicEvent event = eventManager.findEventById(eventId);

            if (event == null) {
                sendResponse(exchange, 404,
                        "{\"error\":\"Academic event not found\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            eventManager.deleteEvent(eventId);
            saveEvents();

            sendResponse(exchange, 200,
                    "{\"message\":\"Academic event deleted successfully\"}",
                    "application/json; charset=UTF-8");

        } catch (Exception e) {
            sendResponse(exchange, 400,
                    "{\"error\":\"Invalid academic event ID\"}",
                    "application/json; charset=UTF-8");
        }
    }

    // -------------------- LECTURE API --------------------

    // Get all lectures or add a new lecture
    private static void handleLectures(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();

        if (method.equals("GET")) {

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            for (Lecture lecture : lectureManager.getAllLectures()) {

                if (!first) {
                    json.append(",");
                }

                json.append("{")
                        .append("\"id\":").append(lecture.getId()).append(",")
                        .append("\"courseName\":\"")
                        .append(escape(lecture.getCourseName())).append("\",")
                        .append("\"day\":\"").append(escape(lecture.getDay())).append("\",")
                        .append("\"startTime\":\"")
                        .append(escape(lecture.getStartTime())).append("\",")
                        .append("\"endTime\":\"")
                        .append(escape(lecture.getEndTime())).append("\",")
                        .append("\"instructor\":\"")
                        .append(escape(lecture.getInstructor())).append("\",")
                        .append("\"room\":\"")
                        .append(escape(lecture.getRoom())).append("\"")
                        .append("}");

                first = false;
            }

            json.append("]");

            sendResponse(exchange, 200, json.toString(),
                    "application/json; charset=UTF-8");

        } else if (method.equals("POST")) {

            Map<String, String> data = readForm(exchange);

            String courseName = data.get("courseName");
            String day = data.get("day");
            String startTime = data.get("startTime");
            String endTime = data.get("endTime");
            String instructor = data.getOrDefault("instructor", "");
            String room = data.getOrDefault("room", "");

            if (courseName == null || courseName.isBlank()
                    || day == null || day.isBlank()
                    || startTime == null || startTime.isBlank()
                    || endTime == null || endTime.isBlank()) {

                sendResponse(exchange, 400,
                        "{\"error\":\"Course name, day and times are required\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            Lecture lecture = new Lecture(
                    nextLectureId++, courseName, day,
                    startTime, endTime, instructor, room);

            lectureManager.addLecture(lecture);
            saveLectures();

            sendResponse(exchange, 201,
                    "{\"message\":\"Lecture added successfully\"}",
                    "application/json; charset=UTF-8");

        } else {

            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
        }
    }


    // Update lecture information
    private static void handleLectureUpdate(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
            return;
        }

        Map<String, String> data = readForm(exchange);

        try {
            int lectureId = Integer.parseInt(data.get("lectureId"));

            String courseName = data.get("courseName");
            String day = data.get("day");
            String startTime = data.get("startTime");
            String endTime = data.get("endTime");
            String instructor = data.getOrDefault("instructor", "");
            String room = data.getOrDefault("room", "");

            if (courseName == null || courseName.isBlank()
                    || day == null || day.isBlank()
                    || startTime == null || startTime.isBlank()
                    || endTime == null || endTime.isBlank()) {

                sendResponse(exchange, 400,
                        "{\"error\":\"Course name, day and times are required\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            Lecture lecture = lectureManager.findLectureById(lectureId);

            if (lecture == null) {
                sendResponse(exchange, 404,
                        "{\"error\":\"Lecture not found\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            lectureManager.updateLecture(
                    lectureId, courseName, day,
                    startTime, endTime, instructor, room);

            saveLectures();

            sendResponse(exchange, 200,
                    "{\"message\":\"Lecture updated successfully\"}",
                    "application/json; charset=UTF-8");

        } catch (NumberFormatException | NullPointerException e) {
            sendResponse(exchange, 400,
                    "{\"error\":\"Invalid lecture ID\"}",
                    "application/json; charset=UTF-8");
        }
    }


    // Delete a lecture
    private static void handleLectureDelete(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
            return;
        }

        Map<String, String> data = readForm(exchange);

        try {
            int lectureId = Integer.parseInt(data.get("lectureId"));

            Lecture lecture = lectureManager.findLectureById(lectureId);

            if (lecture == null) {
                sendResponse(exchange, 404,
                        "{\"error\":\"Lecture not found\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            lectureManager.deleteLecture(lectureId);
            saveLectures();

            sendResponse(exchange, 200,
                    "{\"message\":\"Lecture deleted successfully\"}",
                    "application/json; charset=UTF-8");

        } catch (NumberFormatException | NullPointerException e) {
            sendResponse(exchange, 400,
                    "{\"error\":\"Invalid lecture ID\"}",
                    "application/json; charset=UTF-8");
        }
    }
    

    // -------------------- DASHBOARD API --------------------

    // Return task summary and academic events for the dashboard
    private static void handleDashboard(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equals("GET")) {
            sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json; charset=UTF-8");
            return;
        }

        StringBuilder json = new StringBuilder();
        json.append("{")
                .append("\"totalTasks\":").append(dashboardManager.getTotalTasks()).append(",")
                .append("\"completedTasks\":").append(dashboardManager.getCompletedTasks()).append(",")
                .append("\"pendingTasks\":").append(dashboardManager.getPendingTasks()).append(",")
                .append("\"upcomingEvents\":[");

        boolean first = true;
        for (AcademicEvent event : dashboardManager.getUpcomingEvents()) {
            if (!first) {
                json.append(",");
            }

            json.append("{")
                    .append("\"id\":").append(event.getId()).append(",")
                    .append("\"title\":\"").append(escape(event.getTitle())).append("\",")
                    .append("\"type\":\"").append(escape(event.getType())).append("\",")
                    .append("\"date\":\"").append(escape(event.getDate())).append("\",")
                    .append("\"time\":\"").append(escape(event.getTime())).append("\",")
                    .append("\"description\":\"").append(escape(event.getDescription()))
                    .append("\"}");

            first = false;
        }

        json.append("]}");
        sendResponse(exchange, 200, json.toString(),
                "application/json; charset=UTF-8");
    }

    // -------------------- FRONTEND FILES --------------------

    // Serve frontend files
    private static void handleFiles(HttpExchange exchange) throws IOException {

        String requestedPath = exchange.getRequestURI().getPath();

        if (requestedPath.equals("/")) {
            requestedPath = "/index.html";
        }

        Path webFolder = Path.of("web").toAbsolutePath().normalize();
        Path filePath = webFolder.resolve(requestedPath.substring(1)).normalize();

        if (!filePath.startsWith(webFolder)
                || !Files.exists(filePath)
                || Files.isDirectory(filePath)) {
            sendResponse(exchange, 404,
                    "404 - File Not Found",
                    "text/plain; charset=UTF-8");
            return;
        }

        String contentType = "text/plain; charset=UTF-8";

        if (requestedPath.endsWith(".html")) {
            contentType = "text/html; charset=UTF-8";
        } else if (requestedPath.endsWith(".css")) {
            contentType = "text/css; charset=UTF-8";
        } else if (requestedPath.endsWith(".js")) {
            contentType = "application/javascript; charset=UTF-8";
        }

        byte[] response = Files.readAllBytes(filePath);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }

    // Send HTTP response
    private static void sendResponse(
            HttpExchange exchange,
            int status,
            String message,
            String contentType) throws IOException {

        byte[] response = message.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }
}