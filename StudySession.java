package studyplanner;

public class StudySession {
    private final String date;
    private final int assignmentId;
    private final int minutes;

    public StudySession(String date, int assignmentId, int minutes) {
        this.date = date;
        this.assignmentId = assignmentId;
        this.minutes = minutes;
    }

    public String getDate() {
        return date;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public int getMinutes() {
        return minutes;
    }
}
