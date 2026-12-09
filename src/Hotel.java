import java.time.LocalDate;

/**
 * Отель: хранит номера и брони в массивах, все операции сделаны вручную циклами.
 */
public class Hotel {
    private String name;
    private Room[] rooms = new Room[50];
    private int roomCount = 0;
    private Booking[] bookings = new Booking[200];
    private int bookingCount = 0;
    private int nextBookingId = 1;

    public Hotel(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    // ---------- Номера ----------

    public boolean addRoom(Room room) {
        if (room == null) {
            System.out.println("Ошибка: номер не задан.");
            return false;
        }
        if (roomCount >= rooms.length) {
            System.out.println("Ошибка: в отеле нет места для новых номеров (максимум " + rooms.length + ").");
            return false;
        }
        if (findRoomByNumber(room.getNumber()) != null) {
            System.out.println("Ошибка: номер " + room.getNumber() + " уже существует.");
            return false;
        }
        rooms[roomCount] = room;
        roomCount++;
        return true;
    }

    public Room findRoomByNumber(int number) {
        for (int i = 0; i < roomCount; i++) {
            if (rooms[i].getNumber() == number) {
                return rooms[i];
            }
        }
        return null;
    }

    public boolean removeRoom(int number) {
        int index = -1;
        for (int i = 0; i < roomCount; i++) {
            if (rooms[i].getNumber() == number) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            System.out.println("Ошибка: номер " + number + " не найден.");
            return false;
        }
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].getRoom().getNumber() == number) {
                System.out.println("Ошибка: нельзя удалить номер с активными бронями.");
                return false;
            }
        }
        // Сдвигаем элементы влево
        for (int i = index; i < roomCount - 1; i++) {
            rooms[i] = rooms[i + 1];
        }
        roomCount--;
        rooms[roomCount] = null;
        return true;
    }

    public Room[] getAllRooms() {
        Room[] result = new Room[roomCount];
        for (int i = 0; i < roomCount; i++) {
            result[i] = rooms[i];
        }
        return result;
    }

    // Перегрузка методов: фильтр по типу и фильтр по цене
    public Room[] filterRooms(String type) {
        Room[] temp = new Room[roomCount];
        int count = 0;
        for (int i = 0; i < roomCount; i++) {
            if (rooms[i].getType().equalsIgnoreCase(type)) {
                temp[count] = rooms[i];
                count++;
            }
        }
        return trimRooms(temp, count);
    }

    public Room[] filterRooms(double maxPrice) {
        Room[] temp = new Room[roomCount];
        int count = 0;
        for (int i = 0; i < roomCount; i++) {
            if (rooms[i].getPricePerNight() <= maxPrice) {
                temp[count] = rooms[i];
                count++;
            }
        }
        return trimRooms(temp, count);
    }

    public Room[] searchFreeRooms(LocalDate in, LocalDate out) {
        Room[] temp = new Room[roomCount];
        int count = 0;
        for (int i = 0; i < roomCount; i++) {
            if (isRoomFree(rooms[i], in, out)) {
                temp[count] = rooms[i];
                count++;
            }
        }
        return trimRooms(temp, count);
    }

    public boolean isRoomFree(Room room, LocalDate in, LocalDate out) {
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].getRoom().getNumber() == room.getNumber() && bookings[i].overlaps(in, out)) {
                return false;
            }
        }
        return true;
    }

    private Room[] trimRooms(Room[] temp, int count) {
        Room[] result = new Room[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    // ---------- Брони ----------

    public Booking bookRoom(int roomNumber, Guest guest, LocalDate in, LocalDate out) {
        if (guest == null) {
            System.out.println("Ошибка: клиент не задан.");
            return null;
        }
        if (in == null || out == null) {
            System.out.println("Ошибка: даты не заданы.");
            return null;
        }
        if (in.isBefore(LocalDate.now())) {
            System.out.println("Ошибка: нельзя бронировать в прошлом.");
            return null;
        }
        if (!out.isAfter(in)) {
            System.out.println("Ошибка: дата выезда должна быть позже даты заезда.");
            return null;
        }
        Room room = findRoomByNumber(roomNumber);
        if (room == null) {
            System.out.println("Ошибка: номер " + roomNumber + " не найден.");
            return null;
        }
        if (!isRoomFree(room, in, out)) {
            System.out.println("Ошибка: номер " + roomNumber + " занят на эти даты.");
            return null;
        }
        if (bookingCount >= bookings.length) {
            System.out.println("Ошибка: достигнут лимит броней (" + bookings.length + ").");
            return null;
        }
        Booking booking = new Booking(nextBookingId, room, guest, in, out);
        nextBookingId++;
        bookings[bookingCount] = booking;
        bookingCount++;
        return booking;
    }

    // Перегрузка: админ отменяет любую бронь, клиент только свою
    public boolean cancelBooking(int id) {
        int index = findBookingIndex(id);
        if (index == -1) {
            System.out.println("Ошибка: бронь #" + id + " не найдена.");
            return false;
        }
        removeBookingAt(index);
        return true;
    }

    public boolean cancelBooking(int id, Guest guest) {
        int index = findBookingIndex(id);
        if (index == -1) {
            System.out.println("Ошибка: бронь #" + id + " не найдена.");
            return false;
        }
        if (!bookings[index].getGuest().getName().equalsIgnoreCase(guest.getName())) {
            System.out.println("Ошибка: это чужая бронь.");
            return false;
        }
        removeBookingAt(index);
        return true;
    }

    public Booking[] getBookingsByGuest(String guestName) {
        Booking[] temp = new Booking[bookingCount];
        int count = 0;
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].getGuest().getName().equalsIgnoreCase(guestName)) {
                temp[count] = bookings[i];
                count++;
            }
        }
        Booking[] result = new Booking[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    public Booking[] getAllBookings() {
        Booking[] result = new Booking[bookingCount];
        for (int i = 0; i < bookingCount; i++) {
            result[i] = bookings[i];
        }
        return result;
    }

    private int findBookingIndex(int id) {
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private void removeBookingAt(int index) {
        for (int i = index; i < bookingCount - 1; i++) {
            bookings[i] = bookings[i + 1];
        }
        bookingCount--;
        bookings[bookingCount] = null;
    }
}
