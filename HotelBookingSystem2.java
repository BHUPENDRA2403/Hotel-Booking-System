
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class Room {
    private int roomNumber;
    private String type;
    private double pricePerNight;
    private boolean isBooked;

    public Room(int roomNumber, String type, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.isBooked = false;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getType() { return type; }
    public double getPricePerNight() { return pricePerNight; }
    public boolean isBooked() { return isBooked; }

    public void book() { this.isBooked = true; }
    public void cancelBooking() { this.isBooked = false; }

    @Override
    public String toString() {
        return "Room #" + roomNumber + " (" + type + ") - ₹" + pricePerNight +
               " per night - " + (isBooked ? "Booked" : "Available");
    }
}

class Customer {
    private String name;
    private String phone;
    private String address;

    public Customer(String name, String phone, String address) {
        this.name = name;
        this.phone = phone;
        this.address = address;
    }

    @Override
    public String toString() {
        return name + ", Phone: " + phone + ", Address: " + address;
    }
}

class Booking {
    private Room room;
    private Customer customer;
    private LocalDate checkIn;
    private LocalDate checkOut;

    public Booking(Room room, Customer customer, LocalDate checkIn, LocalDate checkOut) {
        this.room = room;
        this.customer = customer;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        room.book();
    }

    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public double getTotalPrice() {
        return getNumberOfNights() * room.getPricePerNight();
    }

    @Override
    public String toString() {
        return "Booking Details:\n" +
                "Customer: " + customer + "\n" +
                "Room: " + room.getRoomNumber() + " (" + room.getType() + ")\n" +
                "Check-in: " + checkIn + "\n" +
                "Check-out: " + checkOut + "\n" +
                "Nights: " + getNumberOfNights() + "\n" +
                "Total Price: ₹" + getTotalPrice();
    }

    public Room getRoom() { return room; }
}

public class HotelBookingSystem2 {
    private static List<Room> rooms = new ArrayList<>();
    private static List<Booking> bookings = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        initializeRooms();
        System.out.println("Welcome to the Hotel Booking System!");

        boolean exit = false;
        while (!exit) {
            System.out.println("\nMenu:");
            System.out.println("1. View Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. View Bookings");
            System.out.println("4. Cancel Booking");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            int choice = getIntInput();
            switch (choice) {
                case 1 -> viewRooms();
                case 2 -> bookRoom();
                case 3 -> viewBookings();
                case 4 -> cancelBooking();
                case 5 -> { exit = true; System.out.println("Thank you! Goodbye."); }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void initializeRooms() {
        rooms.add(new Room(101, "Single", 1500));
        rooms.add(new Room(102, "Single", 1500));
        rooms.add(new Room(201, "Double", 2500));
        rooms.add(new Room(202, "Double", 2500));
        rooms.add(new Room(301, "Suite", 4000));
    }

    private static void viewRooms() {
        System.out.println("\nAvailable Rooms:");
        for (Room room : rooms) {
            System.out.println(room);
        }
    }

    private static void bookRoom() {
        System.out.println("\n--- Book a Room ---");

        System.out.print("Enter Customer Name: ");
        String name = scanner.nextLine();

        // ✅ Validation methods used here
        String phone = getValidPhone();
        String address = getValidAddress();

        Customer customer = new Customer(name, phone, address);

        System.out.print("Enter Check-in Date (yyyy-MM-dd): ");
        LocalDate checkIn = getDateInput();

        System.out.print("Enter Check-out Date (yyyy-MM-dd): ");
        LocalDate checkOut = getDateInput();

        if (!checkOut.isAfter(checkIn)) {
            System.out.println("Check-out must be after check-in.");
            return;
        }

        System.out.println("Choose Room Type:");
        System.out.println("1. Single");
        System.out.println("2. Double");
        System.out.println("3. Suite");
        System.out.print("Choice: ");
        int typeChoice = getIntInput();

        String type = switch (typeChoice) {
            case 1 -> "Single";
            case 2 -> "Double";
            case 3 -> "Suite";
            default -> null;
        };

        if (type == null) {
            System.out.println("Invalid room type selected.");
            return;
        }

        Room room = findAvailableRoom(type);
        if (room == null) {
            System.out.println("No available rooms of type: " + type);
            return;
        }

        Booking booking = new Booking(room, customer, checkIn, checkOut);
        bookings.add(booking);
        System.out.println("Booking Successful!");
        System.out.println(booking);
    }

    private static Room findAvailableRoom(String type) {
        for (Room room : rooms) {
            if (room.getType().equalsIgnoreCase(type) && !room.isBooked()) {
                return room;
            }
        }
        return null;
    }

    private static void viewBookings() {
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        for (int i = 0; i < bookings.size(); i++) {
            System.out.println("Booking #" + (i + 1));
            System.out.println(bookings.get(i));
            System.out.println();
        }
    }

    private static void cancelBooking() {
        viewBookings();
        if (bookings.isEmpty()) return;

        System.out.print("Enter booking number to cancel: ");
        int bookingNum = getIntInput();

        if (bookingNum < 1 || bookingNum > bookings.size()) {
            System.out.println("Invalid booking number.");
            return;
        }

        Booking booking = bookings.remove(bookingNum - 1);
        booking.getRoom().cancelBooking();
        System.out.println("Booking canceled successfully.");
    }

    private static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (Exception e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }

    private static LocalDate getDateInput() {
        while (true) {
            try {
                return LocalDate.parse(scanner.nextLine(), formatter);
            } catch (Exception e) {
                System.out.print("Invalid date. Use yyyy-MM-dd format: ");
            }
        }
    }

    // 📱 Phone validation: exactly 10 digits
    private static String getValidPhone() {
        while (true) {
            System.out.print("Enter Phone Number (10 digits): ");
            String phone = scanner.nextLine().trim();
            if (phone.matches("\\d{10}")) {
                return phone;
            } else {
                System.out.println("Invalid phone number! Please enter exactly 10 digits.");
            }
        }
    }

    // 🏠 Address validation: minimum 5 characters, only letters/numbers/spaces/commas/.- allowed
    private static String getValidAddress() {
        while (true) {
            System.out.print("Enter Address: ");
            String address = scanner.nextLine().trim();
            if (address.length() >= 4 && address.matches("[a-zA-Z0-9 ,.-]+")) {
                return address;
            } else {
                System.out.println("Invalid address! Please enter a valid address (min 4 characters, no special symbols).");
            }
        }
    }
}

