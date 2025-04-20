package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Translation {
    public final String tableName;
    public final String fieldName;
    public final String language;
    public final String translation;

    public Translation(String tableName, String fieldName, String language, String translation) {
        this.tableName = tableName;
        this.fieldName = fieldName;
        this.language = language;
        this.translation = translation;
    }

    @Override
    public String toString() {
        return "Translation [" + tableName + "." + fieldName + "] " + language + ": " + translation;
    }
}
