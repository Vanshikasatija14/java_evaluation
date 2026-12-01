package classroomfeedback;

public class Student {
    private final String studentId;
    private final String studentName;

    public Student(String studentId, String studentName) {
        this.studentId = requireText(studentId, "Student ID").toUpperCase();
        this.studentName = requireText(studentName, "Student name");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        return value.trim();
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }
}
