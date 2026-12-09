public class DoubleRoom extends Room {

    public DoubleRoom(int number, double pricePerNight) {
        super(number, pricePerNight);
    }

    public DoubleRoom(int number) {
        super(number, 80.0);
    }

    @Override
    public String getType() {
        return "Double";
    }

    @Override
    public int getCapacity() {
        return 2;
    }

    /** Скидка 10%, если живёшь 5 ночей и больше. */
    @Override
    public double calculatePrice(int nights) {
        if (nights <= 0) {
            return 0;
        }
        double total = nights * getPricePerNight();
        if (nights >= 5) {
            total = total * 0.9;
        }
        return total;
    }
}
