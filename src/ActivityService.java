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

    // Get the activity selected by the cursor.
    public Activity getSelectedActivity() {
        if (activities.isEmpty()) {
            return null;
        }
        chosen = (chosen % activities.size() + activities.size()) % activities.size();
        return activities.get(chosen);
    }

    // Reset the cursor to the first activity.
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
        System.out.println("\n[All activities]");

        if (activities.isEmpty()) {
            System.out.println("No activities are currently available.");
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
        System.out.println("\n[Activity title search results]");
        boolean found = false;

        //Concept: enhanced for loop.

        for (Activity activity : activities) {
            if (activity.getTitle().contains(keyword)) {
                activity.displaySummary(false);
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
                activity.displaySummary(false);
                found = true;
            }
        }

        if (!found) {
            System.out.println("This club has no activities at present.");
        }
    }

    public void displayStudentActivities(Student student) {
        System.out.println("\n[" + student.getName() + "'s registered activities]");
        boolean found = false;

        for (Activity activity : activities) {
            if (activity.isRegistered(student)) {
                activity.displaySummary(false);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No activities registered yet.");
        }
    }
}