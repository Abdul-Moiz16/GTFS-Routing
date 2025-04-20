package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Agency {
    public final String agencyId;
    public final String name;
    public final String url;
    public final String timezone;
    public final String agencyLang;
    public final String agencyPhone;
    public final String agencyFareUrl;

    public Agency(String id, String name, String url, String timezone, String lang, String phone, String fareUrl) {
        this.agencyId = id;
        this.name = name;
        this.url = url;
        this.timezone = timezone;
        this.agencyLang = lang;
        this.agencyPhone = phone;
        this.agencyFareUrl = fareUrl;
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
