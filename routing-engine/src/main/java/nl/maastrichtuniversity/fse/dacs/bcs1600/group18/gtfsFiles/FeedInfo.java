package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class FeedInfo {
    public final String publisherName;
    public final String publisherUrl;
    public final String language;
    public final String version;

    public FeedInfo(String publisherName, String publisherUrl, String language, String version) {
        this.publisherName = publisherName;
        this.publisherUrl = publisherUrl;
        this.language = language;
        this.version = version;
    }

    @Override
    public String toString() {
        return "FeedInfo: " + publisherName + " (" + version + ")";
    }
}

