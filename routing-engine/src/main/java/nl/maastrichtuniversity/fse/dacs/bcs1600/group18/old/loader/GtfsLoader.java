package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.loader;

import java.nio.file.Path;

public abstract class GtfsLoader {
    /** Template method */
    public final void load(Path zipFile) throws Exception {
        unzip(zipFile);
        parseCsvs();
        populateDatabase();
        finalizeIndexes();
    }

    protected void unzip(Path zipFile) {
        // TODO: unzip .zip to temp directory
    }

    protected void parseCsvs() {
        // TODO: parse GTFS .txt files into in-memory structures
    }

    protected abstract void populateDatabase() throws Exception;
    protected abstract void finalizeIndexes() throws Exception;
}
