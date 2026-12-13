package ebms;

// Holds the details of one electricity consumer
class Consumer {

    private int consumerId;
    private String name;
    private String address;
    private String phone;
    private String meterNo;
    private String connectionType;
    private int lastReading;

    public Consumer(String name, String address, String phone, String meterNo, String connectionType) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.meterNo = meterNo;
        this.connectionType = connectionType;
        this.lastReading = 0;
    }

    public Consumer(int consumerId, String name, String address, String phone,
                    String meterNo, String connectionType, int lastReading) {
        this.consumerId = consumerId;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.meterNo = meterNo;
        this.connectionType = connectionType;
        this.lastReading = lastReading;
    }

    public int getConsumerId() {
        return consumerId;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public String getMeterNo() {
        return meterNo;
    }

    public String getConnectionType() {
        return connectionType;
    }

    public int getLastReading() {
        return lastReading;
    }
}

// Holds the details of one monthly bill
class Bill {

    private int billId;
    private int consumerId;
    private String billMonth;
    private int prevReading;
    private int currReading;
    private int units;
    private double amount;
    private String billDate;
    private String dueDate;
    private String status;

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
