package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.cli;

import com.leastfixedpoint.json.JSONReader;    // or your JSON object type
import com.leastfixedpoint.json.JSONWriter;

public interface Command {
    /**
     * Execute this command given the parsed JSON request.
     * @param request the JSON object
     * @return a JSON‐serializable object / map to write as the response
     */
    Object execute(Object request);
}

