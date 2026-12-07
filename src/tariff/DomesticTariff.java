package tariff;

// Tariff for homes. Telescopic slabs: each slab's units are charged at that slab's rate.
// Rates based on MSEDCL residential tariff FY 2025-26 (simplified).
public class DomesticTariff extends Tariff {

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
