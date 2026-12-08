package studyplanner;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class PlannerFrame extends JFrame {
    private final AssignmentService service;
    private final StudyPlanner planner;
    private ArrayList<Assignment> displayedAssignments;

    private Assignment editingAssignment;

    private final JList<String> assignmentList = new JList<String>();
    private final JTextField titleField = new JTextField(16);
    private final JTextField dueDateField = new JTextField(10);
    private final JTextField minutesField = new JTextField(5);
    private final JTextField startDateField = new JTextField(10);
    private final JTextField dailyMinutesField = new JTextField("60", 5);
    private final JTextArea planArea = new JTextArea();
    private final JLabel editingLabel = new JLabel("수정 대상 없음");
    private final JLabel statusLabel = new JLabel("과제를 등록하거나 목록에서 선택하세요.");

    public PlannerFrame(AssignmentService service, StudyPlanner planner) {
        this.service = service;
        this.planner = planner;

        setTitle("마감일 역산 과제 플래너");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel assignmentFields = new JPanel(new GridLayout(3, 2, 5, 5));
        assignmentFields.add(new JLabel("과제 제목"));
        assignmentFields.add(titleField);
        assignmentFields.add(new JLabel("마감일 (YYYY-MM-DD)"));
        assignmentFields.add(dueDateField);
        assignmentFields.add(new JLabel("예상 소요 시간 (분)"));
        assignmentFields.add(minutesField);

        JPanel assignmentForm = new JPanel(new BorderLayout(5, 5));
        assignmentForm.add(editingLabel, BorderLayout.NORTH);
        assignmentForm.add(assignmentFields, BorderLayout.CENTER);

        JButton loadButton = new JButton("선택한 과제 불러오기");
        JButton addButton = new JButton("등록");
        JButton updateButton = new JButton("수정");
        JButton deleteButton = new JButton("선택한 과제 삭제");

        JPanel assignmentButtons = new JPanel(new FlowLayout());
        assignmentButtons.add(loadButton);
        assignmentButtons.add(addButton);
        assignmentButtons.add(updateButton);
        assignmentButtons.add(deleteButton);

        JPanel assignmentPanel = new JPanel(new BorderLayout(5, 5));
        assignmentPanel.add(assignmentForm, BorderLayout.NORTH);
        assignmentPanel.add(new JScrollPane(assignmentList), BorderLayout.CENTER);
        assignmentPanel.add(assignmentButtons, BorderLayout.SOUTH);

        JButton planButton = new JButton("계획 생성");

        JPanel planForm = new JPanel(new FlowLayout());
        planForm.add(new JLabel("시작일 (YYYY-MM-DD)"));
        planForm.add(startDateField);
        planForm.add(new JLabel("하루 공부 시간 (분)"));
        planForm.add(dailyMinutesField);
        planForm.add(planButton);

        planArea.setEditable(false);

        JPanel planPanel = new JPanel(new BorderLayout(5, 5));
        planPanel.add(planForm, BorderLayout.NORTH);
        planPanel.add(new JScrollPane(planArea), BorderLayout.CENTER);

        JPanel content = new JPanel(new GridLayout(2, 1, 5, 5));
        content.add(assignmentPanel);
        content.add(planPanel);

        setLayout(new BorderLayout());
        add(content, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        loadButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadSelectedAssignment();
            }
        });

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveAssignment(false);
            }
        });

        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveAssignment(true);
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteSelectedAssignment();
            }
        });

        planButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                generatePlan();
            }
        });

        refreshAssignmentList();
    }

    private void refreshAssignmentList() {
        displayedAssignments = service.listAssignments();
        String[] rows = new String[displayedAssignments.size()];

        for (int i = 0; i < displayedAssignments.size(); i++) {
            Assignment assignment = displayedAssignments.get(i);
            rows[i] = "#" + assignment.getId() + "  "
                    + assignment.getTitle() + "  |  "
                    + assignment.getDueDate() + "  |  "
                    + assignment.getEstimatedMinutes() + "분";
        }

        assignmentList.setListData(rows);
    }

    private Assignment getSelectedAssignment() {
        int index = assignmentList.getSelectedIndex();
        if (index < 0 || assignmentList.getSelectedIndices().length != 1) {
            statusLabel.setText("목록에서 과제 하나를 선택하세요.");
            return null;
        }
        return displayedAssignments.get(index);
    }

    private void loadSelectedAssignment() {
        Assignment selected = getSelectedAssignment();
        if (selected == null) {
            return;
        }

        editingAssignment = selected;
        titleField.setText(selected.getTitle());
        dueDateField.setText(selected.getDueDate());
        minutesField.setText("" + selected.getEstimatedMinutes());
        editingLabel.setText("수정 대상  #" + selected.getId() + "  " + selected.getTitle());
        statusLabel.setText("입력값을 바꾼 뒤 수정 버튼을 누르세요.");
    }

    private void saveAssignment(boolean editing) {
        if (editing && editingAssignment == null) {
            statusLabel.setText("수정할 과제를 선택한 뒤 불러오기 버튼을 누르세요.");
            return;
        }

        String title = titleField.getText();
        String dueDate = dueDateField.getText().trim();
        int minutes;

        try {
            minutes = Integer.parseInt(minutesField.getText().trim());
        } catch (NumberFormatException e) {
            statusLabel.setText("예상 소요 시간을 정수로 입력하세요.");
            return;
        }

        if (editing) {
            int id = editingAssignment.getId();
            if (!service.updateAssignment(id, title, dueDate, minutes)) {
                statusLabel.setText(service.getErrorMessage());
                return;
            }
            refreshAfterChange("#" + id + " 과제를 수정했습니다.");
            return;
        }

        Assignment added = service.addAssignment(title, dueDate, minutes);
        if (added == null) {
            statusLabel.setText(service.getErrorMessage());
            return;
        }
        refreshAfterChange("#" + added.getId() + " 과제를 등록했습니다.");
    }

    private void deleteSelectedAssignment() {
        Assignment selected = getSelectedAssignment();
        if (selected == null) {
            return;
        }

        int id = selected.getId();
        if (!service.deleteAssignment(id)) {
            statusLabel.setText(service.getErrorMessage());
            return;
        }
        refreshAfterChange("#" + id + " 과제를 삭제했습니다.");
    }

    private void refreshAfterChange(String message) {
        refreshAssignmentList();

        editingAssignment = null;
        editingLabel.setText("수정 대상 없음");
        titleField.setText("");
        dueDateField.setText("");
        minutesField.setText("");

        planArea.setText("");
        statusLabel.setText(message + " 공부 계획을 다시 생성할 수 있습니다.");
    }

    private void generatePlan() {
        planArea.setText("");
        String startDate = startDateField.getText().trim();
        int dailyMinutes;

        try {
            dailyMinutes = Integer.parseInt(dailyMinutesField.getText().trim());
        } catch (NumberFormatException e) {
            statusLabel.setText("하루 공부 시간을 정수로 입력하세요.");
            return;
        }

        StudyPlan plan = planner.generate(displayedAssignments, startDate, dailyMinutes);
        if (plan == null) {
            statusLabel.setText(planner.getErrorMessage());
            return;
        }
        showPlan(plan, dailyMinutes);
        statusLabel.setText("공부 계획을 생성했습니다.");
    }

    private void showPlan(StudyPlan plan, int dailyMinutes) {
        ArrayList<StudySession> sessions = plan.getSessions();
        HashMap<Integer, Integer> shortages = plan.getShortageMinutesByAssignmentId();

        planArea.setText("날짜별 공부 계획\n\n");

        if (sessions.size() == 0) {
            planArea.append("배정된 공부 시간이 없습니다.\n");
        }

        // StudyPlanner가 세션을 날짜순으로 추가하므로 같은 날짜끼리 연속해서 나온다.
        int index = 0;
        while (index < sessions.size()) {
            String date = sessions.get(index).getDate();
            int firstIndex = index;
            int assignedMinutes = 0;

            while (index < sessions.size() && sessions.get(index).getDate().equals(date)) {
                assignedMinutes += sessions.get(index).getMinutes();
                index++;
            }

            int freeMinutes = dailyMinutes - assignedMinutes;
            planArea.append(date + "  배정 " + assignedMinutes + "분 / 하루 " + dailyMinutes + "분 · 여유 " + freeMinutes + "분\n");

            for (int i = firstIndex; i < index; i++) {
                StudySession session = sessions.get(i);
                planArea.append("  " + findTitle(session.getAssignmentId()) + "  " + session.getMinutes() + "분\n");
            }

            planArea.append("\n");
        }

        planArea.append("마감까지 배정하지 못한 시간\n");

        if (shortages.size() == 0) {
            planArea.append("없음\n");
        }

        for (int i = 0; i < displayedAssignments.size(); i++) {
            Assignment assignment = displayedAssignments.get(i);
            Integer minutes = shortages.get(assignment.getId());

            if (minutes != null) {
                planArea.append(assignment.getTitle()
                        + "  |  " + minutes + "분\n");
            }
        }
    }

    private String findTitle(int assignmentId) {
        for (int i = 0; i < displayedAssignments.size(); i++) {
            Assignment assignment = displayedAssignments.get(i);

            if (assignment.getId() == assignmentId) {
                return assignment.getTitle();
            }
        }

        return "과제 #" + assignmentId;
    }
}
