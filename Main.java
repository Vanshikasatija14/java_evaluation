package classroomfeedback;

import java.io.IOException;
import java.util.HashMap;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            FeedbackManager manager = new FeedbackManager();
            FeedbackReport report = new FeedbackReport();
            System.out.println("==============================================");
            System.out.println("             CLASSROOM FEEDBACK PULSE");
            System.out.println("          Student Feedback Management System");
            System.out.println("==============================================");
            boolean running = true;
            while (running) {
                displayMenu();
                int choice = readInteger("Enter your choice: ");
                switch (choice) {
                    case 1: viewAvailableCourses(manager); break;
                    case 2: viewCourseQuestions(manager); break;
                    case 3: submitStudentFeedback(manager); break;
                    case 4: viewAllFeedbackRecords(manager); break;
                    case 5: generateCourseSummary(manager, report); break;
                    case 6: report.generateComparisonReport(manager); break;
                    case 7:
                        running = false;
                        System.out.println("Thank you for using Classroom Feedback Pulse.");
                        break;
                    default:
                        System.out.println("Invalid choice. Please select 1 to 7.");
                }
            }
        } catch (IOException ex) {
            System.out.println("Could not initialize the application: " + ex.getMessage());
        }
    }

    private static void displayMenu() {
        System.out.println("\n---------------- MAIN MENU ----------------");
        System.out.println("1. View Available Courses");
        System.out.println("2. View Course Feedback Questions");
        System.out.println("3. Submit Student Feedback");
        System.out.println("4. View All Feedback Records");
        System.out.println("5. Generate Course Feedback Summary");
        System.out.println("6. Generate Course Comparison Report");
        System.out.println("7. Exit");
        System.out.println("-------------------------------------------");
    }

    private static int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!SCANNER.hasNextLine()) return 7; // input closed: exit gracefully
            String input = SCANNER.nextLine().trim();
            try { return Integer.parseInt(input); }
            catch (NumberFormatException ex) { System.out.println("Please enter a valid whole number."); }
        }
    }

    private static String readRequiredText(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!SCANNER.hasNextLine()) throw new IllegalStateException("Input closed.");
            String value = SCANNER.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static void viewAvailableCourses(FeedbackManager manager) {
        System.out.println("\nAVAILABLE COURSES");
        for (Course course : manager.getCourses().values()) {
            System.out.println(course.getCourseId() + " - " + course.getCourseName());
        }
    }

    private static Course selectCourse(FeedbackManager manager) {
        viewAvailableCourses(manager);
        String courseId = readRequiredText("Enter Course ID: ");
        Course course = manager.getCourseById(courseId);
        if (course == null) {
            System.out.println("Course not found.");
        }
        return course;
    }

    private static void viewCourseQuestions(FeedbackManager manager) {
        Course course = selectCourse(manager);
        if (course == null) return;
        System.out.println("\nFEEDBACK FORM: " + course.getCourseName() + " (" + course.getFeedbackForm().getCycleId() + ")");
        System.out.println("Rating guide: 1 = Poor, 2 = Fair, 3 = Good, 4 = Very Good, 5 = Excellent");
        for (Question q : course.getFeedbackForm().getQuestions()) {
            System.out.println(q.getQuestionId() + ". " + q.getQuestionText() + " [" + q.getCategory() + "]");
        }
    }

    private static void submitStudentFeedback(FeedbackManager manager) {
        try {
            System.out.println("\nSTUDENT FEEDBACK SUBMISSION");
            String studentId = readRequiredText("Enter Student ID: ").toUpperCase();
            String studentName = readRequiredText("Enter Student Name: ");
            Course course = selectCourse(manager);
            if (course == null) return;
            String cycleId = course.getFeedbackForm().getCycleId();
            if (manager.hasSubmission(studentId, course.getCourseId(), cycleId)) {
                System.out.println("Duplicate submission: this student has already submitted for this course and cycle.");
                return;
            }
            System.out.println("Rating guide: 1 = Poor ... 5 = Excellent");
            HashMap<String, Integer> ratings = new HashMap<>();
            for (Question question : course.getFeedbackForm().getQuestions()) {
                int rating;
                do {
                    rating = readInteger(question.getQuestionId() + ". " + question.getQuestionText() + " (1-5): ");
                    if (rating < 1 || rating > 5) System.out.println("Rating must be between 1 and 5.");
                } while (rating < 1 || rating > 5);
                ratings.put(question.getQuestionId(), rating);
            }
            String comment = readRequiredText("Enter your written comment: ");
            FeedbackResponse response = new FeedbackResponse(new Student(studentId, studentName),
                    course.getCourseId(), cycleId, ratings, comment);
            manager.submitFeedback(response);
            System.out.println("Feedback submitted successfully. Thank you!");
        } catch (IllegalArgumentException ex) {
            System.out.println("Submission rejected: " + ex.getMessage());
        } catch (IOException ex) {
            System.out.println("Feedback could not be saved: " + ex.getMessage());
        }
    }

    private static void viewAllFeedbackRecords(FeedbackManager manager) {
        java.util.ArrayList<FeedbackResponse> all = manager.getAllFeedbackRecords();
        System.out.println("\nALL FEEDBACK RECORDS (" + all.size() + ")");
        if (all.isEmpty()) {
            System.out.println("No feedback records available.");
            return;
        }
        int n = 1;
        for (FeedbackResponse r : all) {
            System.out.println(n++ + ". " + r.getStudent().getStudentId() + " (" + r.getStudent().getStudentName() + ") | "
                    + r.getCourseId() + " | " + r.getCycleId());
            System.out.println("   Ratings: " + new java.util.TreeMap<>(r.getRatings()));
            System.out.println("   Comment: " + r.getComment());
        }
    }

    private static void generateCourseSummary(FeedbackManager manager, FeedbackReport report) {
        Course course = selectCourse(manager);
        if (course == null) return;
        report.generateCourseSummary(manager, course.getCourseId());
    }
}
