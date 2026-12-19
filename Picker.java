package lab4;

public class Picker extends Worker {
    public Picker(String name) {
        super(name);
    }

    @Override
    public String role() {
        return "Кладовщик";
    }
}
