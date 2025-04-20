package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class FareAttribute {
    public final String fareId;
    public final double price;
    public final String currencyType;
    public final int paymentMethod;
    public final Integer transfers; // Nullable
    public final int transferDuration;

    public FareAttribute(String fareId, double price, String currencyType,
                         int paymentMethod, Integer transfers, int transferDuration) {
        this.fareId = fareId;
        this.price = price;
        this.currencyType = currencyType;
        this.paymentMethod = paymentMethod;
        this.transfers = transfers;
        this.transferDuration = transferDuration;
    }

    @Override
    public String toString() {
        return "FareAttribute{" +
                "fareId='" + fareId + '\'' +
                ", price=" + price +
                ", currencyType='" + currencyType + '\'' +
                ", paymentMethod=" + paymentMethod +
                ", transfers=" + transfers +
                ", transferDuration=" + transferDuration +
                '}';
    }
}

