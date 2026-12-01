import java.util.ArrayList;

public class ActivityService {

    private ArrayList<Activity> activities;
    private int chosen = 0;

    public ActivityService() {
        activities = new ArrayList<>();
    }

    public int getActivityCount() {
        return activities.size();
    }

    public Activity getActivityAt(int index) {
        if (index < 0 || index >= activities.size()) {
            return null;
        }
        return activities.get(index);
    }

    // 取得目前游標選中的活動
    public Activity getSelectedActivity() {
        if (activities.isEmpty()) {
            return null;
        }
        chosen = (chosen % activities.size() + activities.size()) % activities.size();
        return activities.get(chosen);
    }

    // 重設游標回到第一筆
    public void resetCursor() {
        chosen = 0;
    }

    public boolean addActivity(Activity activity) {
        if (findById(activity.getActivityId()) != null) {
            return false;
        }
        activities.add(activity);
        return true;
    }

    public Activity findById(String activityId) {
        for (Activity activity : activities) {
            if (activity.getActivityId().equals(activityId)) {
                return activity;
            }
        }
        return null;
    }

    public void displayAll() {
        System.out.println("\n【所有活動】");

        if (activities.isEmpty()) {
            System.out.println("目前沒有活動。");
            return;
        }

        chosen = (chosen % activities.size() + activities.size()) % activities.size();

        for (int i = 0; i < activities.size(); i++) {
            activities.get(i).displaySummary(i == chosen);
        }
    }

    public void up() {
        if (activities.isEmpty()) return;
        chosen = (chosen - 1 + activities.size()) % activities.size();
    }

    public void down() {
        if (activities.isEmpty()) return;
        chosen = (chosen + 1) % activities.size();
    }

    public void searchByKeyword(String keyword) {
        System.out.println("\n【活動名稱搜尋結果】");
        boolean found = false;

        //[觀念] 用了For each loop

        for (Activity activity : activities) {
            if (activity.getTitle().contains(keyword)) {
                activity.displaySummary(false);
                found = true;
            }
        }

        if (!found) {
            System.out.println("找不到符合的活動。");
        }
    }

    public void searchByClub(String clubId) {
        System.out.println("\n【社團活動清單】");
        boolean found = false;

        for (Activity activity : activities) {
            if (activity.getOrganizer().getClubId().equals(clubId)) {
                activity.displaySummary(false);
                found = true;
            }
        }

        if (!found) {
            System.out.println("此社團目前沒有活動。");
        }
    }

    public void displayStudentActivities(Student student) {
        System.out.println("\n【" + student.getName() + "已報名的活動】");
        boolean found = false;

        for (Activity activity : activities) {
            if (activity.isRegistered(student)) {
                activity.displaySummary(false);
                found = true;
            }
        }

        if (!found) {
            System.out.println("目前沒有報名任何活動。");
        }
    }
}