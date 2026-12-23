package manager;

import model.Lecture;
import java.util.ArrayList;

public class LectureManager {

    private ArrayList<Lecture> lectures = new ArrayList<>();

    // Add a new lecture
    public void addLecture(Lecture lecture) {
        lectures.add(lecture);
    }

    // Get all lectures
    public ArrayList<Lecture> getAllLectures() {
        return lectures;
    }

    // Find a lecture by ID
    public Lecture findLectureById(int id) {
        for (Lecture lecture : lectures) {
            if (lecture.getId() == id) {
                return lecture;
            }
        }
        return null;
    }

    // Update lecture information
    public boolean updateLecture(int id, String courseName,
            String day, String startTime, String endTime,
            String instructor, String room) {

        Lecture lecture = findLectureById(id);

        if (lecture != null) {
            lecture.setCourseName(courseName);
            lecture.setDay(day);
            lecture.setStartTime(startTime);
            lecture.setEndTime(endTime);
            lecture.setInstructor(instructor);
            lecture.setRoom(room);
            return true;
        }

        return false;
    }

    // Delete a lecture
    public boolean deleteLecture(int id) {
        Lecture lecture = findLectureById(id);

        if (lecture != null) {
            lectures.remove(lecture);
            return true;
        }

        return false;
    }
}