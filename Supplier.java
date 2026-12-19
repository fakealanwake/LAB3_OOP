package lab4;

import java.util.LinkedHashMap;
import java.util.Map;

public class Supplier {
    private final String name;
    private final Map<Integer, Integer> stock;

    public Supplier(String name, Map<Integer, Integer> stock) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("у поставщика должно быть имя");
        }
        this.name = name.trim();
        this.stock = stock == null || stock.isEmpty()
                ? new LinkedHashMap<>()
                : Basket.normalize(stock);
    }

    public String getName() {
        return name;
    }

    public int stockOf(int productId) {
        return stock.getOrDefault(productId, 0);
    }

    public Map<Integer, Integer> ship(Map<Integer, Integer> request) {
        Map<Integer, Integer> shipped = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> entry : request.entrySet()) {
            int have = stock.getOrDefault(entry.getKey(), 0);
            int give = Math.min(have, entry.getValue());
            if (give <= 0) {
                continue;
            }
            stock.put(entry.getKey(), have - give);
            shipped.put(entry.getKey(), give);
        }
        return shipped;
    }
}
