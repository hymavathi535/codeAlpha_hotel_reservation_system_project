package hotel_reservation_system;

import java.util.*;

/**
 * Hotel Reservation System – CodeAlpha Task 4
 * Features:
 * - Room categories: Standard, Deluxe, Suite
 * - Search available rooms by category
 * - Book and cancel reservations
 * - View all bookings and room availability
 * - OOP design with Room and Reservation classes
 */
class Room {
    private int roomNumber;
    private String category;   // Standard, Deluxe, Suite
    private double pricePerNight;
    private boolean available;

    public Room(int roomNumber, String category, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.available = true;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public double getPricePerNight() { return pricePerNight; }
    public boolean isAvailable() { return available; }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return String.format("Room %d | %s | Rs.%.2f per night | %s",
                roomNumber, category, pricePerNight, (available ? "Available" : "Booked"));
    }
}

class Reservation {
    private static int nextId = 1;

    private int reservationId;
    private String guestName;
    private String guestPhone;
    private Room room;
    private int nights;
    private double totalAmount;
    private boolean active;

    public Reservation(String guestName, String guestPhone, Room room, int nights) {
        this.reservationId = nextId++;
        this.guestName = guestName;
        this.guestPhone = guestPhone;
        this.room = room;
        this.nights = nights;
        this.totalAmount = room.getPricePerNight() * nights;
        this.active = true;
    }

    public int getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getGuestPhone() { return guestPhone; }
    public Room getRoom() { return room; }
    public int getNights() { return nights; }
    public double getTotalAmount() { return totalAmount; }
    public boolean isActive() { return active; }

    public void cancel() {
        this.active = false;
    }

    @Override
    public String toString() {
        return String.format(
            "Reservation #%d | %s (%s)\nRoom: %d (%s) | Nights: %d | Amount: Rs.%.2f | Status: %s",
            reservationId, guestName, guestPhone,
            room.getRoomNumber(), room.getCategory(),
            nights, totalAmount,
            (active ? "Active" : "Cancelled")
        );
    }
}

public class HotelReservationSystem {

    private static List<Room> rooms = new ArrayList<>();
    private static List<Reservation> reservations = new ArrayList<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        seedRooms();

        int choice;
        do {
            showMenu();
            choice = readInt("Enter choice: ");
            switch (choice) {
                case 1: viewAllRooms(); break;
                case 2: searchAvailableRooms(); break;
                case 3: makeReservation(); break;
                case 4: viewAllReservations(); break;
                case 5: viewReservationById(); break;
                case 6: cancelReservation(); break;
                case 0: System.out.println("Exiting..."); break;
                default: System.out.println("Invalid choice!"); 
            }
        } while (choice != 0);
    }

    private static void showMenu() {
        System.out.println("\n===== Hotel Reservation System =====");
        System.out.println("1. View all rooms");
        System.out.println("2. Search available rooms by category");
        System.out.println("3. Make a reservation");
        System.out.println("4. View all reservations");
        System.out.println("5. View reservation details by ID");
        System.out.println("6. Cancel a reservation");
        System.out.println("0. Exit");
    }

    // Initialize some sample rooms
    private static void seedRooms() {
        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));
        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));
        rooms.add(new Room(301, "Suite", 4000));
        rooms.add(new Room(302, "Suite", 4000));
    }

    private static void viewAllRooms() {
        System.out.println("\n--- Room List ---");
        for (Room r : rooms) {
            System.out.println(r);
        }
    }

    private static void searchAvailableRooms() {
        System.out.print("Enter category (Standard/Deluxe/Suite): ");
        String cat = sc.nextLine().trim();

        System.out.println("\nAvailable " + cat + " rooms:");
        boolean found = false;
        for (Room r : rooms) {
            if (r.getCategory().equalsIgnoreCase(cat) && r.isAvailable()) {
                System.out.println(r);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No available rooms found in this category.");
        }
    }

    private static void makeReservation() {
        System.out.print("Enter your name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter your phone number: ");
        String phone = sc.nextLine().trim();

        System.out.print("Enter desired room category (Standard/Deluxe/Suite): ");
        String cat = sc.nextLine().trim();

        // Find first available room in that category
        Room selected = null;
        for (Room r : rooms) {
            if (r.getCategory().equalsIgnoreCase(cat) && r.isAvailable()) {
                selected = r;
                break;
            }
        }

        if (selected == null) {
            System.out.println("No available rooms in this category right now.");
            return;
        }

        int nights = readInt("Enter number of nights: ");
        if (nights <= 0) {
            System.out.println("Number of nights must be positive.");
            return;
        }

        // Payment simulation
        double total = selected.getPricePerNight() * nights;
        System.out.printf("Total amount to pay: Rs.%.2f\n", total);
        System.out.print("Confirm booking? (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (!confirm.equals("yes")) {
            System.out.println("Booking cancelled by user.");
            return;
        }

        // Create reservation
        Reservation res = new Reservation(name, phone, selected, nights);
        reservations.add(res);
        selected.setAvailable(false);

        System.out.println("\nReservation successful!");
        System.out.println(res);
    }

    private static void viewAllReservations() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }
        System.out.println("\n--- All Reservations ---");
        for (Reservation r : reservations) {
            System.out.println(r);
            System.out.println("--------------------------------");
        }
    }

    private static void viewReservationById() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }
        int id = readInt("Enter reservation ID: ");
        Reservation res = findReservationById(id);
        if (res == null) {
            System.out.println("Reservation not found.");
        } else {
            System.out.println("\n--- Reservation Details ---");
            System.out.println(res);
        }
    }

    private static void cancelReservation() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations to cancel.");
            return;
        }
        int id = readInt("Enter reservation ID to cancel: ");
        Reservation res = findReservationById(id);
        if (res == null) {
            System.out.println("Reservation not found.");
            return;
        }
        if (!res.isActive()) {
            System.out.println("Reservation is already cancelled.");
            return;
        }

        System.out.print("Are you sure you want to cancel this reservation? (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (!confirm.equals("yes")) {
            System.out.println("Cancellation aborted.");
            return;
        }

        res.cancel();
        // Mark room as available again
        res.getRoom().setAvailable(true);
        System.out.println("Reservation cancelled successfully.");
    }

    private static Reservation findReservationById(int id) {
        for (Reservation r : reservations) {
            if (r.getReservationId() == id) return r;
        }
        return null;
    }

    // Utility input methods
    private static int readInt(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                String line = sc.nextLine();
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }
}
