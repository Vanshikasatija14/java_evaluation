package classroomfeedback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FeedbackForm {
    private final String cycleId;
    private final ArrayList<Question> questions;

    public FeedbackForm(String cycleId) {
        if (cycleId == null || cycleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Feedback cycle ID cannot be empty.");
        }
        this.cycleId = cycleId.trim();
        this.questions = new ArrayList<>();
    }

    public void addQuestion(Question question) {
        if (question == null) throw new IllegalArgumentException("Question cannot be null.");
        if (getQuestionById(question.getQuestionId()) != null) {
            throw new IllegalArgumentException("Duplicate question ID: " + question.getQuestionId());
        }
        questions.add(question);
    }

    public Question getQuestionById(String questionId) {
        if (questionId == null) return null;
        for (Question q : questions) {
            if (q.getQuestionId().equalsIgnoreCase(questionId.trim())) return q;
        }
        return null;
    }

    public String getCycleId() {
        return cycleId;
    }

    public List<Question> getQuestions() {
        return Collections.unmodifiableList(questions);
    }
}
