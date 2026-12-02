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

    // Convenience constructor for activities whose time and location are not yet available.
    public Activity(String activityId, String title,
                    Club organizer, int capacity) {

        this(activityId, title, organizer,
             "TBA", "TBA", "No description available", capacity);
    }

    // Full constructor
    public Activity(String activityId, String title,
                    Club organizer, String dateTime,
                    String location, String description,
                    int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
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
            return "Registration failed: you are already registered for this activity.";
        }

        if (registeredStudents.size() >= capacity) {
            return "Registration failed: this activity is full.";
        }

        registeredStudents.add(student);

        return "Registration successful: " + title;
    }

    public String cancel(Student student) {

        for (int i = 0; i < registeredStudents.size(); i++) {

            Student registered = registeredStudents.get(i);

            if (registered.getStudentId()
                          .equals(student.getStudentId())) {

                registeredStudents.remove(i);

                return "Cancellation successful: " + title;
            }
        }

        return "Cancellation failed: you are not registered for this activity.";
    }

    // Display a brief summary in an activity list.
    public void displaySummary(boolean chosen) {

        //Concept: ternary operator.

        System.out.println(" " + (chosen ? ">" : " ") + " " + 
            activityId + " | " + title
            + " | Organizer: " + organizer.getName()
            + " | Remaining seats: " + getRemainingSeats()
        );
    }

    // Display details for one activity.
    public void displayInfo() {

        System.out.println("\n--------------------");
        System.out.println("Activity ID: " + activityId);
        System.out.println("Activity title: " + title);
        System.out.println("Organizing club: " + organizer.getName());
        System.out.println("Date and time: " + dateTime);
        System.out.println("Location: " + location);
        System.out.println("Description: " + description);
        System.out.println("Capacity: " + capacity);
        System.out.println("Registered students: " + registeredStudents.size());
        System.out.println("Remaining seats: " + getRemainingSeats());
        System.out.println("--------------------");
    }

    public void displayRegisteredStudents() {

        System.out.println("\n[" + title + " - Registered students]");

        if (registeredStudents.isEmpty()) {
            System.out.println("No students have registered yet.");
            return;
        }

        for (Student student : registeredStudents) {

            System.out.println(
                student.getStudentId() + ": " + student.getName()
            );
        }
    }
}