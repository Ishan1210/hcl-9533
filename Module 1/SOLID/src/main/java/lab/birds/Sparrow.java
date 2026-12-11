package lab.birds;

public final class Sparrow implements FlyingBird {
    @Override
    public String eat() {
        return "Sparrow eats seeds";
    }

    @Override
    public String fly() {
        return "Sparrow flies";
    }
}
