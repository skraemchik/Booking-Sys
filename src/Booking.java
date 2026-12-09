import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {
    private int id;
    private Room room;
    private Guest guest;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double totalPrice;

    public Booking(int id, Room room, Guest guest, LocalDate checkIn, LocalDate checkOut) {
        this.id = id;
        this.room = room;
        this.guest = guest;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        // Полиморфизм: цена считается по правилам конкретного типа номера
        this.totalPrice = room.calculatePrice(getNights());
    }

    public int getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public Guest getGuest() {
        return guest;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public int getNights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    /** Пересекаются ли даты этой брони с запрошенным периодом. */
    public boolean overlaps(LocalDate in, LocalDate out) {
        return in.isBefore(checkOut) && out.isAfter(checkIn);
    }

    @Override
    public String toString() {
        return "Бронь #" + id + " | номер " + room.getNumber() + " (" + room.getType() + ")"
                + " | " + guest.getName() + " | " + checkIn + " -> " + checkOut
                + " | ночей: " + getNights() + " | итого: " + totalPrice + " $";
    }
}
