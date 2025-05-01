package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.cli;

import java.util.Map;

public class LoadCommand implements Command {
    @Override
    public Object execute(Object request) {
        // TODO: cast to Map, extract filename, call GtfsLoader, return result map
        return Map.of("ok", "loaded");
    }
}
