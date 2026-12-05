import java.util.Scanner;

public class Main {
    private static final RideSharingSystem system = new RideSharingSystem();
    private static final Scanner input = new Scanner(System.in);

    private static void printMenu() {
        System.out.println("\n1. List all riders.");
        System.out.println("2. Search for a rider by ID and show key comparisons.");
        System.out.println("3. Search for riders by home city.");
        System.out.println("4. List all rides alphabetically by pickup location.");
        System.out.println("5. Show the schedule of a rider or driver.");
        System.out.println("6. Show the size and height of all nine BST indexes.");
        System.out.println("7. Add a rider.");
        System.out.println("8. List rides within a pickup time range.");
        System.out.println("9. Find available drivers for a time slot.");
        System.out.println("10. Add a ride (private or shared).");
        System.out.println("11. Cancel a ride.");
        System.out.println("12. Remove a rider (including associated rides).");
        System.out.println("0. Exit the program.");
    }

    private static String read(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private static String required(String prompt) {
        String value = read(prompt);
        if (value.length() == 0)
            throw new IllegalArgumentException("A value is required");
        return value;
    }

    private static int number(String prompt) {
        return Integer.parseInt(required(prompt));
    }

    private static VehicleType vehicleType() {
        return VehicleType.valueOf(required("Vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN): ").toUpperCase());
    }

    private static IDateTime dateTime(String prompt) {
        String value = required(prompt);

        if (!value.matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}"))
            throw new IllegalArgumentException(
                    "Date/time must be MM/DD/YYYY HH:MM");

        String[] parts = value.split("[/: ]");

        return new DateTime(
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[3]),
                Integer.parseInt(parts[4]));
    }

    private static ITimeSlot timeSlot() {
        IDateTime start = dateTime("Pickup date/time (MM/DD/YYYY HH:MM): ");
        IDateTime end = dateTime("Drop-off date/time (MM/DD/YYYY HH:MM): ");
        return new TimeSlot(start, end);
    }

    private static void searchRider() {
        int id = number("Rider ID: ");

        IRider rider = system.searchRiderById(id);
        int comparisons = system.nbKeyCompRiderById(id);

        if (rider == null)
            System.out.println("Rider not found.");
        else
            System.out.println(rider);

        System.out.println("Number of key comparisons: " + comparisons);
    }

    private static void showSchedule() {
        String type = required("Person type (RIDER or DRIVER): ").toUpperCase();
        int id;
        IPerson person;

        if (type.equals("RIDER")){
            id = number("Person ID: ");
            person = system.searchRiderById(id);
        }
        else if (type.equals("DRIVER")){
            id = number("Person ID: ");
            person = system.searchDriverById(id);
        }
        else
            throw new IllegalArgumentException("Person type must be RIDER or DRIVER");

        if (person == null) {
            System.out.println("Person not found.");
            return;
        }

        printList(person.getSchedule().inOrder());
    }

    private static int minimumHeight(int size) {
        int height = 0;

        while (size > 0) {
            height++;
            size /= 2;
        }

        return height;
    }

    private static void showIndexStatistics() {
        System.out.printf("%-28s %8s %8s %15s%n",
                "Index", "Size", "Height", "Minimum Height");

        for (IndexName index : IndexName.values()) {
            int size = system.indexSize(index);
            int height = system.indexHeight(index);

            System.out.printf("%-28s %8d %8d %15d%n",
                    index, size, height, minimumHeight(size));
        }
    }

    private static void addRider() {
        int id = number("Rider ID: ");
        String name = required("Full name: ");
        String phone = required("Phone number (10 digits): ");
        String email = required("Email: ");
        String city = required("Home city: ");

        printResult(system.addRider(
                new Rider(id, name, email, phone, city)));
    }

    private static void searchRidesByTimeRange() {
        IDateTime from = dateTime("From (MM/DD/YYYY HH:MM): ");
        IDateTime to = dateTime("To (MM/DD/YYYY HH:MM): ");

        printList(system.searchRidesByPickupTimeRange(from, to));
    }

    private static void findAvailableDrivers() {
        VehicleType type = vehicleType();
        ITimeSlot slot = timeSlot();

        printList(system.findAvailableDrivers(slot, type));
    }

