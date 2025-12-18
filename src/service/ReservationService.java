package service;

import model.Customer;
import model.IRoom;
import model.Reservation;
import java.util.*;

public class ReservationService {
    
    private static ReservationService instance;
    private final Map<String, IRoom> rooms;
    private final Collection<Reservation> reservations;

    private ReservationService() {
        rooms = new HashMap<>();
        reservations = new ArrayList<>();
    }

    public static ReservationService getInstance() {
        if (instance == null) {
            instance = new ReservationService();
        }
        return instance;
    }

    public void addRoom(IRoom room) {
        rooms.put(room.getRoomNumber(), room);
    }

    public IRoom getARoom(String roomId) {
        return rooms.get(roomId);
    }

    public Reservation reserveARoom(Customer customer, IRoom room, Date checkInDate, Date checkOutDate) {
        Reservation reservation = new Reservation(customer, room, checkInDate, checkOutDate);
        reservations.add(reservation);
        return reservation;
    }

    public Collection<IRoom> findRooms(Date checkInDate, Date checkOutDate) {
        Collection<IRoom> availableRooms = new ArrayList<>();
        Collection<IRoom> reservedRooms = new ArrayList<>();

        // Find all reserved rooms for the given date range
        for (Reservation reservation : reservations) {
            if (isOverlapping(reservation, checkInDate, checkOutDate)) {
                reservedRooms.add(reservation.getRoom());
            }
        }

        // Find available rooms
        for (IRoom room : rooms.values()) {
            if (!reservedRooms.contains(room)) {
                availableRooms.add(room);
            }
        }

        return availableRooms;
    }

    private boolean isOverlapping(Reservation reservation, Date checkInDate, Date checkOutDate) {
        return !(checkOutDate.before(reservation.getCheckInDate()) || 
                 checkInDate.after(reservation.getCheckOutDate()));
    }

    public Collection<Reservation> getCustomersReservation(Customer customer) {
        Collection<Reservation> customerReservations = new ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.getCustomer().equals(customer)) {
                customerReservations.add(reservation);
            }
        }
        return customerReservations;
    }

    public void printAllReservation() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            for (Reservation reservation : reservations) {
                System.out.println(reservation);
                System.out.println("----------------------------");
            }
        }
    }

    public Collection<IRoom> getAllRooms() {
        return rooms.values();
    }
}