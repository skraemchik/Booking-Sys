/**
 * Интерфейс: общее поведение всего, что можно забронировать.
 */
public interface Bookable {
    double calculatePrice(int nights);

    String getType();
}
