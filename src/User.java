/**
 * Родительский класс пользователей. Наследники: Guest, Admin.
 */
public class User {
    private String name;

    public User(String name) {
        setName(name);
    }

    public String getName() {
        return name;
    }

    public boolean setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Ошибка: имя не может быть пустым.");
            return false;
        }
        this.name = name.trim();
        return true;
    }

    public String getRole() {
        return "Пользователь";
    }

    public String greeting() {
        return "Здравствуйте, " + name + "!";
    }
}
