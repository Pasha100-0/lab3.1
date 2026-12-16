package model;

public class Option {
    private final String name;
    private final double price;

    public Option(String name, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя опции не может быть пустым!");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Цена опции не может быть отрицательной!");
        }
        this.name = name;
        this.price = price;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
}