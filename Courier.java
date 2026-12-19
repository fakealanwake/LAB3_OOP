package lab4;

import java.util.Random;

public class Courier extends Worker {
    private static final Random RANDOM = new Random();

    private final double noShowChance;

    public Courier(String name) {
        this(name, 0);
    }

    public Courier(String name, double noShowChance) {
        super(name);
        if (noShowChance < 0 || noShowChance > 1) {
            throw new IllegalArgumentException("вероятность неявки должна быть от 0 до 1");
        }
        this.noShowChance = noShowChance;
    }

    @Override
    public String role() {
        return "Курьер";
    }

    public double getNoShowChance() {
        return noShowChance;
    }

    public boolean showsUp() {
        if (noShowChance <= 0) {
            return true;
        }
        if (noShowChance >= 1) {
            return false;
        }
        return RANDOM.nextDouble() >= noShowChance;
    }
}
