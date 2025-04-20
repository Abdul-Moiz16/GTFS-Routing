package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Agency {
    public final String agencyId;
    public final String name;
    public final String url;
    public final String timezone;

    public Agency(String agencyId, String name, String url, String timezone) {
        this.agencyId = agencyId;
        this.name = name;
        this.url = url;
        this.timezone = timezone;
    }

    @Override
    public String toString() {
        return agencyId + ": " + name + " (" + timezone + ")";
    }
}
