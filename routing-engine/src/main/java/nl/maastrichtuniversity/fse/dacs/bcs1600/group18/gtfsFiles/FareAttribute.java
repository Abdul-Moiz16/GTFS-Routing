package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class FareAttribute {
    public final String fareId;
    public final double price;
    public final String currencyType;
    public final int paymentMethod;
    public final int transfers;

    public FareAttribute(String fareId, double price, String currencyType, int paymentMethod, int transfers) {
        this.fareId = fareId;
        this.price = price;
        this.currencyType = currencyType;
        this.paymentMethod = paymentMethod;
        this.transfers = transfers;
    }

    @Override
    public String toString() {
        return "Fare " + fareId + ": " + price + " " + currencyType;
    }
}

