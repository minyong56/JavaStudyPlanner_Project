package studyplanner;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class AssignmentFileStore {
    private final File file;
    private String errorMessage;

    public AssignmentFileStore(String fileName) {
        file = new File(fileName);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public ArrayList<Assignment> load() {
        errorMessage = null;
        ArrayList<Assignment> assignments = new ArrayList<Assignment>();
        if (!file.exists()) {
            return assignments;
        }

        BufferedReader reader = null;
        int lineNumber = 0;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] fields = line.split("\t", -1);
                if (fields.length != 4) {
                    errorMessage = lineNumber + "번째 줄의 항목 수가 잘못되었습니다.";
                    return null;
                }

                int id = Integer.parseInt(fields[0]);
                int minutes = Integer.parseInt(fields[3]);
                assignments.add(new Assignment(id, fields[1], fields[2], minutes));
            }
        } catch (NumberFormatException e) {
            errorMessage = lineNumber + "번째 줄의 번호 또는 시간이 잘못되었습니다.";
        } catch (IOException e) {
            errorMessage = e.getMessage();
            if (errorMessage == null) {
                errorMessage = "파일 읽기 오류";
            }
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    if (errorMessage == null) {
                        errorMessage = "읽기 파일을 닫지 못했습니다.";
                    }
                }
            }
        }

        if (errorMessage != null) {
            return null;
        }
        return assignments;
    }

    public boolean save(ArrayList<Assignment> assignments) {
        errorMessage = null;
        for (Assignment assignment : assignments) {
            String title = assignment.getTitle();
            if (title.indexOf('\t') >= 0 || title.indexOf('\n') >= 0
                    || title.indexOf('\r') >= 0) {
                errorMessage = "과제 제목에 탭이나 줄바꿈을 넣을 수 없습니다.";
                return false;
            }
        }

        FileWriter writer = null;
        try {
            writer = new FileWriter(file);
            for (Assignment assignment : assignments) {
                writer.write(assignment.getId() + "\t" + assignment.getTitle() + "\t" + assignment.getDueDate() + "\t" + assignment.getEstimatedMinutes() + "\n");
            }
        } catch (IOException e) {
            errorMessage = e.getMessage();
            if (errorMessage == null) {
                errorMessage = "파일 쓰기 오류";
            }
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    if (errorMessage == null) {
                        errorMessage = "쓰기 파일을 닫지 못했습니다.";
                    }
                }
            }
        }
        return errorMessage == null;
    }
}
