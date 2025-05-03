package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.model;

public class Transfer {
    private final String fromStopId;
    private final String toStopId;
    private final int transferType;
    private final int minTransferTime;

    public Transfer(String fromStopId, String toStopId, int transferType, int minTransferTime) {
        this.fromStopId = fromStopId;
        this.toStopId = toStopId;
        this.transferType = transferType;
        this.minTransferTime = minTransferTime;
    }

    @Override
    public String toString() {
        return "Transfer{" +
               "fromStopId='" + fromStopId + '\'' +
               ", toStopId='" + toStopId + '\'' +
               ", transferType=" + transferType +
               ", minTransferTime=" + minTransferTime +
               '}';
    }
}
