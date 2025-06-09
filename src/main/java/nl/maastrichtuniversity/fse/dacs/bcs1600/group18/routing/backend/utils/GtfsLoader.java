package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class GtfsLoader {
    private static final char UTF8_BOM = '\uFEFF';
    private final Connection conn;

    public GtfsLoader(Connection conn) { this.conn = Objects.requireNonNull(conn); }

    /** Load a *disk* file (fastest path). */
    public void load(File csv, String table, Set<String> required) throws IOException, SQLException {
        String[] header = readHeader(csv);
        String columnList = buildColumnList(header, required);
        executeLoad(csv.getAbsolutePath(), table, columnList, null);
    }

    /** Load from an InputStream (no temp file on disk). */
    public void load(InputStream src, List<String> header,
                     String table, Set<String> required) throws SQLException {
        String columnList = buildColumnList(header.toArray(String[]::new), required);
        executeLoad("dummy", table, columnList, src);
    }

    /* ─────────────────────────────────────────────────────────── private helpers ── */

    private static String[] readHeader(File csv) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(csv), StandardCharsets.UTF_8))) {

            String first = br.readLine();
            if (first == null) throw new EOFException("Empty file: " + csv);
            // strip BOM if present
            if (first.length() > 0 && first.charAt(0) == UTF8_BOM) first = first.substring(1);
            return first.split(",", -1);
        }
    }

    /** Build the column / @skip list and validate that *all* required columns are present. */
    private static String buildColumnList(String[] rawHeader, Set<String> required) {
        Set<String> remaining = new HashSet<>(required);
        StringBuilder cols = new StringBuilder();
        int dummy = 0;

        for (String token : rawHeader) {
            String h = token.trim();                       // ← trim spaces
            if (cols.length() > 0) cols.append(',');
            if (remaining.remove(h)) {                     // real column
                cols.append(h);
            } else {
                cols.append("@skip").append(++dummy);      // throw-away variable
            }
        }
        if (!remaining.isEmpty()) {                        // at least one required column missing
            throw new IllegalArgumentException(
                    "Header is missing required column(s): " + remaining + rawHeader.toString());
        }
        return cols.toString();
    }

    private void executeLoad(String infile, String table, String columns,
                             InputStream alternativeSource) throws SQLException {

        String sql = """
            LOAD DATA LOCAL INFILE '%s'
            INTO TABLE %s
            FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"'
            LINES  TERMINATED BY '\\n'
            IGNORE 1 LINES
            (%s);
            """.formatted(infile.replace("\\", "\\\\"), table, columns);

        try (Statement st = conn.createStatement()) {
            if (alternativeSource != null) {
                ((com.mysql.cj.jdbc.JdbcStatement) st).setLocalInfileInputStream(alternativeSource);
            }
            st.execute(sql);
        }
    }

}
