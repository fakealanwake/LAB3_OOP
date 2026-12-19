package lab4;

public class Clock {
    // виртуальные часы, сборка и доставка длятся минуты, поэтому сценарий
    // не засыпает по-настоящему, а сдвигает время сам
    private final long createdAt;
    private double now;

    public Clock() {
        this.createdAt = System.currentTimeMillis();
        this.now = 0;
    }

    public double now() {
        return now;
    }

    public void advance(double seconds) {
        if (seconds < 0) {
            throw new IllegalArgumentException("время нельзя отмотать назад");
        }
        now += seconds;
    }

    public void advanceTo(double moment) {
        if (moment < now) {
            throw new IllegalArgumentException("время нельзя отмотать назад");
        }
        now = moment;
    }

    public double realSeconds() {
        return (System.currentTimeMillis() - createdAt) / 1000.0;
    }
}
