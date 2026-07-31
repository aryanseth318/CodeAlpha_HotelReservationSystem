import java.io.*;
import java.util.*;

class Room {
    private int roomNumber;
    private String category;
    private double price;
    private boolean available;

    public Room(int roomNumber, String category, double price) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.price = price;
        this.available = true;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}

class Reservation {
    private String guestName;
    private int roomNumber;
    private String category;
    private int nights;
    private double totalAmount;

    public Reservation(String guestName, int roomNumber, String category,
                       int nights, double totalAmount) {
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.category = category;
        this.nights = nights;
        this.totalAmount = totalAmount;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getGuestName() { return guestName; }
    public double getTotalAmount() { return totalAmount; }

    @Override
    public String toString() {
        return guestName + " | Room " + roomNumber + " | " + category +
               " | " + nights + " night(s) | Rs. " +
               String.format("%.2f", totalAmount);
    }
}

public class HotelReservationSystem {
    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayList<Room> rooms = new ArrayList<>();
    private static final ArrayList<Reservation> reservations = new ArrayList<>();
    private static final String FILE_NAME = "reservations.txt";

    public static void main(String[] args) {
        initializeRooms();
        loadReservations();

        while (true) {
            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Search Rooms by Category");
            System.out.println("3. Book a Room");
            System.out.println("4. Cancel Reservation");
            System.out.println("5. View Booking Details");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1": displayRooms(); break;
                case "2": searchRooms(); break;
                case "3": bookRoom(); break;
                case "4": cancelReservation(); break;
                case "5": displayBookings(); break;
                case "6":
                    saveReservations();
                    System.out.println("Thank you for using the system!");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void initializeRooms() {
        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));
        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));
        rooms.add(new Room(301, "Suite", 4000));
        rooms.add(new Room(302, "Suite", 4000));
    }

    private static void displayRooms() {
        System.out.println("\nRoom No.   Category    Price/Night   Status");
        System.out.println("--------------------------------------------");
        for (Room room : rooms) {
            System.out.printf("%-10d %-11s Rs.%-11.2f %s%n",
                    room.getRoomNumber(), room.getCategory(),
                    room.getPrice(), room.isAvailable() ? "Available" : "Booked");
        }
    }

    private static void searchRooms() {
        System.out.print("Enter category (Standard/Deluxe/Suite): ");
        String category = sc.nextLine().trim();

        boolean found = false;
        for (Room room : rooms) {
            if (room.getCategory().equalsIgnoreCase(category) && room.isAvailable()) {
                System.out.printf("Room %d - %s - Rs.%.2f/night%n",
                        room.getRoomNumber(), room.getCategory(), room.getPrice());
                found = true;
            }
        }

        if (!found) System.out.println("No available rooms found.");
    }

    private static void bookRoom() {
        displayRooms();

        System.out.print("\nEnter room number: ");
        int roomNumber = readInt();

        Room selected = findRoom(roomNumber);

        if (selected == null) {
            System.out.println("Room does not exist.");
            return;
        }

        if (!selected.isAvailable()) {
            System.out.println("Room is already booked.");
            return;
        }

        System.out.print("Enter guest name: ");
        String guestName = sc.nextLine().trim();

        if (guestName.isEmpty()) {
            System.out.println("Guest name cannot be empty.");
            return;
        }

        System.out.print("Enter number of nights: ");
        int nights = readInt();

        if (nights <= 0) {
            System.out.println("Number of nights must be positive.");
            return;
        }

        double total = selected.getPrice() * nights;

        System.out.println("\nBooking Summary");
        System.out.println("Guest    : " + guestName);
        System.out.println("Room     : " + selected.getRoomNumber());
        System.out.println("Category : " + selected.getCategory());
        System.out.println("Nights   : " + nights);
        System.out.printf("Total    : Rs.%.2f%n", total);

        System.out.print("Confirm booking? (y/n): ");
        String confirm = sc.nextLine().trim();

        if (confirm.equalsIgnoreCase("y")) {
            Reservation reservation = new Reservation(
                    guestName, selected.getRoomNumber(),
                    selected.getCategory(), nights, total
            );

            reservations.add(reservation);
            selected.setAvailable(false);
            saveReservations();

            System.out.println("Payment simulation: Payment successful.");
            System.out.println("Room booked successfully!");
        } else {
            System.out.println("Booking cancelled.");
        }
    }

    private static void cancelReservation() {
        System.out.print("Enter room number to cancel: ");
        int roomNumber = readInt();

        Reservation target = null;
        for (Reservation r : reservations) {
            if (r.getRoomNumber() == roomNumber) {
                target = r;
                break;
            }
        }

        if (target == null) {
            System.out.println("No reservation found for this room.");
            return;
        }

        reservations.remove(target);
        Room room = findRoom(roomNumber);
        if (room != null) room.setAvailable(true);

        saveReservations();
        System.out.println("Reservation cancelled successfully.");
    }

    private static void displayBookings() {
        if (reservations.isEmpty()) {
            System.out.println("No active bookings.");
            return;
        }

        System.out.println("\n========== BOOKING DETAILS ==========");
        for (Reservation r : reservations) {
            System.out.println(r);
        }
    }

    private static Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) return room;
        }
        return null;
    }

    private static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (Exception ignored) {
                System.out.print("Enter a valid integer: ");
            }
        }
    }

    private static void saveReservations() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Reservation r : reservations) {
                writer.println(r);
            }
        } catch (IOException e) {
            System.out.println("Could not save reservation data.");
        }
    }

    private static void loadReservations() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        // The file is used to demonstrate persistence. Since reservation
        // records are stored as display text, availability is rebuilt from
        // the room numbers found in the file.
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    String guest = parts[0].trim();
                    int roomNumber = Integer.parseInt(parts[1].trim().replace("Room ", ""));
                    String category = parts[2].trim();
                    int nights = Integer.parseInt(parts[3].trim().replace("night(s)", ""));
                    double total = Double.parseDouble(parts[4].trim().replace("Rs. ", ""));

                    reservations.add(new Reservation(
                            guest, roomNumber, category, nights, total
                    ));

                    Room room = findRoom(roomNumber);
                    if (room != null) room.setAvailable(false);
                }
            }
        } catch (Exception e) {
            System.out.println("Could not load previous reservation data.");
        }
    }
}
