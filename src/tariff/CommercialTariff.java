package tariff;

// Tariff for shops and offices. Higher rates and fixed charge than domestic.
// Sample rates (simplified), not the exact MSEDCL commercial schedule.
public class CommercialTariff extends Tariff {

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
