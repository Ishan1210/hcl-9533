package lab.machines;

public final class MultifunctionMachine implements Printer, Scanner, Fax {
    @Override
    public String print(String document) {
        return "Printed: " + document;
    }

    @Override
    public String scan(String document) {
        return "Scanned: " + document;
    }

    @Override
    public String fax(String document) {
        return "Faxed: " + document;
    }
}
