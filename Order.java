package lab4;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Order {
    private final User user;
    private final Map<Integer, Integer> requested;
    private Map<Integer, Integer> items = new LinkedHashMap<>();
    private Map<Integer, Integer> missing = new LinkedHashMap<>();
    private String status = "создан";
    private String reason = "";
    private Warehouse warehouse;
    private Picker picker;
    private Courier courier;
    private Double expectedSeconds;
    private Double actualSeconds;
    private Double createdAt;
    private Double deliveredAt;

    public Order(User user, Map<Integer, Integer> requested) {
        this.user = user;
        this.requested = new LinkedHashMap<>(requested);
    }

    public User getUser() {
        return user;
    }

    public Map<Integer, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }

    public Map<Integer, Integer> getMissing() {
        return Collections.unmodifiableMap(missing);
    }

    public String getStatus() {
        return status;
    }

    public String getReason() {
        return reason;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public Picker getPicker() {
        return picker;
    }

    public Courier getCourier() {
        return courier;
    }

    public Double getExpectedSeconds() {
        return expectedSeconds;
    }

    public Double getActualSeconds() {
        return actualSeconds;
    }

    public Double getDeliveredAt() {
        return deliveredAt;
    }

    void setItems(Map<Integer, Integer> items) {
        this.items = new LinkedHashMap<>(items);
    }

    void setMissing(Map<Integer, Integer> missing) {
        this.missing = new LinkedHashMap<>(missing);
    }

    void setStatus(String status) {
        this.status = status;
    }

    void setReason(String reason) {
        this.reason = reason;
    }

    void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    void setPicker(Picker picker) {
        this.picker = picker;
    }

    void setCourier(Courier courier) {
        this.courier = courier;
    }

    void setExpectedSeconds(double expectedSeconds) {
        this.expectedSeconds = expectedSeconds;
    }

    void setActualSeconds(double actualSeconds) {
        this.actualSeconds = actualSeconds;
    }

    void setCreatedAt(double createdAt) {
        this.createdAt = createdAt;
    }

    void setDeliveredAt(double deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public String describe() {
        String who = user.getName();
        if ("доставлен".equals(status)) {
            String where = warehouse == null ? "—" : warehouse.getName();
            return "Заказ " + who + " со склада «" + where + "»: " + items
                    + ", ожидание " + expectedSeconds + " сек, факт "
                    + actualSeconds + " сек, курьер " + courier.getName();
        }
        return "Заказ " + who + ": " + status + " (" + reason + ")";
    }
}
