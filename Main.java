package lab4;

import java.util.LinkedHashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        task1();
        task2();
        System.out.println("все проверки прошли");
    }

    private static void task1() {
        System.out.println("=== задание 1, один склад ===");
        Clock clock = new Clock();
        Warehouse warehouse = new Warehouse("Лавка", 50, 50, clock);
        Product milk = new Product(1, "Молоко");
        Product bread = new Product(2, "Хлеб");
        Product cheese = new Product(3, "Сыр");
        warehouse.register(milk);
        warehouse.register(bread);
        warehouse.register(cheese);

        Supplier supplier = new Supplier("Ферма", cart(milk, 10, bread, 1, cheese, 4));
        Map<Integer, Integer> shipped = warehouse.orderSupply(supplier, cart(milk, 6, bread, 5, cheese, 2));
        check(shipped.equals(cart(1, 6, 2, 1, 3, 2)));
        check(warehouse.stockOf(1) == 6 && warehouse.stockOf(2) == 1 && warehouse.stockOf(3) == 2);
        check(supplier.stockOf(1) == 4 && supplier.stockOf(2) == 0);

        Picker picker = new Picker("Анна");
        Courier courier = new Courier("Пётр");
        picker.requestShift(warehouse, 8);
        courier.requestShift(warehouse, 8);

        User user = new User("Ира", 53, 54, true);
        Order order = user.placeOrder(warehouse, cart(milk, 2, bread, 1, 9, 3));
        check("доставлен".equals(order.getStatus()));
        check(order.getItems().equals(cart(1, 2, 2, 1)));
        check(order.getMissing().equals(cart(9, 3)));
        check(warehouse.stockOf(1) == 4 && warehouse.stockOf(2) == 0);
        check(order.getPicker() == picker && order.getCourier() == courier);
        close(order.getActualSeconds(), deliverySeconds(5, 2));
        close(order.getExpectedSeconds(), order.getActualSeconds());

        Order second = user.placeOrder(warehouse, cart(milk, 1));
        check("доставлен".equals(second.getStatus()));
        check(second.getCourier() == courier);
        check(second.getActualSeconds() > order.getActualSeconds());
        check(warehouse.stockOf(1) == 3);

        clock.advanceTo(Math.max(picker.getShiftEnd(), Math.max(courier.getShiftEnd(), courier.getFreeAt())));
        close(picker.finishShift(), Worker.HOURLY_PAY * 8);
        close(courier.finishShift(), Worker.HOURLY_PAY * 8);
        picker.requestShift(warehouse, 2);
        clock.advanceTo(picker.getShiftEnd());
        close(picker.finishShift(), Worker.HOURLY_PAY * 2);
        System.out.println(order.describe());
        System.out.println(second.describe());
    }

    private static void task2() {
        System.out.println("=== задание 2, несколько складов ===");
        Clock clock = new Clock();
        Warehouse near = new Warehouse("Ближний", 50, 50, clock);
        Warehouse far = new Warehouse("Дальний", 1, 1, clock);
        for (Warehouse house : new Warehouse[]{near, far}) {
            house.orderSupply(new Supplier(house.getName(), cart(1, 5)), cart(1, 5));
            new Picker(house.getName()).requestShift(house, 4);
            new Courier(house.getName()).requestShift(house, 4);
        }
        Order chosen = new User("Оля", 50, 60).placeOrder(new DeliveryService(far, near), cart(1, 1));
        check(chosen.getWarehouse() == near);
        close(chosen.getExpectedSeconds(), deliverySeconds(10, 1));
        close(chosen.getActualSeconds(), chosen.getExpectedSeconds());
        System.out.println(chosen.describe());

        clock = new Clock();
        clock.advance(18 * 3600);
        Warehouse day = new Warehouse("Дневной", 50, 50, clock, 9, 18);
        Warehouse night = new Warehouse("Ночной", 1, 1, clock, 18, 1);
        for (Warehouse house : new Warehouse[]{day, night}) {
            house.orderSupply(new Supplier(house.getName(), cart(1, 3)), cart(1, 3));
            new Picker(house.getName()).requestShift(house, 4);
            new Courier(house.getName()).requestShift(house, 4);
        }
        Order nightly = new User("Оля", 50, 60).placeOrder(new DeliveryService(day, night), cart(1, 1));
        check(nightly.getWarehouse() == night && !day.isOpen() && night.isOpen());

        Warehouse shop = new Warehouse("Лавка", 20, 20, new Clock());
        Product milk = new Product(1, "Молоко");
        Product bread = new Product(2, "Хлеб");
        shop.register(milk);
        shop.register(bread);
        shop.orderSupply(new Supplier("Ферма", cart(milk, 5)), cart(milk, 5));
        new Picker("Анна").requestShift(shop, 4);
        new Courier("Пётр").requestShift(shop, 4);
        Order refused = new User("Сергей", 20, 24, false).placeOrder(shop, cart(milk, 1, bread, 1));
        check("отменён".equals(refused.getStatus()));
        check("клиент отказался".equals(refused.getReason()));
        check(shop.stockOf(1) == 5 && refused.getItems().isEmpty());

        Clock payClock = new Clock();
        shop = new Warehouse("Лавка", 40, 40, payClock);
        shop.orderSupply(new Supplier("Ферма", cart(1, 2)), cart(1, 2));
        new Picker("Анна").requestShift(shop, 1);
        Courier absent = new Courier("Аня", 1);
        Courier reliable = new Courier("Борис", 0);
        absent.requestShift(shop, 1);
        reliable.requestShift(shop, 1);
        Order delivered = new User("Ира", 40, 46).placeOrder(shop, cart(1, 1));
        check("доставлен".equals(delivered.getStatus()));
        check(delivered.getCourier() == reliable);
        check(absent.getFines() == Worker.NO_SHOW_FINE);
        payClock.advanceTo(Math.max(absent.getShiftEnd(), Math.max(reliable.getShiftEnd(), reliable.getFreeAt())));
        close(absent.finishShift(), Worker.HOURLY_PAY - Worker.NO_SHOW_FINE);
        close(reliable.finishShift(), Worker.HOURLY_PAY);
        System.out.println(delivered.describe());
    }

    private static Map<Integer, Integer> cart(Object... pairs) {
        Map<Integer, Integer> result = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            int id = pairs[i] instanceof Product product ? product.getId() : (Integer) pairs[i];
            result.merge(id, (Integer) pairs[i + 1], Integer::sum);
        }
        return result;
    }

    private static double deliverySeconds(double distance, int productIds) {
        double walk = distance * Warehouse.SECONDS_PER_DISTANCE;
        return Warehouse.SECONDS_PER_PRODUCT * productIds
                + Warehouse.EXIT_WAREHOUSE_SECONDS + walk + Warehouse.HANDOVER_SECONDS;
    }

    private static void check(boolean condition) {
        if (!condition) {
            throw new AssertionError("проверка не прошла");
        }
    }

    private static void close(double actual, double expected) {
        if (Math.abs(actual - expected) > 1e-6) {
            throw new AssertionError(actual + " != " + expected);
        }
    }
}
