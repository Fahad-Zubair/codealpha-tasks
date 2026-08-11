/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.hotelreservationsystem;

/**
 *
 * @author The Ghost
 */
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class HotelReservationSystem {

    enum RoomCategory {
        STANDARD, DELUXE, SUITE
    }

    static class Room {
        int roomNumber;
        RoomCategory category;
        double pricePerNight;
        boolean available;

        Room(int roomNumber, RoomCategory category, double pricePerNight, boolean available) {
            this.roomNumber = roomNumber;
            this.category = category;
            this.pricePerNight = pricePerNight;
            this.available = available;
        }

        String toCsv() {
            return roomNumber + "," + category + "," + pricePerNight + "," + available;
        }

        static Room fromCsv(String line) {
            String[] parts = line.split(",");
            return new Room(
                    Integer.parseInt(parts[0]),
                    RoomCategory.valueOf(parts[1]),
                    Double.parseDouble(parts[2]),
                    Boolean.parseBoolean(parts[3])
            );
        }
    }

    static class Reservation {
        int id;
        String guestName;
        int roomNumber;
        LocalDate checkIn;
        LocalDate checkOut;
        double totalAmount;
        String paymentStatus;
        String bookingStatus;

        Reservation(int id, String guestName, int roomNumber, LocalDate checkIn, LocalDate checkOut,
                    double totalAmount, String paymentStatus, String bookingStatus) {
            this.id = id;
            this.guestName = guestName;
            this.roomNumber = roomNumber;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            this.totalAmount = totalAmount;
            this.paymentStatus = paymentStatus;
            this.bookingStatus = bookingStatus;
        }

        long getNights() {
            return ChronoUnit.DAYS.between(checkIn, checkOut);
        }

        String toCsv() {
            return id + "," + guestName + "," + roomNumber + "," + checkIn + "," + checkOut + ","
                    + totalAmount + "," + paymentStatus + "," + bookingStatus;
        }

        static Reservation fromCsv(String line) {
            String[] parts = line.split(",");
            return new Reservation(
                    Integer.parseInt(parts[0]),
                    parts[1],
                    Integer.parseInt(parts[2]),
                    LocalDate.parse(parts[3]),
                    LocalDate.parse(parts[4]),
                    Double.parseDouble(parts[5]),
                    parts[6],
                    parts[7]
            );
        }
    }

    private static final String DATA_DIR = "hotel_data";
    private static final String ROOMS_FILE = DATA_DIR + File.separator + "rooms.csv";
    private static final String RESERVATIONS_FILE = DATA_DIR + File.separator + "reservations.csv";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;

    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Room> rooms = new ArrayList<>();
    private static final List<Reservation> reservations = new ArrayList<>();
    private static int nextReservationId = 1000;

    public static void main(String[] args) {
        initializeData();
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ", 1, 7);

            switch (choice) {
                case 1:
                    searchAvailableRooms();
                    break;
                case 2:
                    bookRoom();
                    break;
                case 3:
                    cancelReservation();
                    break;
                case 4:
                    viewBookingDetails();
                    break;
                case 5:
                    viewAllReservations();
                    break;
                case 6:
                    viewAllRooms();
                    break;
                case 7:
                    running = false;
                    System.out.println("\nThank you for using the Hotel Reservation System. Goodbye!\n");
                    break;
            }
        }

        scanner.close();
    }

    private static void printBanner() {
        System.out.println("===========================================");
        System.out.println("       HOTEL RESERVATION SYSTEM");
        System.out.println("===========================================");
    }

    private static void printMenu() {
        System.out.println("\n-------------------------------------------");
        System.out.println("1. Search Available Rooms");
        System.out.println("2. Book a Room");
        System.out.println("3. Cancel a Reservation");
        System.out.println("4. View Booking Details");
        System.out.println("5. View All Reservations");
        System.out.println("6. View All Rooms");
        System.out.println("7. Exit");
        System.out.println("-------------------------------------------");
    }

    private static void initializeData() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File roomsFile = new File(ROOMS_FILE);
        if (roomsFile.exists()) {
            loadRooms();
        } else {
            createDefaultRooms();
            saveRooms();
        }

        File reservationsFile = new File(RESERVATIONS_FILE);
        if (reservationsFile.exists()) {
            loadReservations();
            for (Reservation r : reservations) {
                if (r.id >= nextReservationId) {
                    nextReservationId = r.id + 1;
                }
            }
        }
    }

    private static void createDefaultRooms() {
        int roomNumber = 101;
        for (int i = 0; i < 5; i++) {
            rooms.add(new Room(roomNumber++, RoomCategory.STANDARD, 80.00, true));
        }
        for (int i = 0; i < 4; i++) {
            rooms.add(new Room(roomNumber++, RoomCategory.DELUXE, 150.00, true));
        }
        for (int i = 0; i < 3; i++) {
            rooms.add(new Room(roomNumber++, RoomCategory.SUITE, 280.00, true));
        }
    }

    private static void loadRooms() {
        try (BufferedReader reader = new BufferedReader(new FileReader(ROOMS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    rooms.add(Room.fromCsv(line));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading room data: " + e.getMessage());
        }
    }

    private static void saveRooms() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ROOMS_FILE))) {
            for (Room room : rooms) {
                writer.write(room.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving room data: " + e.getMessage());
        }
    }

    private static void loadReservations() {
        try (BufferedReader reader = new BufferedReader(new FileReader(RESERVATIONS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    reservations.add(Reservation.fromCsv(line));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading reservation data: " + e.getMessage());
        }
    }

    private static void saveReservations() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RESERVATIONS_FILE))) {
            for (Reservation r : reservations) {
                writer.write(r.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving reservation data: " + e.getMessage());
        }
    }

    private static void searchAvailableRooms() {
        RoomCategory category = selectCategory(true);
        List<Room> matches = new ArrayList<>();

        for (Room room : rooms) {
            if (room.available && (category == null || room.category == category)) {
                matches.add(room);
            }
        }

        if (matches.isEmpty()) {
            System.out.println("\nNo available rooms match your search.");
            return;
        }

        printRoomTable(matches);
    }

    private static void bookRoom() {
        RoomCategory category = selectCategory(true);
        List<Room> matches = new ArrayList<>();

        for (Room room : rooms) {
            if (room.available && (category == null || room.category == category)) {
                matches.add(room);
            }
        }

        if (matches.isEmpty()) {
            System.out.println("\nNo available rooms match your search. Booking cancelled.");
            return;
        }

        printRoomTable(matches);

        int roomNumber = readInt("\nEnter the room number you wish to book: ", 0, Integer.MAX_VALUE);
        Room selectedRoom = findAvailableRoom(roomNumber);

        if (selectedRoom == null) {
            System.out.println("Invalid room number or room not available. Booking cancelled.");
            return;
        }

        System.out.print("Enter guest name: ");
        String guestName = scanner.nextLine().trim();
        if (guestName.isEmpty()) {
            System.out.println("Guest name cannot be empty. Booking cancelled.");
            return;
        }

        LocalDate checkIn = readDate("Enter check-in date (YYYY-MM-DD): ");
        LocalDate checkOut = readDate("Enter check-out date (YYYY-MM-DD): ");

        if (!checkOut.isAfter(checkIn)) {
            System.out.println("Check-out date must be after check-in date. Booking cancelled.");
            return;
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double totalAmount = nights * selectedRoom.pricePerNight;

        System.out.println("\n-------------------------------------------");
        System.out.println("Booking Summary");
        System.out.println("-------------------------------------------");
        System.out.println("Guest        : " + guestName);
        System.out.println("Room         : " + selectedRoom.roomNumber + " (" + selectedRoom.category + ")");
        System.out.println("Check-in     : " + checkIn);
        System.out.println("Check-out    : " + checkOut);
        System.out.println("Nights       : " + nights);
        System.out.printf("Total Amount : $%.2f%n", totalAmount);
        System.out.println("-------------------------------------------");

        boolean confirm = readYesNo("Confirm booking and proceed to payment? (Y/N): ");
        if (!confirm) {
            System.out.println("Booking cancelled.");
            return;
        }

        boolean paymentSuccess = simulatePayment(totalAmount);
        String paymentStatus = paymentSuccess ? "PAID" : "FAILED";

        if (!paymentSuccess) {
            System.out.println("\nPayment failed. Please try again later. Booking not confirmed.");
            return;
        }

        Reservation reservation = new Reservation(
                nextReservationId++, guestName, selectedRoom.roomNumber,
                checkIn, checkOut, totalAmount, paymentStatus, "ACTIVE"
        );

        reservations.add(reservation);
        selectedRoom.available = false;

        saveRooms();
        saveReservations();

        System.out.println("\nReservation confirmed successfully!");
        System.out.println("Your Reservation ID is: " + reservation.id);
    }

    private static void cancelReservation() {
        int id = readInt("\nEnter Reservation ID to cancel: ", 0, Integer.MAX_VALUE);
        Reservation reservation = findActiveReservation(id);

        if (reservation == null) {
            System.out.println("No active reservation found with that ID.");
            return;
        }

        System.out.println("\nReservation Details:");
        printReservationDetails(reservation);

        boolean confirm = readYesNo("Are you sure you want to cancel this reservation? (Y/N): ");
        if (!confirm) {
            System.out.println("Cancellation aborted.");
            return;
        }

        reservation.bookingStatus = "CANCELLED";
        Room room = findRoomByNumber(reservation.roomNumber);
        if (room != null) {
            room.available = true;
        }

        saveRooms();
        saveReservations();

        System.out.println("Reservation " + id + " has been cancelled successfully.");
    }

    private static void viewBookingDetails() {
        int id = readInt("\nEnter Reservation ID to view: ", 0, Integer.MAX_VALUE);
        Reservation reservation = findReservationById(id);

        if (reservation == null) {
            System.out.println("No reservation found with that ID.");
            return;
        }

        printReservationDetails(reservation);
    }

    private static void viewAllReservations() {
        if (reservations.isEmpty()) {
            System.out.println("\nNo reservations have been made yet.");
            return;
        }

        System.out.println("\n===================================================================================");
        System.out.printf("%-6s %-15s %-6s %-12s %-12s %-10s %-8s %-10s%n",
                "ID", "Guest", "Room", "Check-in", "Check-out", "Amount", "Payment", "Status");
        System.out.println("===================================================================================");

        for (Reservation r : reservations) {
            System.out.printf("%-6d %-15s %-6d %-12s %-12s $%-9.2f %-8s %-10s%n",
                    r.id, r.guestName, r.roomNumber, r.checkIn, r.checkOut, r.totalAmount,
                    r.paymentStatus, r.bookingStatus);
        }

        System.out.println("===================================================================================");
    }

    private static void viewAllRooms() {
        printRoomTable(rooms);
    }

    private static void printRoomTable(List<Room> roomList) {
        System.out.println("\n===========================================================");
        System.out.printf("%-10s %-12s %-15s %-10s%n", "Room No", "Category", "Price/Night", "Status");
        System.out.println("===========================================================");

        for (Room room : roomList) {
            System.out.printf("%-10d %-12s $%-14.2f %-10s%n",
                    room.roomNumber, room.category, room.pricePerNight,
                    room.available ? "AVAILABLE" : "OCCUPIED");
        }

        System.out.println("===========================================================");
    }

    private static void printReservationDetails(Reservation r) {
        System.out.println("\n-------------------------------------------");
        System.out.println("Reservation Details");
        System.out.println("-------------------------------------------");
        System.out.println("Reservation ID : " + r.id);
        System.out.println("Guest Name     : " + r.guestName);
        System.out.println("Room Number    : " + r.roomNumber);
        System.out.println("Check-in       : " + r.checkIn);
        System.out.println("Check-out      : " + r.checkOut);
        System.out.println("Nights         : " + r.getNights());
        System.out.printf("Total Amount   : $%.2f%n", r.totalAmount);
        System.out.println("Payment Status : " + r.paymentStatus);
        System.out.println("Booking Status : " + r.bookingStatus);
        System.out.println("-------------------------------------------");
    }

    private static boolean simulatePayment(double amount) {
        System.out.println("\nProcessing payment of $" + String.format("%.2f", amount) + "...");
        try {
            Thread.sleep(800);
        } catch (InterruptedException ignored) {
        }
        System.out.println("Contacting payment gateway...");
        try {
            Thread.sleep(800);
        } catch (InterruptedException ignored) {
        }

        Random random = new Random();
        boolean success = random.nextInt(100) < 95;

        if (success) {
            System.out.println("Payment approved.");
        } else {
            System.out.println("Payment declined by gateway.");
        }

        return success;
    }

    private static RoomCategory selectCategory(boolean allowAny) {
        System.out.println("\nSelect Room Category:");
        System.out.println("1. Standard");
        System.out.println("2. Deluxe");
        System.out.println("3. Suite");
        if (allowAny) {
            System.out.println("4. Any Category");
        }

        int max = allowAny ? 4 : 3;
        int choice = readInt("Enter choice: ", 1, max);

        switch (choice) {
            case 1:
                return RoomCategory.STANDARD;
            case 2:
                return RoomCategory.DELUXE;
            case 3:
                return RoomCategory.SUITE;
            default:
                return null;
        }
    }

    private static Room findAvailableRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.roomNumber == roomNumber && room.available) {
                return room;
            }
        }
        return null;
    }

    private static Room findRoomByNumber(int roomNumber) {
        for (Room room : rooms) {
            if (room.roomNumber == roomNumber) {
                return room;
            }
        }
        return null;
    }

    private static Reservation findReservationById(int id) {
        for (Reservation r : reservations) {
            if (r.id == id) {
                return r;
            }
        }
        return null;
    }

    private static Reservation findActiveReservation(int id) {
        Reservation r = findReservationById(id);
        if (r != null && r.bookingStatus.equals("ACTIVE")) {
            return r;
        }
        return null;
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value < min || value > max) {
                    System.out.println("Please enter a number between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("Y") || input.equals("YES")) {
                return true;
            } else if (input.equals("N") || input.equals("NO")) {
                return false;
            } else {
                System.out.println("Please enter Y or N.");
            }
        }
    }
}