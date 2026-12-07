package service;

import database.BillDB;
import database.ConsumerDB;
import exception.InvalidReadingException;
import java.time.LocalDate;
import model.Bill;
import model.Consumer;
import tariff.Tariff;

// The billing logic: checks the reading, calculates the amount, saves the bill
public class BillService {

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
