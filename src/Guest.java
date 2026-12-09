public class Guest extends User {

    public Guest(String name) {
        super(name);
    }

    @Override
    public String getRole() {
        return "Клиент";
    }

    @Override
    public String greeting() {
        return super.greeting() + " Добро пожаловать в наш отель.";
    }
}