    private static void addRide() {
        String type = required("Ride type (PRIVATE or SHARED): ").toUpperCase();

        if (!type.equals("PRIVATE") && !type.equals("SHARED"))
            throw new IllegalArgumentException(
                    "Ride type must be PRIVATE or SHARED");

        String pickup = required("Pickup location: ");
        ITimeSlot slot = timeSlot();
        String dropoff = required("Drop-off location: ");

        int rideId;

        if (type.equals("PRIVATE")) {
            int riderId = number("Rider ID: ");
            int driverId = number("Driver ID: ");

            rideId = system.schedulePrivateRide(
                    pickup, dropoff, slot, riderId, driverId);

        } else {
            String[] ids = required(
                    "Rider IDs (at least two, separated by semicolons): ")
                    .split(";", -1);

            int[] riderIds = new int[ids.length];

            for (int i = 0; i < ids.length; i++)
                riderIds[i] = Integer.parseInt(ids[i].trim());

            int driverId = number("Driver ID: ");

            rideId = system.scheduleSharedRide(
                    pickup, dropoff, slot, riderIds, driverId);
        }

        if (rideId != -1)
            System.out.println("Ride scheduled successfully. Ride ID: " + rideId);
        else
            System.out.println("Operation failed (invalid, missing, or conflicting data).");
    }

    private static void cancelRide() {
        int rideId = number("Ride ID: ");
        printResult(system.cancelRide(rideId));
    }

    private static void removeRider() {
        int riderId = number("Rider ID: ");
        printResult(system.removeRider(riderId));
    }

    private static void printResult(boolean success) {
        if (success)
            System.out.println("Operation succeeded.");
        else
            System.out.println(
                    "Operation failed (invalid, duplicate, missing, or conflicting data).");
    }

    private static <T> void printList(LinkedList<T> list) {
        if (list.empty()) {
            System.out.println("No results.");
            return;
        }

        list.findFirst();

        while (true) {
            System.out.println(list.retrieve());

            if (list.last())
                break;

            System.out.println("----------------------------------------");
            list.findNext();
        }
    }

    public static void main(String[] args) {
        System.out.println("Welcome to KSU Ride Sharing System: KSUBER");
        System.out.println("Loading data from CSV files...");

        int riders = system.loadRidersFromCSV("Phase 2/riders_100.csv");
        if (riders == -1) {
            System.out.println("Failed to open riders_100.csv.");
            return;
        }
        System.out.println("Riders loaded: " + riders);

        int drivers = system.loadDriversFromCSV("Phase 2/drivers_30.csv");
        if (drivers == -1) {
            System.out.println("Failed to open drivers_30.csv.");
            return;
        }
        System.out.println("Drivers loaded: " + drivers);

        int rides = system.loadRidesFromCSV("Phase 2/rides_40.csv");
        if (rides == -1) {
            System.out.println("Failed to open rides_40.csv.");
            return;
        }
        System.out.println("Rides loaded: " + rides);

        while (true) {
            printMenu();
            String choice = read("Choose an option: ");

            if (choice.equals("0")) {
                System.out.println("Thanks for using KSUBER, goodbye.");
                return;
            }

            try {
                switch (Integer.parseInt(choice)) {
                    case 1:
                        printList(system.getAllRiders());
                        break;
                    case 2:
                        searchRider();
                        break;
                    case 3:
                        printList(system.searchRidersByHomeCity(
                                required("Home city: ")));
                        break;
                    case 4:
                        printList(system.getAllRidesAlphabetically());
                        break;
                    case 5:
                        showSchedule();
                        break;
                    case 6:
                        showIndexStatistics();
                        break;
                    case 7:
                        addRider();
                        break;
                    case 8:
                        searchRidesByTimeRange();
                        break;
                    case 9:
                        findAvailableDrivers();
                        break;
                    case 10:
                        addRide();
                        break;
                    case 11:
                        cancelRide();
                        break;
                    case 12:
                        removeRider();
                        break;
                    default:
                        System.out.println("Choose an option from 0 to 12.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }
}
