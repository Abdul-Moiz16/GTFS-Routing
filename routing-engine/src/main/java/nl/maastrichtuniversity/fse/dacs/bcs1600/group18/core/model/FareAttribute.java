package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

public class FareAttribute {
    private final String fareId;
    private final double price;
    private final String currencyType;
    private final int paymentMethod;
    private final Integer transfers; // Nullable
    private final int transferDuration;

    public FareAttribute(String fareId, double price, String currencyType,
                         int paymentMethod, Integer transfers, int transferDuration) {
        this.fareId = fareId;
        this.price = price;
        this.currencyType = currencyType;
        this.paymentMethod = paymentMethod;
        this.transfers = transfers;
        this.transferDuration = transferDuration;
    }
    public String getFareId() {
        return fareId;
    }
    public double getPrice() {
        return price;
    }
    public String getCurrencyType() {
        return currencyType;
    }
    public int getPaymentMethod() {
        return paymentMethod;
    }
    public Integer getTransfers() {
        return transfers;
    }
    public int getTransferDuration() {
        return transferDuration;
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

