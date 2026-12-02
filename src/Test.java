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

            System.out.println("Data loaded successfully!");
            System.out.println("Clubs: " + clubs.size());
            System.out.println("Students: " + students.size());

        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Failed to load data: " + e.getMessage());
            scanner.close();
            return;
        }

        
        Student currentStudent = students.get(0);
        boolean running = true;

        while (running) {

            System.out.println(
                "\n=== Campus Club Activities and Registration Platform ==="
            );

            System.out.println(
                "Current student: " + currentStudent.getName()
                + " (" + currentStudent.getStudentId() + ")"
            );

            System.out.println("1. Browse all activities");
            System.out.println("2. View activity details");
            System.out.println("3. Search by activity title");
            System.out.println("4. Search by club");
            System.out.println("5. Register for an activity");
            System.out.println("6. Cancel registration");
            System.out.println("7. View my registrations");
            System.out.println("8. Switch student");
            System.out.println("9. Publish an activity");
            System.out.println("10. View registered students");
            System.out.println("0. Exit");

            int choice = readInt(scanner, "Enter an option: ");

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
                        scanner, "Enter a keyword from the activity title: "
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
                            "Switched to: " + currentStudent.getName()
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
                    System.out.println("Thank you for using the platform!");
                    break;
                }

                default: {
                    System.out.println("Invalid option. Please try again.");
                }
            }
        }

        scanner.close();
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

    private static Activity selectActivity(
            Scanner scanner, ActivityService service) {

        String activityId = readText(scanner, "Enter an activity ID: ");

        Activity activity = service.findById(activityId);

        if (activity == null) {
            System.out.println("Activity not found.");
        }

        return activity;
    }

    private static Club selectClub(
            Scanner scanner, ArrayList<Club> clubs) {

        System.out.println("\n[Club list]");

        for (Club club : clubs) {
            System.out.println(
                club.getClubId() + ": " + club.getName()
            );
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

    private static Student selectStudent(
            Scanner scanner, ArrayList<Student> students) {

        System.out.println("\n[Student list]");

        for (Student student : students) {
            System.out.println(
                student.getStudentId() + ": " + student.getName()
            );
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
            activityId,
            title,
            organizer,
            dateTime,
            location,
            description,
            capacity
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

        // 1. Load clubs first.
        for (String[] data : readRows("data/clubs.txt", 2)) {

            if (findClubById(clubs, data[0]) != null) {
                throw new IllegalArgumentException(
                    "clubs.txt contains a duplicate club ID: " + data[0]
                );
            }

            clubs.add(new Club(data[0], data[1]));
        }

        // 2. Load students next.
        for (String[] data : readRows("data/students.txt", 2)) {

            for (Student student : students) {

                if (student.getStudentId().equals(data[0])) {
                    throw new IllegalArgumentException(
                        "students.txt contains a duplicate student ID: " + data[0]
                    );
                }
            }

            students.add(new Student(data[0], data[1]));
        }

        if (clubs.isEmpty() || students.isEmpty()) {
            throw new IllegalArgumentException(
                "At least one club and one student are required."
            );
        }

        // 3. Load activities and link each organizer by club ID.
        for (String[] data : readRows("data/activities.txt", 7)) {

            Club organizer = findClubById(clubs, data[2]);

            if (organizer == null) {
                throw new IllegalArgumentException(
                    "Activity " + data[0]
                    + " has an unknown organizer club ID: " + data[2]
                );
            }

            int capacity;

            try {
                capacity = Integer.parseInt(data[6]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                    "Activity " + data[0] + " must have an integer capacity."
                );
            }

            if (capacity <= 0) {
                throw new IllegalArgumentException(
                    "Activity " + data[0] + " must have a capacity greater than 0."
                );
            }

            Activity activity = new Activity(
                data[0],      // Activity ID
                data[1],      // Activity title
                organizer,    // Organizer Club object
                data[3],      // Date and time
                data[4],      // Location
                data[5],      // Description
                capacity      // Capacity
            );

            if (!service.addActivity(activity)) {
                throw new IllegalArgumentException(
                    "activities.txt contains a duplicate activity ID: " + data[0]
                );
            }
        }
    }

    // Find the existing Club object by club ID.
    private static Club findClubById(
            ArrayList<Club> clubs, String clubId) {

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
            throw new IOException(
                "File not found: " + file.getAbsolutePath()
            );
        }

        try (Scanner fileScanner = new Scanner(file, "UTF-8")) {

            int lineNumber = 0;

            while (fileScanner.hasNextLine()) {

                String line = fileScanner.nextLine();
                lineNumber++;

                // Remove a UTF-8 BOM added by some text editors.
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }

                line = line.trim();

                // Skip blank lines.
                if (line.isEmpty()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (data.length != expectedColumns) {
                    throw new IllegalArgumentException(
                        path + " at line " + lineNumber
                        + " must contain " + expectedColumns + " fields."
                    );
                }

                for (int i = 0; i < data.length; i++) {

                    data[i] = data[i].trim();

                    if (data[i].isEmpty()) {
                        throw new IllegalArgumentException(
                            path + " at line " + lineNumber
                            + " contains a blank field. Use 'TBA' for details not yet available."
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
