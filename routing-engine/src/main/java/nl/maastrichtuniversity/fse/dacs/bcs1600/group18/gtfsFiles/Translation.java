package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Translation {
    public final String tableName;
    public final String fieldName;
    public final String language;
    public final String translation;
    public final String recordId;
    public final String recordSubId;
    public final String fieldValue;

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
