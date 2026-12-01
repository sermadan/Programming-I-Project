import java.util.ArrayList;

public class Activity {

    private String activityId;
    private String title;
    private Club organizer;
    private String dateTime;
    private String location;
    private String description;
    private int capacity;

    private ArrayList<Student> registeredStudents;

    // 簡易建構子：時間與地點尚未確定時使用
    public Activity(String activityId, String title,
                    Club organizer, int capacity) {

        this(activityId, title, organizer,
             "待公告", "待公告", "暫無介紹", capacity);
    }

    // 完整建構子
    public Activity(String activityId, String title,
                    Club organizer, String dateTime,
                    String location, String description,
                    int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException("名額必須大於 0");
        }

        this.activityId = activityId;
        this.title = title;
        this.organizer = organizer;
        this.dateTime = dateTime;
        this.location = location;
        this.description = description;
        this.capacity = capacity;

        registeredStudents = new ArrayList<>();
    }

    public String getActivityId() {
        return activityId;
    }

    public String getTitle() {
        return title;
    }

    public Club getOrganizer() {
        return organizer;
    }

    public int getRemainingSeats() {
        return capacity - registeredStudents.size();
    }

    public boolean isRegistered(Student student) {

        for (Student registered : registeredStudents) {

            if (registered.getStudentId()
                          .equals(student.getStudentId())) {
                return true;
            }
        }

        return false;
    }

    public String register(Student student) {

        if (isRegistered(student)) {
            return "報名失敗：你已經報名這場活動。";
        }

        if (registeredStudents.size() >= capacity) {
            return "報名失敗：活動已額滿。";
        }

        registeredStudents.add(student);

        return "報名成功：" + title;
    }

    public String cancel(Student student) {

        for (int i = 0; i < registeredStudents.size(); i++) {

            Student registered = registeredStudents.get(i);

            if (registered.getStudentId()
                          .equals(student.getStudentId())) {

                registeredStudents.remove(i);

                return "取消成功：" + title;
            }
        }

        return "取消失敗：你尚未報名這場活動。";
    }

    // 清單中顯示的簡短資訊
    public void displaySummary(boolean chosen) {

        //[觀念] 用了三元運算子

        System.out.println(" " + (chosen ? ">" : " ") + " " + 
            activityId + " | " + title
            + " | 主辦：" + organizer.getName()
            + " | 剩餘名額：" + getRemainingSeats()
        );
    }

    // 單一活動的詳細資訊
    public void displayInfo() {

        System.out.println("\n--------------------");
        System.out.println("活動編號：" + activityId);
        System.out.println("活動名稱：" + title);
        System.out.println("主辦社團：" + organizer.getName());
        System.out.println("時間：" + dateTime);
        System.out.println("地點：" + location);
        System.out.println("介紹：" + description);
        System.out.println("人數上限：" + capacity);
        System.out.println("已報名人數：" + registeredStudents.size());
        System.out.println("剩餘名額：" + getRemainingSeats());
        System.out.println("--------------------");
    }

    public void displayRegisteredStudents() {

        System.out.println("\n【" + title + "－報名名單】");

        if (registeredStudents.isEmpty()) {
            System.out.println("目前沒有人報名。");
            return;
        }

        for (Student student : registeredStudents) {

            System.out.println(
                student.getStudentId() + "：" + student.getName()
            );
        }
    }
}