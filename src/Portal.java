import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Portal {

    // 1. Menu layers (matrix rows).
    private static final int LAYER_MAIN = 0;    // Layer 0: main menu.
    private static final int LAYER_LIST = 1;    // Layer 1: activity selection.
    private static final int LAYER_ACTION = 2;  // Layer 2: actions for the selected activity.

    // 2. Action codes stored in the matrix; 0 means an invalid option.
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

    // 3. System state variables.
    private static int currentLayer = LAYER_MAIN;
    private static boolean running = true;
    private static Student currentStudent;
    private static Activity selectedActivity = null;

    public static void main(String[] args)  {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Club> clubs = new ArrayList<>();
        ArrayList<Student> students = new ArrayList<>();
        ActivityService service = new ActivityService();

        try {
            loadData(clubs, students, service);
            System.out.println("Data loaded successfully!");
            System.out.println("Clubs: " + clubs.size());
            System.out.println("Students: " + students.size());
            pause(scanner);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Failed to load data: " + e.getMessage());
            scanner.close();
            return;
        }

        currentStudent = students.get(0);

        // ==========================================
        // Build the action matrix: actionMatrix[current layer][input number].
        // ==========================================
        int[][] actionMatrix = new int[3][10];

        // Layer 0: main menu key mappings.
        actionMatrix[LAYER_MAIN][1] = ACT_GOTO_LIST;
        actionMatrix[LAYER_MAIN][2] = ACT_SEARCH_KEYWORD;
        actionMatrix[LAYER_MAIN][3] = ACT_SEARCH_CLUB;
        actionMatrix[LAYER_MAIN][4] = ACT_MY_ACTIVITIES;
        actionMatrix[LAYER_MAIN][5] = ACT_SWITCH_STUDENT;
        actionMatrix[LAYER_MAIN][6] = ACT_PUBLISH;
        actionMatrix[LAYER_MAIN][0] = ACT_EXIT;

        // Layer 1: activity list key mappings (1, 2, 3, 0).
        actionMatrix[LAYER_LIST][1] = ACT_PREV_ITEM;
        actionMatrix[LAYER_LIST][2] = ACT_NEXT_ITEM;
        actionMatrix[LAYER_LIST][3] = ACT_CONFIRM_ITEM;
        actionMatrix[LAYER_LIST][0] = ACT_BACK_MAIN;

        // Layer 2: activity action key mappings (1, 2, 3, 4, 0).
        actionMatrix[LAYER_ACTION][1] = ACT_VIEW_DETAIL;
        actionMatrix[LAYER_ACTION][2] = ACT_REGISTER;
        actionMatrix[LAYER_ACTION][3] = ACT_CANCEL;
        actionMatrix[LAYER_ACTION][4] = ACT_VIEW_STUDENTS;
        actionMatrix[LAYER_ACTION][0] = ACT_BACK_LIST;

        // ==========================================
        // Main loop.
        // ==========================================
        while (running) {
            clear(); // Separate each menu before displaying it.
            showMenu(service);

            int choice = readInt(scanner, "Enter an option: ");

            // Look up the corresponding action in the matrix.
            int action = ACT_INVALID;
            if (choice >= 0 && choice < actionMatrix[currentLayer].length) {
                action = actionMatrix[currentLayer][choice];
            }

            // Execute the action.
            executeAction(action, scanner, clubs, students, service);
        }

        scanner.close();
    }

    // Display the menu for the current layer.
    private static void showMenu(ActivityService service) {
        if (currentLayer == LAYER_MAIN) {
            System.out.println("=== Campus Club Activities and Registration Platform [Main Menu] ===");
            System.out.println("Current student: " + currentStudent.getName() + " (" + currentStudent.getStudentId() + ")");
            System.out.println("1. Browse and select activities (open activity list)");
            System.out.println("2. Search by activity title");
            System.out.println("3. Search by club");
            System.out.println("4. View my registrations");
            System.out.println("5. Switch student");
            System.out.println("6. Publish an activity");
            System.out.println("0. Exit");

        } else if (currentLayer == LAYER_LIST) {
            service.displayAll();
            System.out.println("\n=== [Activity Selection] ===");
            System.out.println("1. Previous activity");
            System.out.println("2. Next activity");
            System.out.println("3. Confirm selection (open activity actions)");
            System.out.println("0. Back to main menu");

        } else if (currentLayer == LAYER_ACTION) {
            System.out.println("=== [Activity Actions] ===");
            System.out.println("Current student: " + currentStudent.getName() + " (" + currentStudent.getStudentId() + ")");
            System.out.println("Selected activity: [" + selectedActivity.getTitle() + "]");
            System.out.println("1. View activity details");
            System.out.println("2. Register for this activity");
            System.out.println("3. Cancel registration for this activity");
            System.out.println("4. View registered students");
            System.out.println("0. Back to activity list");
        }
    }

    // Execute an action; information displays call pause to wait for input.
    private static void executeAction(
            int action,
            Scanner scanner,
            ArrayList<Club> clubs,
            ArrayList<Student> students,
            ActivityService service)  {

        if (action == ACT_INVALID) {
            System.out.println("Invalid option. Please try again.");
            pause(scanner);
            return;
        }

        // --- Layer 0 actions ---
        if (action == ACT_EXIT) {
            running = false;
        } else if (action == ACT_GOTO_LIST) {
            if (service.getActivityCount() == 0) {
                System.out.println("No activities are currently available.");
                pause(scanner);
            } else {
                service.resetCursor();
                currentLayer = LAYER_LIST;
            }
        } else if (action == ACT_SEARCH_KEYWORD) {
            clear();
            String keyword = readText(scanner, "Enter a keyword from the activity title: ");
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
                System.out.println("Switched to: " + currentStudent.getName());
            }
            pause(scanner);
        } else if (action == ACT_PUBLISH) {
            clear();
            publishActivity(scanner, clubs, service);
            pause(scanner);

        // --- Layer 1 actions (navigation does not pause)---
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

        // --- Layer 2 actions ---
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

    // Pause until the user presses Enter.
    private static void pause(Scanner scanner) {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    // Read an integer and consume the rest of the line, including the newline.
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int number = scanner.nextInt();
                scanner.nextLine();
                return number;
            }
            System.out.println("Please enter an integer.");
            scanner.nextLine();
        }
    }

    // Read a full line of text and reject blank input.
    private static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("Input cannot be blank.");
        }
    }

    private static Club selectClub(Scanner scanner, ArrayList<Club> clubs) {
        System.out.println("[Club list]");
        for (Club club : clubs) {
            System.out.println(club.getClubId() + ": " + club.getName());
        }
        String clubId = readText(scanner, "Enter a club ID: ");
        for (Club club : clubs) {
            if (club.getClubId().equals(clubId)) {
                return club;
            }
        }
        System.out.println("Club not found.");
        return null;
    }

    private static Student selectStudent(Scanner scanner, ArrayList<Student> students) {
        System.out.println("[Student list]");
        for (Student student : students) {
            System.out.println(student.getStudentId() + ": " + student.getName());
        }
        String studentId = readText(scanner, "Enter a student ID: ");
        for (Student student : students) {
            if (student.getStudentId().equals(studentId)) {
                return student;
            }
        }
        System.out.println("Student not found. The current student remains unchanged.");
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
        String activityId = readText(scanner, "New activity ID: ");
        if (service.findById(activityId) != null) {
            System.out.println("Failed to publish: the activity ID already exists.");
            return;
        }
        String title = readText(scanner, "Activity title: ");
        String dateTime = readText(scanner, "Activity date and time: ");
        String location = readText(scanner, "Activity location: ");
        String description = readText(scanner, "Activity description: ");

        int capacity = readInt(scanner, "Registration capacity: ");
        while (capacity <= 0) {
            System.out.println("Capacity must be greater than 0.");
            capacity = readInt(scanner, "Enter the capacity again: ");
        }

        Activity activity = new Activity(
            activityId, title, organizer, dateTime, location, description, capacity
        );

        if (service.addActivity(activity)) {
            System.out.println("Activity published successfully!");
        } else {
            System.out.println("Failed to publish: the activity ID already exists.");
        }
    }

    // Read the three data files and create objects.
    private static void loadData(
            ArrayList<Club> clubs,
            ArrayList<Student> students,
            ActivityService service) throws IOException {
        for (String[] data : readRows("data/clubs.txt", 2)) {
            if (findClubById(clubs, data[0]) != null) {
                throw new IllegalArgumentException("clubs.txt contains a duplicate club ID: " + data[0]);
            }
            clubs.add(new Club(data[0], data[1]));
        }

        for (String[] data : readRows("data/students.txt", 2)) {
            for (Student student : students) {
                if (student.getStudentId().equals(data[0])) {
                    throw new IllegalArgumentException("students.txt contains a duplicate student ID: " + data[0]);
                }
            }
            students.add(new Student(data[0], data[1]));
        }

        if (clubs.isEmpty() || students.isEmpty()) {
            throw new IllegalArgumentException("At least one club and one student are required.");
        }

        for (String[] data : readRows("data/activities.txt", 7)) {
            Club organizer = findClubById(clubs, data[2]);
            if (organizer == null) {
                throw new IllegalArgumentException("Activity " + data[0] + " has an unknown organizer club ID: " + data[2]);
            }
            int capacity;
            try {
                capacity = Integer.parseInt(data[6]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Activity " + data[0] + " must have an integer capacity.");
            }
            if (capacity <= 0) {
                throw new IllegalArgumentException("Activity " + data[0] + " must have a capacity greater than 0.");
            }
            Activity activity = new Activity(
                data[0], data[1], organizer, data[3], data[4], data[5], capacity
            );
            if (!service.addActivity(activity)) {
                throw new IllegalArgumentException("activities.txt contains a duplicate activity ID: " + data[0]);
            }
        }
    }

    private static void clear()  {
        // Use a separator in Eclipse and terminals on any operating system.
        System.out.println("\n============================================================\n");
    }

    // Find the existing Club object by club ID.
    private static Club findClubById(ArrayList<Club> clubs, String clubId) {
        for (Club club : clubs) {
            if (club.getClubId().equals(clubId)) {
                return club;
            }
        }
        return null;
    }

    // Read a UTF-8 file and split each row into fields using |.
    private static ArrayList<String[]> readRows(
            String path, int expectedColumns) throws IOException {
        ArrayList<String[]> rows = new ArrayList<>();
        File file = new File(path);
        if (!file.isFile()) {
            throw new IOException("File not found: " + file.getAbsolutePath());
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
                        path + " at line " + lineNumber + " must contain " + expectedColumns + " fields."
                    );
                }
                for (int i = 0; i < data.length; i++) {
                    data[i] = data[i].trim();
                    if (data[i].isEmpty()) {
                        throw new IllegalArgumentException(
                            path + " at line " + lineNumber + " contains a blank field. Use 'TBA' for details not yet available."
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