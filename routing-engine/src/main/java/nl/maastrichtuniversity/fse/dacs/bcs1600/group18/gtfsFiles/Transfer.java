package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Transfer {
    public final String fromStopId;
    public final String toStopId;
    public final int transferType;
    public final int minTransferTime;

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
