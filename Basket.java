package lab4;

import java.util.LinkedHashMap;
import java.util.Map;

final class Basket {
    private Basket() {
    }

    static Map<Integer, Integer> normalize(Map<Integer, Integer> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("нужно указать хотя бы один товар");
        }
        Map<Integer, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue() <= 0) {
                throw new IllegalArgumentException("количество должно быть положительным целым");
            }
            result.merge(entry.getKey(), entry.getValue(), Integer::sum);
        }
        return result;
    }
}
