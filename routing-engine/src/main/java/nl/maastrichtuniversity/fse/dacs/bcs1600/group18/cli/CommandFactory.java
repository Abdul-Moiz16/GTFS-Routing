package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.cli;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class CommandFactory {
    public static Command forRequest(Map<?,?> request) {
        // TODO: inspect keys like "load", "routeFrom", etc. and return the right Command
        if(request.keySet().contains("load")){
            return new LoadCommand();
        }
        if(request.keySet().contains("routeFrom")){
            return new RouteCommand(null);
        }
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
