package ui;

import api.AdminResource;
import model.*;
import java.util.*;

public class AdminMenu {
    
    private static final AdminResource adminResource = AdminResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    public static void displayMenu() {
        boolean keepRunning = true;

        while (keepRunning) {
            try {
                System.out.println("Admin Menu");
                System.out.println("1. See all Customers");
                System.out.println("2. See all Rooms");
                System.out.println("3. See all Reservations");
                System.out.println("4. Add a Room");
                System.out.println("5. Add Test Data");
                System.out.println("6. Back to Main Menu");
                System.out.println("Please select a number for the menu option");

                String input = scanner.nextLine();
                int choice = Integer.parseInt(input);

                switch (choice) {
                    case 1:
                        seeAllCustomers();
                        break;
                    case 2:
                        seeAllRooms();
                        break;
                    case 3:
                        seeAllReservations();
                        break;
                    case 4:
                        addARoom();
                        break;
                    case 5:
                        addTestData();
                        break;
                    case 6:
                        keepRunning = false;
                        break;
                    default:
                        System.out.println("Error: Invalid Input");
                }
            } catch (Exception e) {
                System.out.println("Error: Invalid Input");
            }
        }
    }

    private static void seeAllCustomers() {
        Collection<Customer> customers = adminResource.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            for (Customer customer : customers) {
                System.out.println(customer);
            }
        }
    }

    private static void seeAllRooms() {
        Collection<IRoom> rooms = adminResource.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
        } else {
            for (IRoom room : rooms) {
                System.out.println(room);
            }
        }
    }

    private static void seeAllReservations() {
        adminResource.displayAllReservations();
    }

    private static void addARoom() {
        boolean addMore = true;

        while (addMore) {
            try {
                System.out.println("Enter room number");
                String roomNumber = scanner.nextLine();

                System.out.println("Enter price per night");
                double price = Double.parseDouble(scanner.nextLine());

                System.out.println("Enter room type: 1 for single bed, 2 for double");
                int typeChoice = Integer.parseInt(scanner.nextLine());
                RoomType roomType = typeChoice == 1 ? RoomType.SINGLE : RoomType.DOUBLE;

                IRoom room = new Room(roomNumber, price, roomType);
                List<IRoom> rooms = new ArrayList<>();
                rooms.add(room);
                adminResource.addRoom(rooms);

                System.out.println("Would you like to add another room y/n");
                String answer = scanner.nextLine().trim().toLowerCase();

                while (!answer.equals("y") && !answer.equals("n")) {
                    System.out.println("Please enter Y (Yes) or N (No)");
                    answer = scanner.nextLine().trim().toLowerCase();
                }

                if (answer.equals("n")) {
                    addMore = false;
                }
            } catch (Exception e) {
                System.out.println("Error: Invalid input. Please try again.");
            }
        }
    }

    private static void addTestData() {
        try {
            // Add test rooms
            List<IRoom> rooms = new ArrayList<>();
            rooms.add(new Room("101", 100.0, RoomType.SINGLE));
            rooms.add(new Room("102", 150.0, RoomType.DOUBLE));
            rooms.add(new Room("103", 200.0, RoomType.DOUBLE));
            rooms.add(new FreeRoom("104", RoomType.SINGLE));
            adminResource.addRoom(rooms);
        } catch (Exception e) {
            System.out.println("Error adding test data: " + e.getMessage());
        }
    }
}