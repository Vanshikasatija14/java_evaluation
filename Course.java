package classroomfeedback;

public class Course {
    private final String courseId;
    private final String courseName;
    private final FeedbackForm feedbackForm;

    public Course(String courseId, String courseName, FeedbackForm feedbackForm) {
        if (courseId == null || courseId.trim().isEmpty()) throw new IllegalArgumentException("Course ID cannot be empty.");
        if (courseName == null || courseName.trim().isEmpty()) throw new IllegalArgumentException("Course name cannot be empty.");
        if (feedbackForm == null) throw new IllegalArgumentException("Feedback form cannot be null.");
        this.courseId = courseId.trim().toUpperCase();
        this.courseName = courseName.trim();
        this.feedbackForm = feedbackForm;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public FeedbackForm getFeedbackForm() {
        return feedbackForm;
    }
}
