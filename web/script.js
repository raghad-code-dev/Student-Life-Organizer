
// ==================== TASK ELEMENTS ====================

const taskForm = document.getElementById("taskForm");
const taskList = document.getElementById("taskList");

let editingTaskId = null;


// Load and display tasks
async function loadTasks() {
    if (!taskList) return;

    try {
        const response = await fetch("/api/tasks");

        if (!response.ok) {
            throw new Error("Could not load tasks");
        }

        const tasks = await response.json();
        taskList.innerHTML = "";

        if (tasks.length === 0) {
            taskList.innerHTML = `
                <div class="empty-state">
                    <h3>No tasks yet!</h3>
                    <p>Your tasks will appear here.</p>
                </div>
            `;
            return;
        }

        tasks.forEach(task => {
            const taskCard = document.createElement("div");
            taskCard.className = "summary-card";

            const title = document.createElement("h3");
            title.textContent = task.title;

            const description = document.createElement("p");
            description.textContent = task.description || "No description";

            const date = document.createElement("p");
            date.textContent = "Due Date: " + task.dueDate;

            const status = document.createElement("p");
            status.textContent = task.completed
                ? "Status: Completed"
                : "Status: Pending";

            status.style.color = task.completed ? "#54866b" : "#987481";
            status.style.fontWeight = "bold";

            const actions = document.createElement("div");
            actions.className = "task-actions";

            const statusButton = document.createElement("button");
            statusButton.type = "button";
            statusButton.textContent = task.completed
                ? "Mark as Pending"
                : "Mark as Completed";
            statusButton.className = "status-button";
            statusButton.dataset.action = "status";
            statusButton.dataset.id = task.id;
            statusButton.dataset.completed = !task.completed;

            const editButton = document.createElement("button");
            editButton.type = "button";
            editButton.textContent = "Edit";
            editButton.className = "edit-button";
            editButton.dataset.action = "edit";
            editButton.dataset.id = task.id;

            const deleteButton = document.createElement("button");
            deleteButton.type = "button";
            deleteButton.textContent = "Delete";
            deleteButton.className = "delete-button";
            deleteButton.dataset.action = "delete";
            deleteButton.dataset.id = task.id;

            actions.append(statusButton, editButton, deleteButton);
            taskCard.append(title, description, date, status, actions);
            taskList.appendChild(taskCard);
        });

    } catch (error) {
        console.error(error);

        taskList.innerHTML = `
            <div class="empty-state">
                <h3>Something went wrong!</h3>
                <p>Could not load your tasks.</p>
            </div>
        `;
    }
}


// Add or update a task
if (taskForm) {
    taskForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const title = document.getElementById("taskTitle").value.trim();
        const description = document.getElementById("taskDescription").value.trim();
        const dueDate = document.getElementById("taskDate").value;

        if (!title || !dueDate) {
            alert("Please enter a task title and due date.");
            return;
        }

        const taskData = new URLSearchParams();
        taskData.append("title", title);
        taskData.append("description", description);
        taskData.append("dueDate", dueDate);

        try {
            let response;

            if (editingTaskId !== null) {
                taskData.append("taskId", editingTaskId);

                response = await fetch("/api/tasks/update", {
                    method: "POST",
                    body: taskData
                });

            } else {
                response = await fetch("/api/tasks", {
                    method: "POST",
                    body: taskData
                });
            }

            if (!response.ok) {
                throw new Error("Task operation failed");
            }

            editingTaskId = null;
            taskForm.reset();

            const submitButton = taskForm.querySelector('button[type="submit"]');

            if (submitButton) {
                submitButton.textContent = "Add Task";
            }

            await loadTasks();
            alert("Task saved successfully!");

        } catch (error) {
            console.error(error);
            alert("Something went wrong. Please try again.");
        }
    });
}


// Handle task buttons
if (taskList) {
    taskList.addEventListener("click", async function (event) {
        const button = event.target.closest("button[data-action]");

        if (!button) return;

        const taskId = button.dataset.id;
        const action = button.dataset.action;

        try {
            if (action === "edit") {
                const response = await fetch("/api/tasks");

                if (!response.ok) {
                    throw new Error("Could not load task");
                }

                const tasks = await response.json();
                const task = tasks.find(item => item.id === Number(taskId));

                if (!task) {
                    throw new Error("Task not found");
                }

                document.getElementById("taskTitle").value = task.title;
                document.getElementById("taskDescription").value = task.description;
                document.getElementById("taskDate").value = task.dueDate;

                editingTaskId = task.id;

                const submitButton = taskForm.querySelector('button[type="submit"]');

                if (submitButton) {
                    submitButton.textContent = "Save Changes";
                }

                taskForm.scrollIntoView({ behavior: "smooth" });
                return;
            }

            let response;

            if (action === "status") {
                const formData = new URLSearchParams();
                formData.append("taskId", taskId);
                formData.append("completed", button.dataset.completed);

                response = await fetch("/api/tasks/status", {
                    method: "POST",
                    body: formData
                });

            } else if (action === "delete") {
                const confirmed = confirm(
                    "Are you sure you want to delete this task?"
                );

                if (!confirmed) return;

                const formData = new URLSearchParams();
                formData.append("taskId", taskId);

                response = await fetch("/api/tasks/delete", {
                    method: "POST",
                    body: formData
                });
            }

            if (!response || !response.ok) {
                throw new Error("Task operation failed");
            }

            await loadTasks();

        } catch (error) {
            console.error(error);
            alert("Could not complete the operation. Please try again.");
        }
    });
}


