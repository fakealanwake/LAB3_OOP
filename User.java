package lab4;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class User {
    private final String name;
    private final double x;
    private final double y;
    private final List<Order> orders = new ArrayList<>();
    private final Boolean acceptPartial;

    public User(String name, double x, double y) {
        this(name, x, y, Boolean.TRUE);
    }

    public User(String name, double x, double y, Boolean acceptPartial) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("у пользователя должно быть имя");
        }
        this.name = name.trim();
        this.x = coord(x, "x");
        this.y = coord(y, "y");
        this.acceptPartial = acceptPartial;
    }

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Order placeOrder(OrderPoint point, Map<Integer, Integer> items) {
        Order order = point.receiveOrder(this, Basket.normalize(items));
        orders.add(order);
        return order;
    }

    public boolean confirmPartialOrder(Map<Integer, Integer> missing, Map<Integer, String> labels) {
        List<String> parts = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : new TreeMap<>(missing).entrySet()) {
            String label = labels.getOrDefault(entry.getKey(), "id " + entry.getKey());
            parts.add(label + " ×" + entry.getValue());
        }
        System.out.println("  Вопрос клиенту " + name + ": нет в наличии ("
                + String.join(", ", parts) + "). Оставить заказ без этого?");
        System.out.println("  " + name + ": " + (acceptPartial ? "да" : "нет"));
        return acceptPartial;
    }

    private static double coord(double value, String axis) {
        if (value < 1 || value > 100) {
            throw new IllegalArgumentException("координата " + axis + " должна быть от 1 до 100");
        }
        return value;
    }
}
