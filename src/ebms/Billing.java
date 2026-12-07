package ebms;

import java.time.LocalDate;

// Parent class for all tariffs. Each connection type has its own rates.
abstract class Tariff {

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

// Tariff for homes. Telescopic slabs: each slab's units are charged at that slab's rate.
// Rates based on MSEDCL residential tariff FY 2025-26 (simplified).
class DomesticTariff extends Tariff {

    @Override
    public double calculateAmount(int units) {
        double charge = 0;

        if (units > 500) {
            charge += (units - 500) * 19.15;
            units = 500;
        }
        if (units > 300) {
            charge += (units - 300) * 16.85;
            units = 300;
        }
        if (units > 100) {
            charge += (units - 100) * 12.57;
            units = 100;
        }
        charge += units * 5.74;

        return charge;
    }

    @Override
    public double fixedCharge() {
        return 128;
    }
}

// Tariff for shops and offices. Higher rates and fixed charge than domestic.
// Sample rates (simplified), not the exact MSEDCL commercial schedule.
class CommercialTariff extends Tariff {

    @Override
    public double calculateAmount(int units) {
        if (units <= 200) {
            return units * 10.37;
        }
        return 200 * 10.37 + (units - 200) * 14.22;
    }

    @Override
    public double fixedCharge() {
        return 317;
    }
}

// Thrown when the current meter reading is less than the previous reading
class InvalidReadingException extends Exception {

    public InvalidReadingException(String message) {
        super(message);
    }
}

// The billing logic: checks the reading, calculates the amount, saves the bill
class BillService {

    public static final int DUE_DAYS = 15;   // bill must be paid within 15 days

    ConsumerDB consumerDB = new ConsumerDB();
    BillDB billDB = new BillDB();

    public Bill generateBill(int consumerId, int currReading, String month) throws Exception {

        // 1. Check month format, e.g. 2026-12 (7 characters)
        if (month.length() != 7) {
            throw new Exception("Month must be in YYYY-MM format, e.g. 2026-12");
        }

        // 2. Get the consumer
        Consumer c = consumerDB.getConsumerById(consumerId);
        if (c == null) {
            throw new Exception("Consumer " + consumerId + " not found");
        }

        // 3. Only one bill per consumer per month
        if (billDB.billExists(consumerId, month)) {
            throw new Exception("Bill for " + month + " already exists for this consumer");
        }

        // 4. Check the reading
        int prevReading = c.getLastReading();
        if (currReading < prevReading) {
            throw new InvalidReadingException("Current reading (" + currReading
                    + ") cannot be less than previous reading (" + prevReading + ")");
        }

        // 5. Calculate the amount using the consumer's tariff
        int units = currReading - prevReading;
        Tariff tariff = Tariff.getTariff(c.getConnectionType());

        double energyCharge = round(tariff.calculateAmount(units));
        double fixedCharge = tariff.fixedCharge();
        double duty = round((energyCharge + fixedCharge) * Tariff.DUTY_RATE);
        double total = round(energyCharge + fixedCharge + duty);

        // 6. Create the bill
        String billDate = LocalDate.now().toString();
        String dueDate = LocalDate.now().plusDays(DUE_DAYS).toString();

        Bill bill = new Bill(0, consumerId, month, prevReading, currReading, units,
                total, billDate, dueDate, "UNPAID");
        bill.setEnergyCharge(energyCharge);
        bill.setFixedCharge(fixedCharge);
        bill.setDuty(duty);

        // 7. Save the bill and the consumer's new reading
        billDB.addBill(bill);
        consumerDB.updateLastReading(consumerId, currReading);

        return bill;
    }

    // Rounds to 2 decimal places, e.g. 273.216 -> 273.22
    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
