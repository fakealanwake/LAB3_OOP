package lab4;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class DeliveryService implements OrderPoint {
    private final List<Warehouse> warehouses;

    public DeliveryService(Warehouse... warehouses) {
        if (warehouses == null || warehouses.length == 0) {
            throw new IllegalArgumentException("нужен хотя бы один склад");
        }
        this.warehouses = List.copyOf(Arrays.asList(warehouses));
    }

    @Override
    public Order receiveOrder(User user, Map<Integer, Integer> items) {
        Map<Integer, Integer> normalized = Basket.normalize(items);
        Warehouse best = null;
        double bestEta = 0;
        for (Warehouse warehouse : warehouses) {
            Double eta = warehouse.estimateDelivery(user, normalized);
            if (eta == null) {
                continue;
            }
            if (best == null || eta < bestEta || (eta == bestEta && warehouse.getName().compareTo(best.getName()) < 0)) {
                best = warehouse;
                bestEta = eta;
            }
        }
        if (best == null) {
            Order order = new Order(user, normalized);
            order.setStatus("отменён");
            order.setReason("нет подходящего склада");
            System.out.println("Ни один склад не взял заказ " + user.getName());
            return order;
        }
        System.out.println("Заказ " + user.getName() + " отдан складу «" + best.getName()
                + "»: ожидание " + bestEta + " сек");
        return best.receiveOrder(user, normalized);
    }
}
