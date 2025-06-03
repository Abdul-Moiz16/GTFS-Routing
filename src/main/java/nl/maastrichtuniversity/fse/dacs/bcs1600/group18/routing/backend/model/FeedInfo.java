package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

public class FeedInfo {
    public final String publisherName;
    public final String publisherUrl;
    public final String language;
    public final String startDate;
    public final String endDate;
    public final String version;

    public FeedInfo(String publisherName, String publisherUrl, String language,
                    String startDate, String endDate, String version) {
        this.publisherName = publisherName;
        this.publisherUrl = publisherUrl;
        this.language = language;
        this.startDate = startDate;
        this.endDate = endDate;
        this.version = version;
    }

    @Override
    public String toString() {
        return "FeedInfo{" +
                "publisherName='" + publisherName + '\'' +
                ", publisherUrl='" + publisherUrl + '\'' +
                ", language='" + language + '\'' +
                ", startDate='" + startDate + '\'' +
                ", endDate='" + endDate + '\'' +
                ", version='" + version + '\'' +
                '}';
    }
}

