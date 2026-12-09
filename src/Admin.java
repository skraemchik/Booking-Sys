public class Admin extends User {
    private String password;

    public Admin(String name, String password) {
        super(name);
        this.password = password;
    }

    public boolean checkPassword(String input) {
        if (input == null) {
            return false;
        }
        return password.equals(input);
    }

    @Override
    public String getRole() {
        return "Админ";
    }

    @Override
    public String greeting() {
        return super.greeting() + " Режим администратора.";
    }
}
