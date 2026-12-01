import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Portal {

    // 1. 選單層級（矩陣的 Row）
    private static final int LAYER_MAIN = 0;    // 第 0 層：主選單
    private static final int LAYER_LIST = 1;    // 第 1 層：活動列表選擇層
    private static final int LAYER_ACTION = 2;  // 第 2 層：單一活動操作層

    // 2. 動作代號（矩陣內存放的數值，0 代表無效選項）
    private static final int ACT_INVALID = 0;
    private static final int ACT_EXIT = 1;
    private static final int ACT_GOTO_LIST = 2;
    private static final int ACT_SEARCH_KEYWORD = 3;
    private static final int ACT_SEARCH_CLUB = 4;
    private static final int ACT_MY_ACTIVITIES = 5;
    private static final int ACT_SWITCH_STUDENT = 6;
    private static final int ACT_PUBLISH = 7;

    private static final int ACT_PREV_ITEM = 11;
    private static final int ACT_NEXT_ITEM = 12;
    private static final int ACT_CONFIRM_ITEM = 13;
    private static final int ACT_BACK_MAIN = 14;

    private static final int ACT_VIEW_DETAIL = 21;
    private static final int ACT_REGISTER = 22;
    private static final int ACT_CANCEL = 23;
    private static final int ACT_VIEW_STUDENTS = 24;
    private static final int ACT_BACK_LIST = 25;

    // 3. 系統狀態變數
    private static int currentLayer = LAYER_MAIN;
    private static boolean running = true;
    private static Student currentStudent;
    private static Activity selectedActivity = null;

    public static void main(String[] args) throws IOException, InterruptedException {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Club> clubs = new ArrayList<>();
        ArrayList<Student> students = new ArrayList<>();
        ActivityService service = new ActivityService();

        try {
            loadData(clubs, students, service);
            System.out.println("資料載入成功！");
            System.out.println("社團數：" + clubs.size());
            System.out.println("學生數：" + students.size());
            pause(scanner);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("資料載入失敗：" + e.getMessage());
            scanner.close();
            return;
        }

        currentStudent = students.get(0);

        // ==========================================
        // 建立指令矩陣：actionMatrix[目前層級][輸入的數字]
        // ==========================================
        int[][] actionMatrix = new int[3][10];

        // 第 0 層：主選單按鍵對應
        actionMatrix[LAYER_MAIN][1] = ACT_GOTO_LIST;
        actionMatrix[LAYER_MAIN][2] = ACT_SEARCH_KEYWORD;
        actionMatrix[LAYER_MAIN][3] = ACT_SEARCH_CLUB;
        actionMatrix[LAYER_MAIN][4] = ACT_MY_ACTIVITIES;
        actionMatrix[LAYER_MAIN][5] = ACT_SWITCH_STUDENT;
        actionMatrix[LAYER_MAIN][6] = ACT_PUBLISH;
        actionMatrix[LAYER_MAIN][0] = ACT_EXIT;

        // 第 1 層：活動列表層按鍵對應（共用 1, 2, 3, 0）
        actionMatrix[LAYER_LIST][1] = ACT_PREV_ITEM;
        actionMatrix[LAYER_LIST][2] = ACT_NEXT_ITEM;
        actionMatrix[LAYER_LIST][3] = ACT_CONFIRM_ITEM;
        actionMatrix[LAYER_LIST][0] = ACT_BACK_MAIN;

        // 第 2 層：單一活動操作層按鍵對應（同樣共用 1, 2, 3, 4, 0）
        actionMatrix[LAYER_ACTION][1] = ACT_VIEW_DETAIL;
        actionMatrix[LAYER_ACTION][2] = ACT_REGISTER;
        actionMatrix[LAYER_ACTION][3] = ACT_CANCEL;
        actionMatrix[LAYER_ACTION][4] = ACT_VIEW_STUDENTS;
        actionMatrix[LAYER_ACTION][0] = ACT_BACK_LIST;

        // ==========================================
        // 主迴圈
        // ==========================================
        while (running) {
            clear(); // 每次重繪選單前才清畫面
            showMenu(service);

            int choice = readInt(scanner, "請輸入選項：");

            // 查矩陣取得對應動作
            int action = ACT_INVALID;
            if (choice >= 0 && choice < actionMatrix[currentLayer].length) {
                action = actionMatrix[currentLayer][choice];
            }

            // 執行該動作
            executeAction(action, scanner, clubs, students, service);
        }

        scanner.close();
    }

    // 依目前層級顯示對應選單
    private static void showMenu(ActivityService service) {
        if (currentLayer == LAYER_MAIN) {
            System.out.println("=== 校園社團活動資訊與報名平台 [主選單] ===");
            System.out.println("目前學生：" + currentStudent.getName() + "（" + currentStudent.getStudentId() + "）");
            System.out.println("1. 瀏覽與選擇活動（進入活動列表）");
            System.out.println("2. 依活動名稱搜尋");
            System.out.println("3. 依社團搜尋");
            System.out.println("4. 查看自己已報名的活動");
            System.out.println("5. 切換學生");
            System.out.println("6. 發布活動");
            System.out.println("0. 離開系統");

        } else if (currentLayer == LAYER_LIST) {
            service.displayAll();
            System.out.println("\n=== [活動選擇層] ===");
            System.out.println("1. 上一個活動");
            System.out.println("2. 下一個活動");
            System.out.println("3. 確認選定此活動（進入操作選單）");
            System.out.println("0. 返回主選單");

        } else if (currentLayer == LAYER_ACTION) {
            System.out.println("=== [活動操作層] ===");
            System.out.println("目前學生：" + currentStudent.getName() + "（" + currentStudent.getStudentId() + "）");
            System.out.println("已選活動：【" + selectedActivity.getTitle() + "】");
            System.out.println("1. 查看活動詳細資訊");
            System.out.println("2. 報名此活動");
            System.out.println("3. 取消報名此活動");
            System.out.println("4. 查看此活動報名名單");
            System.out.println("0. 返回活動列表");
        }
    }

    // 執行動作（純顯示資訊的動作會呼叫 pause 停住畫面）
    private static void executeAction(
            int action,
            Scanner scanner,
            ArrayList<Club> clubs,
            ArrayList<Student> students,
            ActivityService service) throws IOException, InterruptedException {

        if (action == ACT_INVALID) {
            System.out.println("無效選項，請重新輸入。");
            pause(scanner);
            return;
        }

        // --- 第 0 層動作 ---
        if (action == ACT_EXIT) {
            running = false;
        } else if (action == ACT_GOTO_LIST) {
            if (service.getActivityCount() == 0) {
                System.out.println("目前沒有任何活動。");
                pause(scanner);
            } else {
                service.resetCursor();
                currentLayer = LAYER_LIST;
            }
        } else if (action == ACT_SEARCH_KEYWORD) {
            clear();
            String keyword = readText(scanner, "請輸入活動名稱關鍵字：");
            service.searchByKeyword(keyword);
            pause(scanner);
        } else if (action == ACT_SEARCH_CLUB) {
            clear();
            Club club = selectClub(scanner, clubs);
            if (club != null) {
                service.searchByClub(club.getClubId());
            }
            pause(scanner);
        } else if (action == ACT_MY_ACTIVITIES) {
            clear();
            service.displayStudentActivities(currentStudent);
            pause(scanner);
        } else if (action == ACT_SWITCH_STUDENT) {
            clear();
            Student selected = selectStudent(scanner, students);
            if (selected != null) {
                currentStudent = selected;
                System.out.println("已切換為：" + currentStudent.getName());
            }
            pause(scanner);
        } else if (action == ACT_PUBLISH) {
            clear();
            publishActivity(scanner, clubs, service);
            pause(scanner);

        // --- 第 1 層動作（導航操作不暫停，保持流暢）---
        } else if (action == ACT_PREV_ITEM) {
            service.up();
        } else if (action == ACT_NEXT_ITEM) {
            service.down();
        } else if (action == ACT_CONFIRM_ITEM) {
            selectedActivity = service.getSelectedActivity();
            if (selectedActivity != null) {
                currentLayer = LAYER_ACTION;
            }
        } else if (action == ACT_BACK_MAIN) {
            currentLayer = LAYER_MAIN;

        // --- 第 2 層動作 ---
        } else if (action == ACT_VIEW_DETAIL) {
            clear();
            selectedActivity.displayInfo();
            pause(scanner);
        } else if (action == ACT_REGISTER) {
            System.out.println(selectedActivity.register(currentStudent));
            pause(scanner);
        } else if (action == ACT_CANCEL) {
            System.out.println(selectedActivity.cancel(currentStudent));
            pause(scanner);
        } else if (action == ACT_VIEW_STUDENTS) {
            clear();
            selectedActivity.displayRegisteredStudents();
            pause(scanner);
        } else if (action == ACT_BACK_LIST) {
            selectedActivity = null;
            currentLayer = LAYER_LIST;
        }
    }

    // 暫停畫面，等待使用者按 Enter 鍵
    private static void pause(Scanner scanner) {
        System.out.print("\n按 Enter 鍵繼續......");
        scanner.nextLine();
    }

    // 讀取整數，並清除該行剩餘內容及換行
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int number = scanner.nextInt();
                scanner.nextLine();
                return number;
            }
            System.out.println("請輸入整數。");
            scanner.nextLine();
        }
    }

    // 讀取一整行文字，不接受空白輸入
    private static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("輸入不可空白。");
        }
    }

    private static Club selectClub(Scanner scanner, ArrayList<Club> clubs) {
        System.out.println("【社團清單】");
        for (Club club : clubs) {
            System.out.println(club.getClubId() + "：" + club.getName());
        }
        String clubId = readText(scanner, "請輸入社團編號：");
        for (Club club : clubs) {
            if (club.getClubId().equals(clubId)) {
                return club;
            }
        }
        System.out.println("找不到此社團。");
        return null;
    }

    private static Student selectStudent(Scanner scanner, ArrayList<Student> students) {
        System.out.println("【學生清單】");
        for (Student student : students) {
            System.out.println(student.getStudentId() + "：" + student.getName());
        }
        String studentId = readText(scanner, "請輸入學號：");
        for (Student student : students) {
            if (student.getStudentId().equals(studentId)) {
                return student;
            }
        }
        System.out.println("找不到此學生，保留原本身分。");
        return null;
    }

    private static void publishActivity(
            Scanner scanner,
            ArrayList<Club> clubs,
            ActivityService service) {
        Club organizer = selectClub(scanner, clubs);
        if (organizer == null) {
            return;
        }
        String activityId = readText(scanner, "新活動編號：");
        if (service.findById(activityId) != null) {
            System.out.println("發布失敗：活動編號已存在。");
            return;
        }
        String title = readText(scanner, "活動名稱：");
        String dateTime = readText(scanner, "活動時間：");
        String location = readText(scanner, "活動地點：");
        String description = readText(scanner, "活動介紹：");

        int capacity = readInt(scanner, "報名人數上限：");
        while (capacity <= 0) {
            System.out.println("名額必須大於 0。");
            capacity = readInt(scanner, "請重新輸入人數上限：");
        }

        Activity activity = new Activity(
            activityId, title, organizer, dateTime, location, description, capacity
        );

        if (service.addActivity(activity)) {
            System.out.println("活動發布成功！");
        } else {
            System.out.println("發布失敗：活動編號已存在。");
        }
    }

    // 讀取三個資料檔，建立物件
    private static void loadData(
            ArrayList<Club> clubs,
            ArrayList<Student> students,
            ActivityService service) throws IOException {
        for (String[] data : readRows("data/clubs.txt", 2)) {
            if (findClubById(clubs, data[0]) != null) {
                throw new IllegalArgumentException("clubs.txt 社團編號重複：" + data[0]);
            }
            clubs.add(new Club(data[0], data[1]));
        }

        for (String[] data : readRows("data/students.txt", 2)) {
            for (Student student : students) {
                if (student.getStudentId().equals(data[0])) {
                    throw new IllegalArgumentException("students.txt 學號重複：" + data[0]);
                }
            }
            students.add(new Student(data[0], data[1]));
        }

        if (clubs.isEmpty() || students.isEmpty()) {
            throw new IllegalArgumentException("至少需要一個社團和一位學生。");
        }

        for (String[] data : readRows("data/activities.txt", 7)) {
            Club organizer = findClubById(clubs, data[2]);
            if (organizer == null) {
                throw new IllegalArgumentException("活動 " + data[0] + " 的主辦社團不存在：" + data[2]);
            }
            int capacity;
            try {
                capacity = Integer.parseInt(data[6]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("活動 " + data[0] + " 的名額必須是整數。");
            }
            if (capacity <= 0) {
                throw new IllegalArgumentException("活動 " + data[0] + " 的名額必須大於 0。");
            }
            Activity activity = new Activity(
                data[0], data[1], organizer, data[3], data[4], data[5], capacity
            );
            if (!service.addActivity(activity)) {
                throw new IllegalArgumentException("activities.txt 活動編號重複：" + data[0]);
            }
        }
    }

    private static void clear() throws IOException, InterruptedException {
        new ProcessBuilder("powershell", "-Command", "Clear-Host").inheritIO().start().waitFor();
    }

    // 依社團編號找出原本的 Club 物件
    private static Club findClubById(ArrayList<Club> clubs, String clubId) {
        for (Club club : clubs) {
            if (club.getClubId().equals(clubId)) {
                return club;
            }
        }
        return null;
    }

    // 讀取 UTF-8 檔案，依 | 分割欄位
    private static ArrayList<String[]> readRows(
            String path, int expectedColumns) throws IOException {
        ArrayList<String[]> rows = new ArrayList<>();
        File file = new File(path);
        if (!file.isFile()) {
            throw new IOException("找不到檔案：" + file.getAbsolutePath());
        }
        try (Scanner fileScanner = new Scanner(file, "UTF-8")) {
            int lineNumber = 0;
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] data = line.split("\\|", -1);
                if (data.length != expectedColumns) {
                    throw new IllegalArgumentException(
                        path + " 第 " + lineNumber + " 行應有 " + expectedColumns + " 個欄位。"
                    );
                }
                for (int i = 0; i < data.length; i++) {
                    data[i] = data[i].trim();
                    if (data[i].isEmpty()) {
                        throw new IllegalArgumentException(
                            path + " 第 " + lineNumber + " 行有空白欄位，尚未確定的資料請填「待公告」。"
                        );
                    }
                }
                rows.add(data);
            }
            if (fileScanner.ioException() != null) {
                throw fileScanner.ioException();
            }
        }
        return rows;
    }
}