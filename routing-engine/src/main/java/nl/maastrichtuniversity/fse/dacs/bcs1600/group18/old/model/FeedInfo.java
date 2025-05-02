package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

import java.sql.Date;

public class FeedInfo {
    private final String publisherName;
    private final String publisherUrl;
    private final String language;
    private final Date startDate;
    private final Date endDate;
    private final String version;

    public FeedInfo(String publisherName, String publisherUrl, String language,
                    Date startDate, Date endDate, String version) {
        this.publisherName = publisherName;
        this.publisherUrl = publisherUrl;
        this.language = language;
        this.startDate = startDate;
        this.endDate = endDate;
        this.version = version;
    }
    public String getPublisherName() {
        return publisherName;
    }
    public String getPublisherUrl() {
        return publisherUrl;
    }
    public String getLanguage() {
        return language;
    }
    public Date getStartDate() {
        return startDate;
    }
    public Date getEndDate() {
        return endDate;
    }
    public String getVersion() {
        return version;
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

