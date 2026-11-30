import java.util.ArrayList;

public class ActivityService {

    private ArrayList<Activity> activities;

    public ActivityService() {
        activities = new ArrayList<>();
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

        for (Activity activity : activities) {
            activity.displaySummary();
        }
    }

    public void searchByKeyword(String keyword) {

        System.out.println("\n【活動名稱搜尋結果】");

        boolean found = false;

        for (Activity activity : activities) {

            if (activity.getTitle().contains(keyword)) {
                activity.displaySummary();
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
                activity.displaySummary();
                found = true;
            }
        }

        if (!found) {
            System.out.println("此社團目前沒有活動。");
        }
    }

    public void displayStudentActivities(Student student) {

        System.out.println(
            "\n【" + student.getName() + "已報名的活動】"
        );

        boolean found = false;

        for (Activity activity : activities) {

            if (activity.isRegistered(student)) {
                activity.displaySummary();
                found = true;
            }
        }

        if (!found) {
            System.out.println("目前沒有報名任何活動。");
        }
    }
}