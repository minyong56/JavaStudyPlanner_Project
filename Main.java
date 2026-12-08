package studyplanner;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;

public class Main {
    public static void main(String[] args) {
        AssignmentFileStore fileStore = new AssignmentFileStore("assignments.txt");
        AssignmentService service = new AssignmentService(fileStore);

        if (!service.loadAssignments()) {
            JFrame errorFrame = new JFrame("과제 파일 읽기 오류");
            errorFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            errorFrame.setSize(600, 120);
            errorFrame.add(new JScrollPane(new JLabel("assignments.txt를 불러올 수 없습니다. " + service.getErrorMessage())));
            errorFrame.setVisible(true);
            return;
        }

        PlannerFrame frame = new PlannerFrame(service, new StudyPlanner());
        frame.setVisible(true);
    }
}
