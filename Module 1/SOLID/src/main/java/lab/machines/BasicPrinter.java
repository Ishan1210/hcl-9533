package lab.machines;

public final class BasicPrinter implements Printer {
    @Override
    public String print(String document) {
        return "Printed: " + document;
    }
}
