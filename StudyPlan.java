package studyplanner;

import java.util.ArrayList;
import java.util.HashMap;

public class StudyPlan {
    private final ArrayList<StudySession> sessions;
    private final HashMap<Integer, Integer> shortageMinutesByAssignmentId;

    public StudyPlan(ArrayList<StudySession> sessions, HashMap<Integer, Integer> shortageMinutesByAssignmentId) {
        this.sessions = new ArrayList<StudySession>(sessions);
        this.shortageMinutesByAssignmentId = new HashMap<Integer, Integer>(shortageMinutesByAssignmentId);
    }

    public ArrayList<StudySession> getSessions() {
        return new ArrayList<StudySession>(sessions);
    }

    public HashMap<Integer, Integer> getShortageMinutesByAssignmentId() {
        return new HashMap<Integer, Integer>(shortageMinutesByAssignmentId);
    }
}
