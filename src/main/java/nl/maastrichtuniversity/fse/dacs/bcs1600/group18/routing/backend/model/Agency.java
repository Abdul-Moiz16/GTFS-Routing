package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

public class Agency {
    private final String agencyId;
    private final String name;
    private final String url;
    private final String timezone;
    private final String agencyLang;

    public Agency(String id, String name, String url, String timezone, String lang) {
        this.agencyId = id;
        this.name = name;
        this.url = url;
        this.timezone = timezone;
        this.agencyLang = lang;
    }
    public String getAgencyId() {
        return this.agencyId;
    }
    
    public String getAgencyName() {
        return this.name;
    }
    

    @Override
    public String toString() {
        return "Agency{" +
                "id='" + agencyId + '\'' +
                ", name='" + name + '\'' +
                ", url='" + url + '\'' +
                ", timezone='" + timezone + '\'' +
                ", lang='" + agencyLang + '\'' +
                '}';
    }
    
}
