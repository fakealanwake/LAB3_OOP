package lab4;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Warehouse implements OrderPoint {
    // сборка одного id товара, а не каждой штуки
    public static final int SECONDS_PER_PRODUCT = 45;
    public static final int EXIT_WAREHOUSE_SECONDS = 60;
    public static final int HANDOVER_SECONDS = 60;
    public static final int SECONDS_PER_DISTANCE = 30;

    private final String name;
    private final double x;
    private final double y;
    private final Clock clock;
    private final double openFrom;
    private final double openUntil;
    private final Map<Integer, Integer> stock = new LinkedHashMap<>();
    private final Map<Integer, String> names = new LinkedHashMap<>();
    private final List<Worker> workers = new ArrayList<>();

    public Warehouse(String name, double x, double y, Clock clock) {
        this(name, x, y, clock, 0, 24);
    }

    public Warehouse(String name, double x, double y, Clock clock, double openFrom, double openUntil) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("у склада должно быть название");
        }
        if (openFrom < 0 || openFrom > 24 || openUntil < 0 || openUntil > 24) {
            throw new IllegalArgumentException("часы работы склада должны быть от 0 до 24");
        }
        if (openFrom == openUntil) {
            throw new IllegalArgumentException("у склада должен быть ненулевой интервал работы");
        }
        this.name = name.trim();
        this.x = coord(x, "x");
        this.y = coord(y, "y");
        this.clock = clock;
        this.openFrom = openFrom;
        this.openUntil = openUntil;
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

    public void register(Product product) {
        names.put(product.getId(), product.getName());
    }

    public int stockOf(int productId) {
        return stock.getOrDefault(productId, 0);
    }

    public boolean isOpen() {
        return isOpen(clock.now());
    }

    public boolean isOpen(double moment) {
        double hour = (moment / 3600.0) % 24;
        if (openFrom < openUntil) {
            return openFrom <= hour && hour < openUntil;
        }
        return hour >= openFrom || hour < openUntil;
    }

    public Map<Integer, Integer> orderSupply(Supplier supplier, Map<Integer, Integer> request) {
        Map<Integer, Integer> shipped = supplier.ship(Basket.normalize(request));
        for (Map.Entry<Integer, Integer> entry : shipped.entrySet()) {
            stock.merge(entry.getKey(), entry.getValue(), Integer::sum);
        }
        System.out.println("Склад «" + name + "»: поставщик «" + supplier.getName() + "» привёз " + shipped);
        return shipped;
    }

    void takeWorker(Worker worker, double hours) {
        if (!workers.contains(worker)) {
            workers.add(worker);
        }
        worker.beginShift(clock, hours);
    }

    public Double estimateDelivery(User user, Map<Integer, Integer> items) {
        Map<Integer, Integer> normalized = Basket.normalize(items);
        if (!isOpen()) {
            return null;
        }
        Split split = split(normalized);
        if (split.fulfilled.isEmpty()) {
            return null;
        }
        Plan plan = plan(user, split.fulfilled);
        if (plan == null) {
            return null;
        }
        return plan.deliveredAt - clock.now();
    }

    @Override
    public Order receiveOrder(User user, Map<Integer, Integer> items) {
        Map<Integer, Integer> normalized = Basket.normalize(items);
        double createdAt = clock.now();
        Order order = new Order(user, normalized);
        order.setCreatedAt(createdAt);
        order.setWarehouse(this);

        if (!isOpen()) {
            order.setStatus("отменён");
            order.setReason("склад закрыт");
            System.out.println("Склад «" + name + "» закрыт, заказ " + user.getName() + " не принят");
            return order;
        }

        Split split = split(normalized);
        order.setMissing(split.missing);
        if (split.fulfilled.isEmpty()) {
            order.setStatus("отменён");
            order.setReason("нет товара");
            System.out.println("Склад «" + name + "» не нашёл товары для " + user.getName());
            return order;
        }

        if (!split.missing.isEmpty() && !user.confirmPartialOrder(split.missing, labels(split.missing))) {
            order.setStatus("отменён");
            order.setReason("клиент отказался");
            System.out.println("Заказ " + user.getName() + " отменён целиком");
            return order;
        }

        Plan plan = plan(user, split.fulfilled);
        if (plan == null) {
            order.setStatus("отменён");
            order.setReason("нет свободных сотрудников");
            System.out.println("Склад «" + name + "» не может собрать заказ " + user.getName()
                    + ": нет свободных сотрудников");
            return order;
        }

        for (Map.Entry<Integer, Integer> entry : split.fulfilled.entrySet()) {
            stock.put(entry.getKey(), stock.get(entry.getKey()) - entry.getValue());
        }

        order.setItems(split.fulfilled);
        order.setExpectedSeconds(plan.deliveredAt - createdAt);

        List<Courier> excluded = new ArrayList<>();
        Courier chosen = null;
        double pickupAt = 0;
        while (true) {
            Timed<Courier> found = selectCourier(plan.assemblyEnd, excluded);
            if (found == null) {
                break;
            }
            if (found.who.showsUp()) {
                chosen = found.who;
                pickupAt = found.at;
                break;
            }
            found.who.applyFine(Worker.NO_SHOW_FINE);
            System.out.println("Курьер " + found.who.getName() + " не явился на склад «" + name
                    + "», штраф " + Worker.NO_SHOW_FINE + " р.");
            excluded.add(found.who);
        }

        if (chosen == null) {
            restore(split.fulfilled);
            order.setItems(new LinkedHashMap<>());
            order.setStatus("отменён");
            order.setReason("курьер не пришёл");
            System.out.println("Заказ " + user.getName() + " снят: курьер не явился, товар вернули на сток");
            return order;
        }

        plan.picker.reserveUntil(plan.assemblyEnd);
        double deliveredAt = pickupAt + plan.deliverySeconds;
        chosen.reserveUntil(deliveredAt + plan.returnTime);

        order.setPicker(plan.picker);
        order.setCourier(chosen);
        order.setDeliveredAt(deliveredAt);
        order.setActualSeconds(deliveredAt - createdAt);
        order.setStatus("доставлен");
        System.out.println("Склад «" + name + "» собрал заказ " + user.getName() + " ("
                + order.getItems() + ") за " + (plan.assemblyEnd - plan.start)
                + " сек, доставка " + plan.deliverySeconds + " сек, курьер " + chosen.getName());
        return order;
    }

    private Split split(Map<Integer, Integer> items) {
        Map<Integer, Integer> fulfilled = new LinkedHashMap<>();
        Map<Integer, Integer> missing = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            int have = stock.getOrDefault(entry.getKey(), 0);
            int take = Math.min(have, entry.getValue());
            if (take > 0) {
                fulfilled.put(entry.getKey(), take);
            }
            if (take < entry.getValue()) {
                missing.put(entry.getKey(), entry.getValue() - take);
            }
        }
        return new Split(fulfilled, missing);
    }

    private Plan plan(User user, Map<Integer, Integer> items) {
        double moment = clock.now();
        double assembly = SECONDS_PER_PRODUCT * (double) items.size();
        PickerSlot picker = selectPicker(moment, assembly);
        if (picker == null) {
            return null;
        }
        Timed<Courier> courier = selectCourier(picker.end, List.of());
        if (courier == null) {
            return null;
        }
        double distance = Math.hypot(x - user.getX(), y - user.getY());
        double walk = distance * SECONDS_PER_DISTANCE;
        double delivery = EXIT_WAREHOUSE_SECONDS + walk + HANDOVER_SECONDS;
        Plan plan = new Plan();
        plan.picker = picker.picker;
        plan.start = picker.start;
        plan.assemblyEnd = picker.end;
        plan.deliveredAt = courier.at + delivery;
        plan.returnTime = walk;
        plan.deliverySeconds = delivery;
        return plan;
    }

    private PickerSlot selectPicker(double moment, double assembly) {
        PickerSlot best = null;
        for (Worker worker : workers) {
            if (!(worker instanceof Picker picker) || !picker.isOnShift()) {
                continue;
            }
            double start = Math.max(moment, picker.getFreeAt());
            double end = start + assembly;
            if (end > picker.getShiftEnd()) {
                continue;
            }
            if (best == null || start < best.start || (start == best.start && picker.getName().compareTo(best.picker.getName()) < 0)) {
                best = new PickerSlot(start, end, picker);
            }
        }
        return best;
    }

    private Timed<Courier> selectCourier(double assemblyEnd, List<Courier> excluded) {
        Timed<Courier> best = null;
        for (Worker worker : workers) {
            if (!(worker instanceof Courier courier) || excluded.contains(courier) || !courier.isOnShift()) {
                continue;
            }
            double pickup = Math.max(assemblyEnd, courier.getFreeAt());
            if (pickup >= courier.getShiftEnd()) {
                continue;
            }
            if (best == null || pickup < best.at || (pickup == best.at && courier.getName().compareTo(best.who.getName()) < 0)) {
                best = new Timed<>(pickup, courier);
            }
        }
        return best;
    }

    private void restore(Map<Integer, Integer> items) {
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            stock.merge(entry.getKey(), entry.getValue(), Integer::sum);
        }
    }

    private Map<Integer, String> labels(Map<Integer, Integer> missing) {
        Map<Integer, String> result = new LinkedHashMap<>();
        for (Integer productId : missing.keySet()) {
            result.put(productId, names.getOrDefault(productId, "id " + productId));
        }
        return result;
    }

    private static double coord(double value, String axis) {
        if (value < 1 || value > 100) {
            throw new IllegalArgumentException("координата " + axis + " должна быть от 1 до 100");
        }
        return value;
    }

    private static final class Split {
        private final Map<Integer, Integer> fulfilled;
        private final Map<Integer, Integer> missing;

        private Split(Map<Integer, Integer> fulfilled, Map<Integer, Integer> missing) {
            this.fulfilled = fulfilled;
            this.missing = missing;
        }
    }

    private static final class Plan {
        private Picker picker;
        private double start;
        private double assemblyEnd;
        private double deliveredAt;
        private double returnTime;
        private double deliverySeconds;
    }

    private static final class PickerSlot {
        private final double start;
        private final double end;
        private final Picker picker;

        private PickerSlot(double start, double end, Picker picker) {
            this.start = start;
            this.end = end;
            this.picker = picker;
        }
    }

    private static final class Timed<T> {
        private final double at;
        private final T who;

        private Timed(double at, T who) {
            this.at = at;
            this.who = who;
        }
    }
}
