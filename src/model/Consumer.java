package model;

// Holds the details of one electricity consumer
public class Consumer {

    private int consumerId;
    private String name;
    private String address;
    private String phone;
    private String meterNo;
    private String connectionType;   // DOMESTIC or COMMERCIAL
    private int lastReading;

    // Constructor 1: for a new consumer (database gives the ID, reading starts at 0)
    public Consumer(String name, String address, String phone, String meterNo, String connectionType) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.meterNo = meterNo;
        this.connectionType = connectionType;
        this.lastReading = 0;
    }

    // Constructor 2: for a consumer loaded from the database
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
