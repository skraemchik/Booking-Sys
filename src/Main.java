import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String ADMIN_PASSWORD = "admin123";

    public static void main(String[] args) {
        Hotel hotel = new Hotel("Grand Bishkek Hotel");
        fillDemoRooms(hotel);

        boolean running = true;
        while (running) {
            System.out.println("\n=== " + hotel.getName() + " ===");
            System.out.println("1. Войти как клиент");
            System.out.println("2. Войти как админ");
            System.out.println("0. Выход");
            int choice = readInt("Выбор: ");
            switch (choice) {
                case 1:
                    clientSession(hotel);
                    break;
                case 2:
                    adminSession(hotel);
                    break;
                case 0:
                    running = false;
                    System.out.println("До свидания!");
                    break;
                default:
                    System.out.println("Неверный пункт меню.");
            }
        }
    }

    private static void fillDemoRooms(Hotel hotel) {
        // Полиморфизм: массив/коллекция родительского типа хранит дочерние объекты
        for (int i = 1; i <= 5; i++) {
            hotel.addRoom(new SingleRoom(100 + i, 50));
            hotel.addRoom(new DoubleRoom(200 + i, 80));
            hotel.addRoom(new SuiteRoom(300 + i, 150));
        }
    }

    // ---------- Клиент ----------

    private static void clientSession(Hotel hotel) {
        System.out.print("Введите ваше имя: ");
        String name = scanner.nextLine();
        if (name.trim().isEmpty()) {
            System.out.println("Имя не может быть пустым.");
            return;
        }
        Guest guest = new Guest(name);
        User user = guest; // полиморфизм: вызов переопределённых методов через тип User
        System.out.println(user.greeting());

        boolean active = true;
        while (active) {
            System.out.println("\n--- Меню (" + user.getRole() + ") ---");
            System.out.println("1. Все номера");
            System.out.println("2. Фильтр по типу (Single/Double/Suite)");
            System.out.println("3. Фильтр по максимальной цене");
            System.out.println("4. Свободные номера на даты");
            System.out.println("5. Забронировать номер");
            System.out.println("6. Мои брони");
            System.out.println("7. Отменить бронь");
            System.out.println("0. Назад");
            int choice = readInt("Выбор: ");
            switch (choice) {
                case 1:
                    printRooms(hotel.getAllRooms());
                    break;
                case 2:
                    System.out.print("Тип: ");
                    printRooms(hotel.filterRooms(scanner.nextLine().trim()));
                    break;
                case 3:
                    printRooms(hotel.filterRooms(readDouble("Макс. цена за ночь: ")));
                    break;
                case 4:
                    searchFree(hotel);
                    break;
                case 5:
                    bookRoom(hotel, guest);
                    break;
                case 6:
                    printBookings(hotel.getBookingsByGuest(guest.getName()));
                    break;
                case 7:
                    int id = readInt("Номер брони: ");
                    if (hotel.cancelBooking(id, guest)) {
                        System.out.println("Бронь #" + id + " отменена.");
                    }
                    break;
                case 0:
                    active = false;
                    break;
                default:
                    System.out.println("Неверный пункт меню.");
            }
        }
    }

    private static void searchFree(Hotel hotel) {
        LocalDate in = readDate("Дата заезда (гггг-мм-дд): ");
        LocalDate out = readDate("Дата выезда (гггг-мм-дд): ");
        if (in == null || out == null) {
            return;
        }
        if (!out.isAfter(in)) {
            System.out.println("Дата выезда должна быть позже даты заезда.");
            return;
        }
        printRooms(hotel.searchFreeRooms(in, out));
    }

    private static void bookRoom(Hotel hotel, Guest guest) {
        int number = readInt("Номер комнаты: ");
        LocalDate in = readDate("Дата заезда (гггг-мм-дд): ");
        LocalDate out = readDate("Дата выезда (гггг-мм-дд): ");
        if (in == null || out == null) {
            return;
        }
        Booking booking = hotel.bookRoom(number, guest, in, out);
        if (booking != null) {
            System.out.println("Забронировано! " + booking);
        }
    }

    // ---------- Админ ----------

    private static void adminSession(Hotel hotel) {
        Admin admin = new Admin("Admin", ADMIN_PASSWORD);
        boolean ok = false;
        int attempts = 0;
        while (!ok && attempts < 3) {
            System.out.print("Пароль админа: ");
            ok = admin.checkPassword(scanner.nextLine());
            if (!ok) {
                attempts++;
                System.out.println("Неверный пароль (" + attempts + "/3).");
            }
        }
        if (!ok) {
            return;
        }
        User user = admin;
        System.out.println(user.greeting());

        boolean active = true;
        while (active) {
            System.out.println("\n--- Меню (" + user.getRole() + ") ---");
            System.out.println("1. Все номера");
            System.out.println("2. Добавить номер");
            System.out.println("3. Удалить номер");
            System.out.println("4. Изменить цену номера");
            System.out.println("5. Все брони");
            System.out.println("6. Отменить любую бронь");
            System.out.println("0. Назад");
            int choice = readInt("Выбор: ");
            switch (choice) {
                case 1:
                    printRooms(hotel.getAllRooms());
                    break;
                case 2:
                    addRoom(hotel);
                    break;
                case 3:
                    if (hotel.removeRoom(readInt("Номер комнаты: "))) {
                        System.out.println("Номер удалён.");
                    }
                    break;
                case 4:
                    changePrice(hotel);
                    break;
                case 5:
                    printBookings(hotel.getAllBookings());
                    break;
                case 6:
                    int id = readInt("Номер брони: ");
                    if (hotel.cancelBooking(id)) {
                        System.out.println("Бронь #" + id + " отменена.");
                    }
                    break;
                case 0:
                    active = false;
                    break;
                default:
                    System.out.println("Неверный пункт меню.");
            }
        }
    }

    private static void addRoom(Hotel hotel) {
        System.out.println("Тип: 1 - Single, 2 - Double, 3 - Suite");
        int type = readInt("Выбор: ");
        if (type < 1 || type > 3) {
            System.out.println("Неверный тип.");
            return;
        }
        int number = readInt("Номер комнаты: ");
        double price = readDouble("Цена за ночь: ");
        if (number <= 0 || price <= 0) {
            System.out.println("Номер и цена должны быть положительными.");
            return;
        }
        Room room;
        if (type == 1) {
            room = new SingleRoom(number, price);
        } else if (type == 2) {
            room = new DoubleRoom(number, price);
        } else {
            room = new SuiteRoom(number, price);
        }
        if (hotel.addRoom(room)) {
            System.out.println("Добавлено: " + room);
        }
    }

    private static void changePrice(Hotel hotel) {
        Room room = hotel.findRoomByNumber(readInt("Номер комнаты: "));
        if (room == null) {
            System.out.println("Номер не найден.");
            return;
        }
        if (room.setPricePerNight(readDouble("Новая цена за ночь: "))) {
            System.out.println("Обновлено: " + room);
        }
    }

    // ---------- Вывод и ввод ----------

    private static void printRooms(Room[] rooms) {
        if (rooms.length == 0) {
            System.out.println("Ничего не найдено.");
            return;
        }
        for (int i = 0; i < rooms.length; i++) {
            System.out.println(rooms[i]);
        }
    }

    private static void printBookings(Booking[] bookings) {
        if (bookings.length == 0) {
            System.out.println("Броней нет.");
            return;
        }
        for (int i = 0; i < bookings.length; i++) {
            System.out.println(bookings[i]);
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Введите число.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        try {
            return LocalDate.parse(line);
        } catch (DateTimeParseException e) {
            System.out.println("Неверный формат даты, нужно гггг-мм-дд.");
            return null;
        }
    }
}