// ==================== ACADEMIC EVENT ELEMENTS ====================

const eventForm = document.getElementById("eventForm");
const eventList = document.getElementById("eventList");

let editingEventId = null;


// Load and display academic events
async function loadEvents() {
    if (!eventList) return;

    try {
        const response = await fetch("/api/events");

        if (!response.ok) {
            throw new Error("Could not load academic events");
        }

        const events = await response.json();
        eventList.innerHTML = "";

        if (events.length === 0) {
            eventList.innerHTML = `
                <div class="empty-state">
                    <h3>No events yet!</h3>
                    <p>Your academic events will appear here.</p>
                </div>
            `;
            return;
        }

        events.forEach(event => {
            const eventCard = document.createElement("div");
            eventCard.className = "summary-card";

            const title = document.createElement("h3");
            title.textContent = event.title;

            const type = document.createElement("p");
            type.textContent = "Type: " + event.type;

            const date = document.createElement("p");
            date.textContent = "Date: " + event.date;

            const time = document.createElement("p");
            time.textContent = "Time: " + (event.time || "Not specified");

            const description = document.createElement("p");
            description.textContent = event.description || "No description";

            const actions = document.createElement("div");
            actions.className = "task-actions";

            const editButton = document.createElement("button");
            editButton.type = "button";
            editButton.textContent = "Edit";
            editButton.className = "edit-button";
            editButton.dataset.action = "edit-event";
            editButton.dataset.id = event.id;

            const deleteButton = document.createElement("button");
            deleteButton.type = "button";
            deleteButton.textContent = "Delete";
            deleteButton.className = "delete-button";
            deleteButton.dataset.action = "delete-event";
            deleteButton.dataset.id = event.id;

            actions.append(editButton, deleteButton);

            eventCard.append(title, type, date, time, description, actions);
            eventList.appendChild(eventCard);
        });

    } catch (error) {
        console.error(error);

        eventList.innerHTML = `
            <div class="empty-state">
                <h3>Something went wrong!</h3>
                <p>Could not load your academic events.</p>
            </div>
        `;
    }
}


// Add or update an academic event
if (eventForm) {
    eventForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const title = document.getElementById("eventTitle").value.trim();
        const type = document.getElementById("eventType").value;
        const date = document.getElementById("eventDate").value;
        const time = document.getElementById("eventTime").value;
        const description = document.getElementById("eventDescription").value.trim();

        if (!title || !type || !date) {
            alert("Please enter the event title, type and date.");
            return;
        }

        const eventData = new URLSearchParams();
        eventData.append("title", title);
        eventData.append("type", type);
        eventData.append("date", date);
        eventData.append("time", time);
        eventData.append("description", description);

        try {
            let response;

            if (editingEventId !== null) {
                eventData.append("eventId", editingEventId);

                response = await fetch("/api/events/update", {
                    method: "POST",
                    body: eventData
                });

            } else {
                response = await fetch("/api/events", {
                    method: "POST",
                    body: eventData
                });
            }

            if (!response.ok) {
                throw new Error("Academic event operation failed");
            }

            editingEventId = null;
            eventForm.reset();

            const submitButton = document.getElementById("eventSubmitBtn");

            if (submitButton) {
                submitButton.textContent = "+ Add Event";
            }

            await loadEvents();

            alert("Academic event saved successfully!");

        } catch (error) {
            console.error(error);
            alert("Something went wrong. Please try again.");
        }
    });
}


// Handle academic event buttons
if (eventList) {
    eventList.addEventListener("click", async function (event) {
        const button = event.target.closest("button[data-action]");

        if (!button) return;

        const eventId = button.dataset.id;
        const action = button.dataset.action;

        try {
            if (action === "edit-event") {
                const response = await fetch("/api/events");

                if (!response.ok) {
                    throw new Error("Could not load academic events");
                }

                const events = await response.json();

                const academicEvent = events.find(
                    item => item.id === Number(eventId)
                );

                if (!academicEvent) {
                    throw new Error("Academic event not found");
                }

                document.getElementById("eventTitle").value = academicEvent.title;
                document.getElementById("eventType").value = academicEvent.type;
                document.getElementById("eventDate").value = academicEvent.date;
                document.getElementById("eventTime").value = academicEvent.time;
                document.getElementById("eventDescription").value =
                    academicEvent.description;

                editingEventId = academicEvent.id;

                document.getElementById("eventSubmitBtn").textContent =
                    "Save Changes";

                eventForm.scrollIntoView({ behavior: "smooth" });
                return;
            }

            if (action === "delete-event") {
                const confirmed = confirm(
                    "Are you sure you want to delete this academic event?"
                );

                if (!confirmed) return;

                const formData = new URLSearchParams();
                formData.append("eventId", eventId);

                const response = await fetch("/api/events/delete", {
                    method: "POST",
                    body: formData
                });

                if (!response.ok) {
                    throw new Error("Could not delete academic event");
                }

                await loadEvents();
            }

        } catch (error) {
            console.error(error);
            alert("Could not complete the operation. Please try again.");
        }
    });
}


