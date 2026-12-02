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

        System.out.println("\n[All activities]");

        if (activities.isEmpty()) {
            System.out.println("No activities are currently available.");
            return;
        }

        for (Activity activity : activities) {
            activity.displaySummary();
        }
    }

    public void searchByKeyword(String keyword) {

        System.out.println("\n[Activity title search results]");

        boolean found = false;

        for (Activity activity : activities) {

            if (activity.getTitle().contains(keyword)) {
                activity.displaySummary();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching activities found.");
        }
    }

    public void searchByClub(String clubId) {

        System.out.println("\n[Club activities]");

        boolean found = false;

        for (Activity activity : activities) {

            if (activity.getOrganizer().getClubId().equals(clubId)) {
                activity.displaySummary();
                found = true;
            }
        }

        if (!found) {
            System.out.println("This club has no activities at present.");
        }
    }

    public void displayStudentActivities(Student student) {

        System.out.println(
            "\n[" + student.getName() + "'s registered activities]"
        );

        boolean found = false;

        for (Activity activity : activities) {

            if (activity.isRegistered(student)) {
                activity.displaySummary();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No activities registered yet.");
        }
    }
}
