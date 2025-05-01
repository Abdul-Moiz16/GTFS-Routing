package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.cli;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONWriter;
import com.leastfixedpoint.json.JSONSyntaxError;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.Map;

public class CliLoop {
    private final JSONReader reader;
    private final JSONWriter<OutputStreamWriter> writer;

    public CliLoop() {
        this.reader     = new JSONReader(new InputStreamReader(System.in));
        this.writer     = new JSONWriter<>(new OutputStreamWriter(System.out));
    }

    /** Run until EOF or fatal JSON error */
    public void run() {
        while (true) {
            Object raw;
            try {
                raw = reader.read();
            } catch (EOFException e) {
                // clean shutdown
                break;
            } catch (IOException e) {
                sendError("Bad JSON input");
                break;
            }

            if (!(raw instanceof Map)) {
                sendError("Bad request");
                continue;
            }

            @SuppressWarnings("unchecked")
            Map<String,Object> req = (Map<String,Object>) raw;
            Command cmd = CommandFactory.forRequest(req);
            Object response;
            try {
                response = cmd.execute(req);
                sendOk(response);
            } catch (Exception e) {
                sendError(e.getMessage());
            }
        }
    }

    private void sendOk(Object value) {
        try {
            writer.write(Map.of("ok", value));
            writer.getWriter().write("\n");
            writer.getWriter().flush();
        } catch (Exception ignored) {}
    }

    private void sendError(String msg) {
        try {
            writer.write(Map.of("error", msg));
            writer.getWriter().write("\n");
            writer.getWriter().flush();
        } catch (Exception ignored) {}
    }
}

