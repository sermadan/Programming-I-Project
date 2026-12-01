import java.util.ArrayList;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;

public class Test {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        ArrayList<Club> clubs = new ArrayList<>();
        ArrayList<Student> students = new ArrayList<>();

        ActivityService service = new ActivityService();
        
        try {
            loadData(clubs, students, service);

            System.out.println("資料載入成功！");
            System.out.println("社團數：" + clubs.size());
            System.out.println("學生數：" + students.size());

        } catch (IOException | IllegalArgumentException e) {
            System.out.println("資料載入失敗：" + e.getMessage());
            scanner.close();
            return;
        }

        
        Student currentStudent = students.get(0);
        boolean running = true;

        while (running) {

            System.out.println(
                "\n=== 校園社團活動資訊與報名平台 ==="
            );

            System.out.println(
                "目前學生：" + currentStudent.getName()
                + "（" + currentStudent.getStudentId() + "）"
            );

            System.out.println("1. 瀏覽所有活動");
            System.out.println("2. 查看活動詳細資訊");
            System.out.println("3. 依活動名稱搜尋");
            System.out.println("4. 依社團搜尋");
            System.out.println("5. 報名活動");
            System.out.println("6. 取消報名");
            System.out.println("7. 查看自己已報名的活動");
            System.out.println("8. 切換學生");
            System.out.println("9. 發布活動");
            System.out.println("10. 查看活動報名名單");
            System.out.println("0. 離開");

            int choice = readInt(scanner, "請輸入選項：");

            switch (choice) {

                case 1: {
                    service.displayAll();
                    break;
                }

                case 2: {
                    Activity activity = selectActivity(scanner, service);

                    if (activity != null) {
                        activity.displayInfo();
                    }

                    break;
                }

                case 3: {
                    String keyword = readText(
                        scanner, "請輸入活動名稱關鍵字："
                    );

                    service.searchByKeyword(keyword);
                    break;
                }

                case 4: {
                    Club club = selectClub(scanner, clubs);

                    if (club != null) {
                        service.searchByClub(club.getClubId());
                    }

                    break;
                }

                case 5: {
                    Activity activity = selectActivity(scanner, service);

                    if (activity != null) {
                        System.out.println(
                            activity.register(currentStudent)
                        );
                    }

                    break;
                }

                case 6: {
                    Activity activity = selectActivity(scanner, service);

                    if (activity != null) {
                        System.out.println(
                            activity.cancel(currentStudent)
                        );
                    }

                    break;
                }

                case 7: {
                    service.displayStudentActivities(currentStudent);
                    break;
                }

                case 8: {
                    Student selected = selectStudent(scanner, students);

                    if (selected != null) {
                        currentStudent = selected;

                        System.out.println(
                            "已切換為：" + currentStudent.getName()
                        );
                    }

                    break;
                }

                case 9: {
                    publishActivity(scanner, clubs, service);
                    break;
                }

                case 10: {
                    Activity activity = selectActivity(scanner, service);

                    if (activity != null) {
                        activity.displayRegisteredStudents();
                    }

                    break;
                }

                case 0: {
                    running = false;
                    System.out.println("謝謝使用！");
                    break;
                }

                default: {
                    System.out.println("無效選項，請重新輸入。");
                }
            }
        }

        scanner.close();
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

    private static Activity selectActivity(
            Scanner scanner, ActivityService service) {

        String activityId = readText(scanner, "請輸入活動編號：");

        Activity activity = service.findById(activityId);

        if (activity == null) {
            System.out.println("找不到此活動。");
        }

        return activity;
    }

    private static Club selectClub(
            Scanner scanner, ArrayList<Club> clubs) {

        System.out.println("\n【社團清單】");

        for (Club club : clubs) {
            System.out.println(
                club.getClubId() + "：" + club.getName()
            );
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

    private static Student selectStudent(
            Scanner scanner, ArrayList<Student> students) {

        System.out.println("\n【學生清單】");

        for (Student student : students) {
            System.out.println(
                student.getStudentId() + "：" + student.getName()
            );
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
            activityId,
            title,
            organizer,
            dateTime,
            location,
            description,
            capacity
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

        // 1. 先讀社團
        for (String[] data : readRows("data/clubs.txt", 2)) {

            if (findClubById(clubs, data[0]) != null) {
                throw new IllegalArgumentException(
                    "clubs.txt 社團編號重複：" + data[0]
                );
            }

            clubs.add(new Club(data[0], data[1]));
        }

        // 2. 再讀學生
        for (String[] data : readRows("data/students.txt", 2)) {

            for (Student student : students) {

                if (student.getStudentId().equals(data[0])) {
                    throw new IllegalArgumentException(
                        "students.txt 學號重複：" + data[0]
                    );
                }
            }

            students.add(new Student(data[0], data[1]));
        }

        if (clubs.isEmpty() || students.isEmpty()) {
            throw new IllegalArgumentException(
                "至少需要一個社團和一位學生。"
            );
        }

        // 3. 最後讀活動，依社團編號連到主辦社團
        for (String[] data : readRows("data/activities.txt", 7)) {

            Club organizer = findClubById(clubs, data[2]);

            if (organizer == null) {
                throw new IllegalArgumentException(
                    "活動 " + data[0]
                    + " 的主辦社團不存在：" + data[2]
                );
            }

            int capacity;

            try {
                capacity = Integer.parseInt(data[6]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                    "活動 " + data[0] + " 的名額必須是整數。"
                );
            }

            if (capacity <= 0) {
                throw new IllegalArgumentException(
                    "活動 " + data[0] + " 的名額必須大於 0。"
                );
            }

            Activity activity = new Activity(
                data[0],      // 活動編號
                data[1],      // 活動名稱
                organizer,    // 主辦社團物件
                data[3],      // 時間
                data[4],      // 地點
                data[5],      // 介紹
                capacity      // 名額
            );

            if (!service.addActivity(activity)) {
                throw new IllegalArgumentException(
                    "activities.txt 活動編號重複：" + data[0]
                );
            }
        }
    }

    // 依社團編號找出原本的 Club 物件
    private static Club findClubById(
            ArrayList<Club> clubs, String clubId) {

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
            throw new IOException(
                "找不到檔案：" + file.getAbsolutePath()
            );
        }

        try (Scanner fileScanner = new Scanner(file, "UTF-8")) {

            int lineNumber = 0;

            while (fileScanner.hasNextLine()) {

                String line = fileScanner.nextLine();
                lineNumber++;

                // 處理部分文字編輯器加入的 UTF-8 BOM
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }

                line = line.trim();

                // 空白行略過
                if (line.isEmpty()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (data.length != expectedColumns) {
                    throw new IllegalArgumentException(
                        path + " 第 " + lineNumber
                        + " 行應有 " + expectedColumns + " 個欄位。"
                    );
                }

                for (int i = 0; i < data.length; i++) {

                    data[i] = data[i].trim();

                    if (data[i].isEmpty()) {
                        throw new IllegalArgumentException(
                            path + " 第 " + lineNumber
                            + " 行有空白欄位，尚未確定的資料請填「待公告」。"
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