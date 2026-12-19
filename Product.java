package lab4;

public class Product {
    private final int id;
    private final String name;

    public Product(int id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("у товара должно быть название");
        }
        this.id = id;
        this.name = name.trim();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
