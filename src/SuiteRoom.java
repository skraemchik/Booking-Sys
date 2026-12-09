public class SuiteRoom extends Room {
    private static final double SERVICE_FEE = 25.0;

    public SuiteRoom(int number, double pricePerNight) {
        super(number, pricePerNight);
    }

    public SuiteRoom(int number) {
        super(number, 150.0);
    }

    @Override
    public String getType() {
        return "Suite";
    }

    @Override
    public int getCapacity() {
        return 4;
    }

    /** К стоимости добавляется фиксированный сервисный сбор. */
    @Override
    public double calculatePrice(int nights) {
        if (nights <= 0) {
            return 0;
        }
        return nights * getPricePerNight() + SERVICE_FEE;
    }
}
