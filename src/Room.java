/**
 * Абстрактный класс номера. Общие поля и логика для всех типов номеров.
 */
public abstract class Room implements Bookable {
    private int number;
    private double pricePerNight;

    // Перегрузка конструкторов
    public Room(int number, double pricePerNight) {
        setNumber(number);
        setPricePerNight(pricePerNight);
    }

    public Room(int number) {
        this(number, 50.0);
    }

    public int getNumber() {
        return number;
    }

    public boolean setNumber(int number) {
        if (number <= 0) {
            System.out.println("Ошибка: номер комнаты должен быть положительным.");
            return false;
        }
        this.number = number;
        return true;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public boolean setPricePerNight(double pricePerNight) {
        if (pricePerNight <= 0) {
            System.out.println("Ошибка: цена за ночь должна быть больше нуля.");
            return false;
        }
        this.pricePerNight = pricePerNight;
        return true;
    }

    public abstract int getCapacity();

    @Override
    public String toString() {
        return "Номер " + number + " | " + getType() + " | мест: " + getCapacity()
                + " | " + pricePerNight + " $/ночь";
    }
}
