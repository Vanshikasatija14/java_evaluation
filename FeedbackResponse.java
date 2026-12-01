package classroomfeedback;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class FeedbackResponse {
    private final Student student;
    private final String courseId;
    private final String cycleId;
    private final HashMap<String, Integer> ratings;
    private final String comment;

    public FeedbackResponse(Student student, String courseId, String cycleId,
                            Map<String, Integer> ratings, String comment) {
        if (student == null) throw new IllegalArgumentException("Student cannot be null.");
        if (courseId == null || courseId.trim().isEmpty()) throw new IllegalArgumentException("Course ID cannot be empty.");
        if (cycleId == null || cycleId.trim().isEmpty()) throw new IllegalArgumentException("Feedback cycle ID cannot be empty.");
        if (ratings == null || ratings.isEmpty()) throw new IllegalArgumentException("At least one rating is required.");
        if (comment == null || comment.trim().isEmpty()) throw new IllegalArgumentException("Comment cannot be empty.");

        this.student = student;
        this.courseId = courseId.trim().toUpperCase();
        this.cycleId = cycleId.trim();
        this.ratings = new HashMap<>();
        for (Map.Entry<String, Integer> e : ratings.entrySet()) {
            if (e.getKey() == null || e.getKey().trim().isEmpty()) {
                throw new IllegalArgumentException("Question ID cannot be empty.");
            }
            Integer value = e.getValue();
            if (value == null || value < 1 || value > 5) {
                throw new IllegalArgumentException("Rating for " + e.getKey() + " must be between 1 and 5.");
            }
            this.ratings.put(e.getKey().trim().toUpperCase(), value);
        }
        this.comment = comment.trim();
    }

    public Student getStudent() {
        return student;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCycleId() {
        return cycleId;
    }

    /** Returns a defensive copy so callers cannot change stored ratings. */
    public HashMap<String, Integer> getRatings() {
        return new HashMap<>(ratings);
    }

    /** Read-only view used for validation. */
    public Map<String, Integer> getReadOnlyRatings() {
        return Collections.unmodifiableMap(ratings);
    }

    public String getComment() {
        return comment;
    }

    public String getSubmissionKey() {
        return student.getStudentId() + "|" + courseId + "|" + cycleId;
    }
}
