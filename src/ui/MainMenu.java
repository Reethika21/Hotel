package ui;

import api.HotelResource;
import model.IRoom;
import model.Reservation;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainMenu {
    
    private static final HotelResource hotelResource = HotelResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");

    public static void displayMenu() {
        boolean keepRunning = true;

        while (keepRunning) {
            try {
                System.out.println("Welcome to the Hotel Reservation Application");
                System.out.println("1. Find and reserve a room");
                System.out.println("2. See my reservations");
                System.out.println("3. Create an Account");
                System.out.println("4. Admin");
                System.out.println("5. Exit");
                System.out.println("Please select a number for the menu option");

                String input = scanner.nextLine();
                int choice = Integer.parseInt(input);

                switch (choice) {
                    case 1:
                        findAndReserveRoom();
                        break;
                    case 2:
                        seeMyReservations();
                        break;
                    case 3:
                        createAccount();
                        break;
                    case 4:
                        AdminMenu.displayMenu();
                        break;
                    case 5:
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

    private static void findAndReserveRoom() {
        try {
            System.out.println("Enter CheckIn Date mm/dd/yyyy example 02/01/2020");
            String checkInStr = scanner.nextLine();
            Date checkInDate = dateFormat.parse(checkInStr);

            System.out.println("Enter Checkout Date mm/dd/yyyy example 02/21/2020");
            String checkOutStr = scanner.nextLine();
            Date checkOutDate = dateFormat.parse(checkOutStr);

            Collection<IRoom> availableRooms = hotelResource.findARoom(checkInDate, checkOutDate);

            if (availableRooms.isEmpty()) {
                // Try alternative dates (7 days later)
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(checkInDate);
                calendar.add(Calendar.DAY_OF_MONTH, 7);
                Date alternativeCheckIn = calendar.getTime();

                calendar.setTime(checkOutDate);
                calendar.add(Calendar.DAY_OF_MONTH, 7);
                Date alternativeCheckOut = calendar.getTime();

                availableRooms = hotelResource.findARoom(alternativeCheckIn, alternativeCheckOut);

                if (availableRooms.isEmpty()) {
                    System.out.println("No rooms available for your dates or alternative dates.");
                    return;
                } else {
                    System.out.println("We've only found rooms on alternative dates:");
                    System.out.println("CheckIn: " + dateFormat.format(alternativeCheckIn));
                    System.out.println("CheckOut: " + dateFormat.format(alternativeCheckOut));
                    checkInDate = alternativeCheckIn;
                    checkOutDate = alternativeCheckOut;
                }
            }

            for (IRoom room : availableRooms) {
                System.out.println(room);
            }

            System.out.println("Would you like to book a room? y/n");
            String bookChoice = scanner.nextLine().trim().toLowerCase();

            if (bookChoice.equals("y")) {
                System.out.println("Do you have an account with us? y/n");
                String hasAccount = scanner.nextLine().trim().toLowerCase();

                if (hasAccount.equals("n")) {
                    System.out.println("Please create an account first.");
                    createAccount();
                }

                System.out.println("Enter Email format: name@domain.com");
                String email = scanner.nextLine();

                if (hotelResource.getCustomer(email) == null) {
                    System.out.println("Customer not found. Please create an account first.");
                    return;
                }

                System.out.println("What room number would you like to reserve");
                String roomNumber = scanner.nextLine();

                IRoom room = hotelResource.getRoom(roomNumber);
                if (room == null) {
                    System.out.println("Room not found.");
                    return;
                }

                Reservation reservation = hotelResource.bookARoom(email, room, checkInDate, checkOutDate);
                System.out.println(reservation);
            }
        } catch (ParseException e) {
            System.out.println("Error: Invalid date format. Please use mm/dd/yyyy");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void seeMyReservations() {
        try {
            System.out.println("Enter Email format: name@domain.com");
            String email = scanner.nextLine();

            Collection<Reservation> reservations = hotelResource.getCustomersReservations(email);

            if (reservations == null || reservations.isEmpty()) {
                System.out.println("No reservations found.");
            } else {
                for (Reservation reservation : reservations) {
                    System.out.println(reservation);
                    System.out.println("----------------------------");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void createAccount() {
        try {
            System.out.println("Enter Email format: name@domain.com");
            String email = scanner.nextLine();

            System.out.println("First Name");
            String firstName = scanner.nextLine();

            System.out.println("Last Name");
            String lastName = scanner.nextLine();

            hotelResource.createACustomer(email, firstName, lastName);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error creating account: " + e.getMessage());
        }
    }
}