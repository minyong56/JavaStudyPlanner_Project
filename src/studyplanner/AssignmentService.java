package studyplanner;

import java.util.ArrayList;

public class AssignmentService {
    private final AssignmentFileStore fileStore;
    private ArrayList<Assignment> assignments;

    private String errorMessage;

    public AssignmentService(AssignmentFileStore fileStore) {
        this.fileStore = fileStore;
        assignments = new ArrayList<Assignment>();
    }

    public boolean loadAssignments() {
        ArrayList<Assignment> loaded = fileStore.load();
        errorMessage = fileStore.getErrorMessage();
        if (loaded == null) {
            return false;
        }
        assignments = loaded;
        return true;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public ArrayList<Assignment> listAssignments() {
        return copyAssignments();
    }

    public Assignment addAssignment(String title, String dueDate, int minutes) {
        errorMessage = inputError(title, dueDate, minutes);
        if (errorMessage != null) {
            return null;
        }

        Assignment assignment = new Assignment(nextId(), title.trim(), dueDate, minutes);
        ArrayList<Assignment> updated = copyAssignments();
        updated.add(assignment);
        if (!saveChanges(updated)) {
            return null;
        }
        return assignment;
    }

    public boolean updateAssignment(int id, String title, String dueDate, int minutes) {
        int index = findIndexById(id);
        if (index < 0) {
            errorMessage = "해당 과제 번호를 찾을 수 없습니다. " + id;
            return false;
        }

        errorMessage = inputError(title, dueDate, minutes);
        if (errorMessage != null) {
            return false;
        }

        ArrayList<Assignment> updated = copyAssignments();
        updated.set(index, new Assignment(id, title.trim(), dueDate, minutes));

        return saveChanges(updated);
    }

    public boolean deleteAssignment(int id) {
        int index = findIndexById(id);
        if (index < 0) {
            errorMessage = "해당 과제 번호를 찾을 수 없습니다. " + id;
            return false;
        }

        ArrayList<Assignment> updated = copyAssignments();
        updated.remove(index);
        return saveChanges(updated);
    }

    private String inputError(String title, String dueDate, int minutes) {
        if (title == null || title.trim().isEmpty()) {
            return "과제 제목을 입력하세요.";
        }
        if (title.indexOf('\t') >= 0 || title.indexOf('\n') >= 0
                || title.indexOf('\r') >= 0) {
            return "과제 제목에 탭이나 줄바꿈을 넣을 수 없습니다.";
        }

        String dateError = StudyPlanner.dateError(dueDate);
        if (dateError != null) {
            return dateError;
        }
        if (minutes <= 0) {
            return "예상 소요 시간은 1분 이상이어야 합니다.";
        }
        return null;
    }

    private int findIndexById(int id) {
        for (int i = 0; i < assignments.size(); i++) {
            if (assignments.get(i).getId() == id) {
                return i;
            }
        }

        return -1;
    }

    private int nextId() {
        int maxId = 0;

        for (int i = 0; i < assignments.size(); i++) {
            int id = assignments.get(i).getId();
            if (id > maxId) {
                maxId = id;
            }
        }

        return maxId + 1;
    }

    private ArrayList<Assignment> copyAssignments() {
        ArrayList<Assignment> copiedAssignments = new ArrayList<Assignment>();

        for (int i = 0; i < assignments.size(); i++) {
            copiedAssignments.add(assignments.get(i));
        }

        return copiedAssignments;
    }

    private boolean saveChanges(ArrayList<Assignment> updatedAssignments) {
        if (!fileStore.save(updatedAssignments)) {
            errorMessage = "과제를 저장하지 못했습니다. " + fileStore.getErrorMessage();
            return false;
        }
        assignments = updatedAssignments;
        errorMessage = null;
        return true;
    }
}