// ==================== LOAD PAGE DATA ====================

loadTasks();
loadEvents();


// ==================== DASHBOARD ====================

async function loadDashboard() {

    const totalTasksElement = document.getElementById("totalTasks");
    const completedTasksElement = document.getElementById("completedTasks");
    const pendingTasksElement = document.getElementById("pendingTasks");
    const totalEventsElement = document.getElementById("totalEvents");
    const activitiesElement = document.getElementById("upcomingActivities");

    const progressText = document.getElementById("progressText");
    const progressFill = document.getElementById("progressFill");

    // Chart elements
    const completedChartCount =
        document.getElementById("completedChartCount");

    const pendingChartCount =
        document.getElementById("pendingChartCount");

    const completedChartBar =
        document.getElementById("completedChartBar");

    const pendingChartBar =
        document.getElementById("pendingChartBar");

    if (!totalTasksElement) return;

    try {
        // Fetch dashboard data and tasks
        const [dashboardResponse, tasksResponse] = await Promise.all([
            fetch("/api/dashboard"),
            fetch("/api/tasks")
        ]);

        if (!dashboardResponse.ok || !tasksResponse.ok) {
            throw new Error("Could not load dashboard data");
        }

        const data = await dashboardResponse.json();
        const tasks = await tasksResponse.json();

        // Update summary cards
        totalTasksElement.textContent = data.totalTasks;
        completedTasksElement.textContent = data.completedTasks;
        pendingTasksElement.textContent = data.pendingTasks;
        totalEventsElement.textContent = data.upcomingEvents.length;

        // Calculate overall progress
        const progress = data.totalTasks === 0
            ? 0
            : Math.round(
                (data.completedTasks / data.totalTasks) * 100
            );

        progressText.textContent = progress + "% Completed";
        progressFill.style.width = progress + "%";

        // Update chart numbers
        completedChartCount.textContent = data.completedTasks;
        pendingChartCount.textContent = data.pendingTasks;

        // Calculate chart heights
        const completedHeight = data.totalTasks === 0
            ? 0
            : (data.completedTasks / data.totalTasks) * 100;

        const pendingHeight = data.totalTasks === 0
            ? 0
            : (data.pendingTasks / data.totalTasks) * 100;

        // Update vertical chart bars
        completedChartBar.style.height = completedHeight + "%";
        pendingChartBar.style.height = pendingHeight + "%";


        // Get today's date in local format (YYYY-MM-DD)
        const now = new Date();

        const today =
            now.getFullYear() + "-" +
            String(now.getMonth() + 1).padStart(2, "0") + "-" +
            String(now.getDate()).padStart(2, "0");


        // Keep tasks due today or in the future
        const upcomingTasks = tasks.filter(task =>
            task.dueDate >= today
        );


        // Combine upcoming tasks and academic events
        const activities = [
            ...upcomingTasks.map(task => ({
                title: task.title,
                type: "Task",
                date: task.dueDate,
                details: task.completed ? "Completed" : "Pending"
            })),

            ...data.upcomingEvents.map(event => ({
                title: event.title,
                type: event.type,
                date: event.date,
                details: event.time || "Time not specified"
            }))
        ];


        // Sort activities by date
        activities.sort((a, b) =>
            a.date.localeCompare(b.date)
        );

        activitiesElement.innerHTML = "";

        if (activities.length === 0) {
            activitiesElement.innerHTML = `
                <div class="empty-state">
                    <h3>No activities yet!</h3>
                    <p>Your upcoming tasks and events will appear here.</p>
                </div>
            `;
            return;
        }


        // Display activities
        activities.forEach(activity => {

            const card = document.createElement("div");
            card.className = "summary-card";

            const title = document.createElement("h3");
            title.textContent = activity.title;

            const type = document.createElement("p");
            type.textContent = "Type: " + activity.type;

            const date = document.createElement("p");
            date.textContent = "Date: " + activity.date;

            const details = document.createElement("p");
            details.textContent = activity.details;

            card.append(title, type, date, details);
            activitiesElement.appendChild(card);
        });

    } catch (error) {
        console.error(error);

        activitiesElement.innerHTML = `
            <div class="empty-state">
                <h3>Something went wrong!</h3>
                <p>Could not load dashboard data.</p>
            </div>
        `;
    }
}


loadDashboard();
