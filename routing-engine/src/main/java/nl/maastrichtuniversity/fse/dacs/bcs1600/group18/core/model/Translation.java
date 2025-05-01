package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

public class Translation {
    private final String tableName;
    private final String fieldName;
    private final String language;
    private final String translation;
    private final String recordId;
    private final String recordSubId;
    private final String fieldValue;

    public Translation(String tableName, String fieldName, String language, String translation,
                       String recordId, String recordSubId, String fieldValue) {
        this.tableName = tableName;
        this.fieldName = fieldName;
        this.language = language;
        this.translation = translation;
        this.recordId = recordId;
        this.recordSubId = recordSubId;
        this.fieldValue = fieldValue;
    }
    public String getTableName() {
        return tableName;
    }
    public String getFieldName() {
        return fieldName;
    }
    public String getLanguage() {
        return language;
    }
    public String getTranslation() {
        return translation;
    }
    public String getRecordId() {
        return recordId;
    }
    public String getRecordSubId() {
        return recordSubId;
    }
    public String getFieldValue() {
        return fieldValue;
    }

    @Override
    public String toString() {
        return "Translation{" +
                "tableName='" + tableName + '\'' +
                ", fieldName='" + fieldName + '\'' +
                ", language='" + language + '\'' +
                ", translation='" + translation + '\'' +
                ", recordId='" + recordId + '\'' +
                ", recordSubId='" + recordSubId + '\'' +
                ", fieldValue='" + fieldValue + '\'' +
                '}';
    }
}
