package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

public class Agency {
    private final String agencyId;
    private final String name;
    private final String url;
    private final String timezone;
    private final String agencyLang;
    private final String agencyPhone;
    private final String agencyFareUrl;

    public Agency(String id, String name, String url, String timezone, String lang, String phone, String fareUrl) {
        this.agencyId = id;
        this.name = name;
        this.url = url;
        this.timezone = timezone;
        this.agencyLang = lang;
        this.agencyPhone = phone;
        this.agencyFareUrl = fareUrl;
    }
    public String getAgencyId() {
        return agencyId;
    }
    public String getName() {
        return name;
    }
    public String getUrl() {
        return url;
    }
    public String getTimezone() {
        return timezone;
    }
    public String getAgencyLang() {
        return agencyLang;
    }
    public String getAgencyPhone() {
        return agencyPhone;
    }
    public String getAgencyFareUrl() {
        return agencyFareUrl;
    }

    @Override
    public String toString() {
        return "Agency{" +
                "id='" + agencyId + '\'' +
                ", name='" + name + '\'' +
                ", url='" + url + '\'' +
                ", timezone='" + timezone + '\'' +
                ", lang='" + agencyLang + '\'' +
                ", phone='" + agencyPhone + '\'' +
                ", fareUrl='" + agencyFareUrl + '\'' +
                '}';
    }
    
}
