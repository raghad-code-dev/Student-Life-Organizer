

const scheduleContainer = document.getElementById("scheduleContainer");
const totalLecturesElement = document.getElementById("totalLectures");
const studyDaysElement = document.getElementById("studyDays");

const lectureModal = document.getElementById("lectureModal");
const addLectureBtn = document.getElementById("addLectureBtn");
const closeModalBtn = document.getElementById("closeModalBtn");
const lectureForm = document.getElementById("lectureForm");
const modalTitle = document.getElementById("modalTitle");
const saveLectureBtn = document.getElementById("saveLectureBtn");

let editingLectureId = null;

const weekDays = [
    "Sunday",
    "Monday",
    "Tuesday",
    "Wednesday",
    "Thursday"
];

// Load lectures
async function loadSchedule() {
    try {
        const response = await fetch("/api/lectures");

        if (!response.ok) {
            throw new Error("Could not load lectures.");
        }

        const lectures = await response.json();
        displaySchedule(lectures);

    } catch (error) {
        console.error(error);

        scheduleContainer.innerHTML = `
            <p class="schedule-empty">
                Could not load your schedule. Please try again.
            </p>
        `;
    }
}

// Display weekly schedule
function displaySchedule(lectures) {
    scheduleContainer.innerHTML = "";

    totalLecturesElement.textContent = lectures.length;

    const activeDays = weekDays.filter(day =>
        lectures.some(lecture => lecture.day === day)
    );

    studyDaysElement.textContent = activeDays.length;

    weekDays.forEach(day => {
        const dayLectures = lectures
            .filter(lecture => lecture.day === day)
            .sort((a, b) =>
                a.startTime.localeCompare(b.startTime)
            );

        const dayCard = document.createElement("div");
        dayCard.className = "schedule-day";

        const heading = document.createElement("h3");
        heading.textContent = day;
        dayCard.appendChild(heading);

        if (dayLectures.length === 0) {
            const emptyMessage = document.createElement("p");
            emptyMessage.className = "schedule-empty";
            emptyMessage.textContent = "No lectures scheduled.";
            dayCard.appendChild(emptyMessage);

        } else {
            dayLectures.forEach(lecture => {
                const lectureCard = document.createElement("div");
                lectureCard.className = "lecture-card";

                const courseName = document.createElement("h4");
                courseName.textContent = lecture.courseName;

                const time = document.createElement("p");
                time.textContent =
                    lecture.startTime + " - " + lecture.endTime;

                const instructor = document.createElement("p");
                instructor.textContent =
                    "Instructor: " + (lecture.instructor || "Not specified");

                const room = document.createElement("p");
                room.textContent =
                    "Room: " + (lecture.room || "Not specified");

                lectureCard.append(
                    courseName,
                    time,
                    instructor,
                    room
                );

                // Edit button
                const editBtn = document.createElement("button");
                editBtn.textContent = "Edit";
                editBtn.className = "edit-btn";

                editBtn.addEventListener("click", () => {
                    editingLectureId = lecture.id;

                    document.getElementById("courseName").value =
                        lecture.courseName;
                    document.getElementById("day").value =
                        lecture.day;
                    document.getElementById("startTime").value =
                        lecture.startTime;
                    document.getElementById("endTime").value =
                        lecture.endTime;
                    document.getElementById("instructor").value =
                        lecture.instructor || "";
                    document.getElementById("room").value =
                        lecture.room || "";

                    modalTitle.textContent = "Edit Lecture";
                    saveLectureBtn.textContent = "Update Lecture";

                    lectureModal.classList.remove("hidden");
                });

                // Delete button
                const deleteBtn = document.createElement("button");
                deleteBtn.textContent = "Delete";
                deleteBtn.className = "delete-btn";

                deleteBtn.addEventListener("click", async () => {
                    const confirmed = confirm(
                        "Are you sure you want to delete this lecture?"
                    );

                    if (!confirmed) return;

                    try {
                        const formData = new URLSearchParams({
                            lectureId: lecture.id
                        });

                        const response = await fetch(
                            "/api/lectures/delete",
                            {
                                method: "POST",
                                headers: {
                                    "Content-Type":
                                        "application/x-www-form-urlencoded"
                                },
                                body: formData.toString()
                            }
                        );

                        if (!response.ok) {
                            throw new Error("Could not delete lecture.");
                        }

                        await loadSchedule();

                    } catch (error) {
                        console.error(error);
                        alert(error.message);
                    }
                });

                lectureCard.append(editBtn, deleteBtn);
                dayCard.appendChild(lectureCard);
            });
        }

        scheduleContainer.appendChild(dayCard);
    });
}

// Reset modal for adding a lecture
function openAddModal() {
    editingLectureId = null;
    lectureForm.reset();

    modalTitle.textContent = "Add New Lecture";
    saveLectureBtn.textContent = "Save Lecture";

    lectureModal.classList.remove("hidden");
}

// Open Add Lecture modal
addLectureBtn.addEventListener("click", openAddModal);

// Close modal
function closeModal() {
    lectureModal.classList.add("hidden");
    lectureForm.reset();
    editingLectureId = null;
}

closeModalBtn.addEventListener("click", closeModal);

// Close when clicking outside
lectureModal.addEventListener("click", event => {
    if (event.target === lectureModal) {
        closeModal();
    }
});

// Add or Update Lecture
lectureForm.addEventListener("submit", async event => {
    event.preventDefault();

    const courseName =
        document.getElementById("courseName").value.trim();
    const day = document.getElementById("day").value;
    const startTime =
        document.getElementById("startTime").value;
    const endTime =
        document.getElementById("endTime").value;
    const instructor =
        document.getElementById("instructor").value.trim();
    const room =
        document.getElementById("room").value.trim();

    if (endTime <= startTime) {
        alert("End time must be later than start time.");
        return;
    }

    const formData = new URLSearchParams({
        courseName,
        day,
        startTime,
        endTime,
        instructor,
        room
    });

    // Decide whether to add or update
    const isEditing = editingLectureId !== null;

    let url = "/api/lectures";

    if (isEditing) {
        url = "/api/lectures/update";
        formData.append("lectureId", editingLectureId);
    }

    try {
        const response = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData.toString()
        });

        if (!response.ok) {
            throw new Error(
                isEditing
                    ? "Could not update lecture."
                    : "Could not save lecture."
            );
        }

        closeModal();
        await loadSchedule();

    } catch (error) {
        console.error(error);
        alert(error.message);
    }
});

// Initial loading
loadSchedule();
