package lab4;

import java.util.Map;

public interface OrderPoint {
    Order receiveOrder(User user, Map<Integer, Integer> items);
}
