package studyplanner;

import java.util.ArrayList;
import java.util.HashMap;

public class StudyPlanner {
    private String errorMessage;

    public String getErrorMessage() {
        return errorMessage;
    }

    public StudyPlan generate(
            ArrayList<Assignment> assignments, String startDate, int dailyMinutes) {

        errorMessage = null;
        if (dailyMinutes <= 0) {
            errorMessage = "하루 공부 시간은 1분 이상이어야 합니다.";
            return null;
        }

        errorMessage = dateError(startDate);
        if (errorMessage != null) {
            return null;
        }

        ArrayList<Assignment> sortedAssignments = new ArrayList<Assignment>();
        for (int i = 0; i < assignments.size(); i++) {
            Assignment assignment = assignments.get(i);
            errorMessage = dateError(assignment.getDueDate());
            if (errorMessage != null) {
                return null;
            }

            if (assignment.getEstimatedMinutes() <= 0) {
                errorMessage = "과제 예상 시간은 1분 이상이어야 합니다.";
                return null;
            }
            sortedAssignments.add(assignment);
        }
        sortByDueDate(sortedAssignments);

        ArrayList<StudySession> sessions = new ArrayList<StudySession>();
        HashMap<Integer, Integer> shortageMinutesByAssignmentId =
                new HashMap<Integer, Integer>();

        String currentDate = startDate;
        int availableMinutes = dailyMinutes;

        for (int i = 0; i < sortedAssignments.size(); i++) {
            Assignment assignment = sortedAssignments.get(i);
            String dueDate = assignment.getDueDate();
            int remainingMinutes = assignment.getEstimatedMinutes();

            while (remainingMinutes > 0 && currentDate.compareTo(dueDate) <= 0) {
                if (availableMinutes == 0) {
                    if (currentDate.equals(dueDate)) {
                        break;
                    }
                    currentDate = nextDate(currentDate);
                    availableMinutes = dailyMinutes;
                }

                int assignedMinutes = remainingMinutes;
                if (assignedMinutes > availableMinutes) {
                    assignedMinutes = availableMinutes;
                }

                sessions.add(new StudySession(currentDate, assignment.getId(), assignedMinutes));
                remainingMinutes -= assignedMinutes;
                availableMinutes -= assignedMinutes;
            }

            if (remainingMinutes > 0) {
                shortageMinutesByAssignmentId.put(assignment.getId(), remainingMinutes);
            }
        }

        return new StudyPlan(sessions, shortageMinutesByAssignmentId);
    }

    private void sortByDueDate(ArrayList<Assignment> assignments) {
        for (int i = 1; i < assignments.size(); i++) {
            Assignment current = assignments.get(i);
            int index = i - 1;

            while (index >= 0 && assignments.get(index).getDueDate().compareTo(current.getDueDate()) > 0) {
                assignments.set(index + 1, assignments.get(index));
                index--;
            }

            assignments.set(index + 1, current);
        }
    }

    static String dateError(String date) {
        if (date == null || date.length() != 10 || date.charAt(4) != '-' || date.charAt(7) != '-') {
            return "날짜는 YYYY-MM-DD 형식으로 입력하세요.";
        }

        for (int i = 0; i < date.length(); i++) {
            if (i == 4 || i == 7) {
                continue;
            }
            char digit = date.charAt(i);
            if (digit < '0' || digit > '9') {
                return "날짜는 YYYY-MM-DD 형식으로 입력하세요.";
            }
        }

        int year = Integer.parseInt(date.substring(0, 4));
        int month = Integer.parseInt(date.substring(5, 7));
        int day = Integer.parseInt(date.substring(8, 10));

        if (year < 1 || month < 1 || month > 12 || day < 1 || day > daysInMonth(year, month)) {
            return "존재하지 않는 날짜입니다: " + date;
        }
        return null;
    }

    private String nextDate(String date) {
        int year = Integer.parseInt(date.substring(0, 4));
        int month = Integer.parseInt(date.substring(5, 7));
        int day = Integer.parseInt(date.substring(8, 10)) + 1;

        if (day > daysInMonth(year, month)) {
            day = 1;
            month++;
        }

        if (month > 12) {
            month = 1;
            year++;
        }

        String yearText = "" + year;
        while (yearText.length() < 4) {
            yearText = "0" + yearText;
        }

        return yearText + "-" + twoDigits(month) + "-" + twoDigits(day);
    }

    private static int daysInMonth(int year, int month) {
        if (month == 2) {
            if (year % 400 == 0 || (year % 4 == 0 && year % 100 != 0)) {
                return 29;
            }
            return 28;
        }

        if (month == 4 || month == 6 || month == 9 || month == 11) {
            return 30;
        }

        return 31;
    }

    private String twoDigits(int number) {
        if (number < 10) {
            return "0" + number;
        }
        return "" + number;
    }
}
