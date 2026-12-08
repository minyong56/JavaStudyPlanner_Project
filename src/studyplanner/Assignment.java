package studyplanner;

public class Assignment {
    private final int id;
    private final String title;
    private final String dueDate;
    private final int estimatedMinutes;

    public Assignment(int id, String title, String dueDate, int estimatedMinutes) {
        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.estimatedMinutes = estimatedMinutes;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDueDate() {
        return dueDate;
    }

    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }
}
