package classroomfeedback;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

public class FeedbackReport {

    public void generateCourseSummary(FeedbackManager manager, String courseId) {
        Course course = manager.getCourseById(courseId);
        if (course == null) {
            System.out.println("Course not found.");
            return;
        }
        ArrayList<FeedbackResponse> responses = manager.getFeedbackRecordsForCourse(course.getCourseId());
        System.out.println("\n========== COURSE FEEDBACK SUMMARY ==========");
        System.out.println("Course: " + course.getCourseName() + " (" + course.getCourseId() + ")");
        System.out.println("Feedback cycle: " + course.getFeedbackForm().getCycleId());
        System.out.println("Total responses: " + responses.size());
        if (responses.isEmpty()) {
            System.out.println("No feedback has been submitted for this course yet.");
            return;
        }

        System.out.println("\nQUESTION-WISE AVERAGE RATINGS");
        for (Question question : course.getFeedbackForm().getQuestions()) {
            double average = responses.stream()
                    .mapToInt(response -> response.getRatings().get(question.getQuestionId()))
                    .average().orElse(0.0);
            System.out.printf("%s | %s | Average: %.2f/5%n", question.getQuestionId(), question.getQuestionText(), average);
        }

        System.out.println("\nCATEGORY-WISE RATING DISTRIBUTION");
        Map<String, Map<Integer, Long>> distribution = new TreeMap<>();
        for (Question question : course.getFeedbackForm().getQuestions()) {
            Map<Integer, Long> counts = distribution.computeIfAbsent(question.getCategory(), key -> new TreeMap<>());
            for (int rating = 1; rating <= 5; rating++) counts.putIfAbsent(rating, 0L);
        }
        for (FeedbackResponse response : responses) {
            for (Question question : course.getFeedbackForm().getQuestions()) {
                int rating = response.getRatings().get(question.getQuestionId());
                distribution.get(question.getCategory()).merge(rating, 1L, Long::sum);
            }
        }
        distribution.forEach((category, counts) -> {
            System.out.println(category + ":");
            counts.forEach((rating, count) -> System.out.println("  Rating " + rating + ": " + count + " response(s)"));
        });

        double overall = responses.stream()
                .flatMapToInt(response -> response.getRatings().values().stream().mapToInt(Integer::intValue))
                .average().orElse(0.0);
        System.out.printf("%nOverall average across all question ratings: %.2f/5%n", overall);
        System.out.println("=============================================");
    }

    public void generateComparisonReport(FeedbackManager manager) {
        System.out.println("\n========== COURSE COMPARISON REPORT ==========");
        ArrayList<Course> courses = new ArrayList<>(manager.getCourses().values());
        courses.sort(Comparator.comparing(Course::getCourseName));
        for (Course course : courses) {
            ArrayList<FeedbackResponse> responses = manager.getFeedbackRecordsForCourse(course.getCourseId());
            if (responses.isEmpty()) {
                System.out.printf("%-38s | %-8s | No responses%n", course.getCourseName(), course.getCourseId());
            } else {
                double average = responses.stream()
                        .flatMapToInt(response -> response.getRatings().values().stream().mapToInt(Integer::intValue))
                        .average().orElse(0.0);
                System.out.printf("%-38s | %-8s | Average: %.2f/5 | Responses: %d%n",
                        course.getCourseName(), course.getCourseId(), average, responses.size());
            }
        }
        System.out.println("Note: Courses with no responses are displayed without an average.");
        System.out.println("===============================================");
    }
}
