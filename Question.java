package classroomfeedback;

public class Question {
    private final String questionId;
    private final String questionText;
    private final String category;

    public Question(String questionId, String questionText, String category) {
        this.questionId = requireText(questionId, "Question ID").toUpperCase();
        this.questionText = requireText(questionText, "Question text");
        this.category = requireText(category, "Category");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        return value.trim();
    }

    public String getQuestionId() {
        return questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getCategory() {
        return category;
    }
}
