public class SingleRoom extends Room {

    public SingleRoom(int number, double pricePerNight) {
        super(number, pricePerNight);
    }

    public SingleRoom(int number) {
        super(number, 50.0);
    }

    @Override
    public String getType() {
        return "Single";
    }

    @Override
    public int getCapacity() {
        return 1;
    }

    @Override
    public double calculatePrice(int nights) {
        if (nights <= 0) {
            return 0;
        }
        return nights * getPricePerNight();
    }
}
