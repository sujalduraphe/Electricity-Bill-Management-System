package model;

// Holds the details of one monthly bill
public class Bill {

    private int billId;
    private int consumerId;
    private String billMonth;      // e.g. 2026-12
    private int prevReading;
    private int currReading;
    private int units;
    private double amount;         // total amount to pay
    private String billDate;       // e.g. 2026-12-02
    private String dueDate;
    private String status;         // PAID or UNPAID

    // Breakdown of the amount (shown on screen only, not saved in the database)
    private double energyCharge;
    private double fixedCharge;
    private double duty;

    public Bill(int billId, int consumerId, String billMonth, int prevReading, int currReading,
                int units, double amount, String billDate, String dueDate, String status) {
        this.billId = billId;
        this.consumerId = consumerId;
        this.billMonth = billMonth;
        this.prevReading = prevReading;
        this.currReading = currReading;
        this.units = units;
        this.amount = amount;
        this.billDate = billDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    public int getBillId() {
        return billId;
    }

    public int getConsumerId() {
        return consumerId;
    }

    public String getBillMonth() {
        return billMonth;
    }

    public int getPrevReading() {
        return prevReading;
    }

    public int getCurrReading() {
        return currReading;
    }

    public int getUnits() {
        return units;
    }

    public double getAmount() {
        return amount;
    }

    public String getBillDate() {
        return billDate;
    }

    public String getDueDate() {
        return dueDate;
    }

    public String getStatus() {
        return status;
    }

    public double getEnergyCharge() {
        return energyCharge;
    }

    public double getFixedCharge() {
        return fixedCharge;
    }

    public double getDuty() {
        return duty;
    }

    public void setEnergyCharge(double energyCharge) {
        this.energyCharge = energyCharge;
    }

    public void setFixedCharge(double fixedCharge) {
        this.fixedCharge = fixedCharge;
    }

    public void setDuty(double duty) {
        this.duty = duty;
    }
}
