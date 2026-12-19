package lab4;

public abstract class Worker {
    public static final int HOURLY_PAY = 300;
    public static final int NO_SHOW_FINE = 500;

    private final String name;
    private double shiftEnd;
    private double freeAt;
    private boolean onShift;
    private double earned;
    private double shiftHours;
    private double fines;
    private Clock clock;

    protected Worker(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("у работника должно быть имя");
        }
        this.name = name.trim();
    }

    public abstract String role();

    public String getName() {
        return name;
    }

    public boolean isOnShift() {
        return onShift;
    }

    public double getFreeAt() {
        return freeAt;
    }

    public double getShiftEnd() {
        return shiftEnd;
    }

    public double getEarned() {
        return earned;
    }

    public double getFines() {
        return fines;
    }

    public void requestShift(Warehouse warehouse, double hours) {
        if (onShift) {
            throw new IllegalStateException(role() + " " + name + " уже на смене");
        }
        if (hours <= 0) {
            throw new IllegalArgumentException("длительность смены должна быть больше нуля");
        }
        warehouse.takeWorker(this, hours);
        System.out.println(role() + " " + name + " вышел на смену " + hours
                + " ч, склад «" + warehouse.getName() + "»");
    }

    void beginShift(Clock clock, double hours) {
        double moment = clock.now();
        this.clock = clock;
        this.shiftHours = hours;
        this.shiftEnd = moment + hours * 3600;
        this.freeAt = moment;
        this.onShift = true;
        this.fines = 0;
    }

    void reserveUntil(double moment) {
        if (moment < freeAt) {
            throw new IllegalStateException(name + " уже занят дольше, чем новый заказ");
        }
        freeAt = moment;
    }

    void applyFine(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("штраф не может быть отрицательным");
        }
        fines += amount;
    }

    public double finishShift() {
        if (!onShift || clock == null) {
            throw new IllegalStateException("у " + name + " нет открытой смены");
        }
        double moment = clock.now();
        if (moment < shiftEnd) {
            throw new IllegalStateException("смена " + name + " ещё не закончилась");
        }
        if (moment < freeAt) {
            throw new IllegalStateException(name + " ещё выполняет заказ");
        }
        double pay = HOURLY_PAY * shiftHours - fines;
        earned += pay;
        fines = 0;
        onShift = false;
        shiftHours = 0;
        System.out.println(role() + " " + name + " закрыл смену и получил " + pay
                + " р. Всего " + earned + " р.");
        return pay;
    }
}
