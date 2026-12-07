package tariff;

// Parent class for all tariffs. Each connection type has its own rates.
public abstract class Tariff {

    // Electricity duty charged by Maharashtra on (energy charge + fixed charge)
    public static final double DUTY_RATE = 0.16;

    // Energy charge for the given units (each child class has its own rates)
    public abstract double calculateAmount(int units);

    // Fixed monthly charge
    public abstract double fixedCharge();

    // Returns the right tariff object for a connection type
    public static Tariff getTariff(String connectionType) {
        if (connectionType.equalsIgnoreCase("COMMERCIAL")) {
            return new CommercialTariff();
        }
        return new DomesticTariff();
    }
}
