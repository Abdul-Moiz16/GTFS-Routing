package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.enums;

/**
 * Enum representing the expected columns in transfers.txt
 */
public enum TransferFields {
    FROM_STOP_ID("from_stop_id"),
    TO_STOP_ID("to_stop_id"),
    TRANSFER_TYPE("transfer_type"),
    MIN_TRANSFER_TIME("min_transfer_time");

    private final String columnName;

    TransferFields(String columnName) {
        this.columnName = columnName;
    }

    public String getColumnName() {
        return columnName;
    }

    @Override
    public String toString() {
        return columnName;
    }
}
