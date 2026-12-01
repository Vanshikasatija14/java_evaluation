package classroomfeedback;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class FeedbackManager {
    private static final String DEFAULT_FILE = "feedback_records.txt";

    private final HashMap<String, Course> courses = new HashMap<>();
    private final HashMap<String, ArrayList<FeedbackResponse>> feedbackRecords = new HashMap<>();
    private final HashSet<String> submissionKeys = new HashSet<>();
    private final Path storagePath;

    public FeedbackManager() throws IOException {
        this(DEFAULT_FILE);
    }

    public FeedbackManager(String storageFile) throws IOException {
        this.storagePath = Paths.get(storageFile);
        initializeSampleCourses();
        loadFeedbackRecords();
    }

    private void initializeSampleCourses() {
        addSampleCourse("CSE101", "Java Programming");
        addSampleCourse("CSE102", "Database Management Systems");
        addSampleCourse("CSE103", "Software Development Engineering");
    }

    private void addSampleCourse(String id, String name) {
        FeedbackForm form = new FeedbackForm("CYCLE1");
        form.addQuestion(new Question("Q1", "How clearly does the teacher explain concepts?", "Teaching Quality"));
        form.addQuestion(new Question("Q2", "How effectively are student questions answered?", "Teaching Quality"));
        form.addQuestion(new Question("Q3", "How well is the course content organized?", "Course Content"));
        form.addQuestion(new Question("Q4", "How interactive are classroom sessions?", "Classroom Engagement"));
        form.addQuestion(new Question("Q5", "How well does the class encourage participation?", "Classroom Engagement"));
        Course course = new Course(id, name, form);
        courses.put(course.getCourseId(), course);
        feedbackRecords.put(course.getCourseId(), new ArrayList<FeedbackResponse>());
    }

    // ---------------------------------------------------------------- queries

    public Course getCourseById(String courseId) {
        if (courseId == null) return null;
        return courses.get(courseId.trim().toUpperCase());
    }

    public Map<String, Course> getCourses() {
        return new TreeMap<>(courses);
    }

    public ArrayList<FeedbackResponse> getFeedbackRecordsForCourse(String courseId) {
        ArrayList<FeedbackResponse> list = feedbackRecords.get(courseId == null ? "" : courseId.trim().toUpperCase());
        return list == null ? new ArrayList<FeedbackResponse>() : new ArrayList<>(list);
    }

    public ArrayList<FeedbackResponse> getAllFeedbackRecords() {
        ArrayList<FeedbackResponse> all = new ArrayList<>();
        for (String courseId : new TreeMap<>(feedbackRecords).keySet()) {
            all.addAll(feedbackRecords.get(courseId));
        }
        return all;
    }

    public boolean hasSubmission(String studentId, String courseId, String cycleId) {
        return submissionKeys.contains(studentId.trim().toUpperCase() + "|" + courseId.trim().toUpperCase() + "|" + cycleId.trim());
    }

    // ------------------------------------------------------------- submission

    public void submitFeedback(FeedbackResponse response) throws IOException {
        if (response == null) throw new IllegalArgumentException("Feedback response cannot be null.");
        Course course = courses.get(response.getCourseId());
        if (course == null) throw new IllegalArgumentException("Course does not exist.");
        if (!course.getFeedbackForm().getCycleId().equals(response.getCycleId())) throw new IllegalArgumentException("Invalid feedback cycle for this course.");

        Set<String> expectedIds = new HashSet<>();
        course.getFeedbackForm().getQuestions().forEach(q -> expectedIds.add(q.getQuestionId()));
        Map<String, Integer> supplied = response.getReadOnlyRatings();
        if (supplied.size() != expectedIds.size() || !expectedIds.equals(supplied.keySet())) {
            throw new IllegalArgumentException("Please provide exactly one rating for every question in this course form.");
        }
        for (Integer rating : supplied.values()) {
            if (rating < 1 || rating > 5) throw new IllegalArgumentException("Ratings must be between 1 and 5.");
        }
        if (submissionKeys.contains(response.getSubmissionKey())) {
            throw new IllegalArgumentException("Duplicate submission: this student has already submitted feedback for this course and cycle.");
        }

        appendRecordToFile(response); // Persist first; update memory only if writing succeeds.
        feedbackRecords.get(response.getCourseId()).add(response);
        submissionKeys.add(response.getSubmissionKey());
    }

    // ------------------------------------------------------------ persistence

    private void appendRecordToFile(FeedbackResponse response) throws IOException {
        String ratingsText = encodeRatings(response.getRatings());
        String line = encode(response.getStudent().getStudentId()) + "|"
                + encode(response.getStudent().getStudentName()) + "|"
                + encode(response.getCourseId()) + "|"
                + encode(response.getCycleId()) + "|"
                + ratingsText + "|" + encode(response.getComment());
        Path parent = storagePath.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        try (BufferedWriter writer = Files.newBufferedWriter(storagePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND)) {
            writer.write(line);
            writer.newLine();
        }
    }

    private void loadFeedbackRecords() throws IOException {
        if (!Files.exists(storagePath)) return;
        int lineNumber = 0;
        try (BufferedReader reader = Files.newBufferedReader(storagePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;
                try {
                    String[] parts = line.split("\\|", -1);
                    if (parts.length != 6) throw new IllegalArgumentException("Expected six fields.");
                    Student student = new Student(decode(parts[0]), decode(parts[1]));
                    String courseId = decode(parts[2]);
                    String cycleId = decode(parts[3]);
                    HashMap<String, Integer> ratings = decodeRatings(parts[4]);
                    String comment = decode(parts[5]);
                    FeedbackResponse response = new FeedbackResponse(student, courseId, cycleId, ratings, comment);
                    Course course = courses.get(response.getCourseId());
                    if (course == null) throw new IllegalArgumentException("Unknown course " + response.getCourseId());
                    if (!course.getFeedbackForm().getCycleId().equals(cycleId)) throw new IllegalArgumentException("Unknown feedback cycle.");
                    Set<String> expectedIds = new HashSet<>();
                    course.getFeedbackForm().getQuestions().forEach(q -> expectedIds.add(q.getQuestionId()));
                    if (!expectedIds.equals(response.getReadOnlyRatings().keySet())) {
                        throw new IllegalArgumentException("Question IDs do not match the course form.");
                    }
                    if (!submissionKeys.add(response.getSubmissionKey())) {
                        System.out.println("Warning: duplicate record skipped at line " + lineNumber + ".");
                        continue;
                    }
                    feedbackRecords.get(response.getCourseId()).add(response);
                } catch (IllegalArgumentException ex) {
                    System.out.println("Warning: skipped malformed record at line " + lineNumber + " (" + ex.getMessage() + ")");
                }
            }
        }
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private String encodeRatings(Map<String, Integer> ratings) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, Integer> entry : new TreeMap<>(ratings).entrySet()) {
            if (builder.length() > 0) builder.append(",");
            builder.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return encode(builder.toString());
    }

    private HashMap<String, Integer> decodeRatings(String encoded) {
        String value = decode(encoded);
        HashMap<String, Integer> result = new HashMap<>();
        if (value.isEmpty()) throw new IllegalArgumentException("Ratings field is empty.");
        for (String item : value.split(",")) {
            String[] pair = item.split("=", -1);
            if (pair.length != 2 || pair[0].trim().isEmpty()) throw new IllegalArgumentException("Malformed rating entry.");
            int rating;
            try { rating = Integer.parseInt(pair[1]); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Rating is not an integer."); }
            if (rating < 1 || rating > 5) throw new IllegalArgumentException("Stored rating is outside 1 to 5.");
            if (result.put(pair[0], rating) != null) throw new IllegalArgumentException("Repeated question rating.");
        }
        return result;
    }
}
