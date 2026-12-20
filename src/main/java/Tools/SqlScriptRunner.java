package Tools;

import ConnectDB.ConnectionUtils;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Công cụ dòng lệnh: chạy một hoặc nhiều file .sql (trigger, procedure...) lên
 * CSDL đang cấu hình trong application.properties.
 *
 * <p>Quy ước file: mỗi khối PL/SQL kết thúc bằng một dòng chỉ chứa dấu {@code /}
 * (giống SQL*Plus). Câu lệnh SQL thường kết thúc bằng {@code ;} trên một dòng.</p>
 *
 * <pre>
 * mvn -q compile exec:java -Dexec.mainClass=Tools.SqlScriptRunner \
 *     -Dexec.args="database/triggers/trg_km_trang_thai.sql"
 * </pre>
 *
 * Thay thế cho các lớp FixTrigger / DeployUpdatedTrigger / TestJDBC trước đây
 * (SQL được hard-code trong Java).
 */
public final class SqlScriptRunner {

    private SqlScriptRunner() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Cách dùng: SqlScriptRunner <file.sql> [file2.sql ...]");
            System.exit(1);
        }
        try (Connection con = ConnectionUtils.getMyConnection(); Statement st = con.createStatement()) {
            for (String file : args) {
                List<String> statements = split(Files.readString(Path.of(file), StandardCharsets.UTF_8));
                System.out.printf("» %s (%d lệnh)%n", file, statements.size());
                for (String sql : statements) {
                    st.execute(sql);
                    System.out.println("  ✓ " + firstLine(sql));
                }
            }
        }
    }

    /** Tách script thành các câu lệnh theo quy ước SQL*Plus. */
    static List<String> split(String script) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inPlSql = false;
        for (String line : script.split("\\R")) {
            String trimmed = line.trim();
            if (current.length() == 0 && (trimmed.isEmpty() || trimmed.startsWith("--"))) {
                continue;
            }
            if (trimmed.equals("/")) {
                add(result, current);
                inPlSql = false;
                continue;
            }
            if (current.length() == 0) {
                String upper = trimmed.toUpperCase();
                inPlSql = upper.startsWith("CREATE OR REPLACE") || upper.startsWith("BEGIN")
                        || upper.startsWith("DECLARE") || upper.matches("CREATE\\s+(TRIGGER|PROCEDURE|FUNCTION|PACKAGE).*");
            }
            current.append(line).append('\n');
            if (!inPlSql && trimmed.endsWith(";")) {
                current.setLength(current.lastIndexOf(";"));
                add(result, current);
            }
        }
        add(result, current);
        return result;
    }

    private static void add(List<String> result, StringBuilder sb) {
        String sql = sb.toString().trim();
        if (!sql.isEmpty()) {
            result.add(sql);
        }
        sb.setLength(0);
    }

    private static String firstLine(String sql) {
        int nl = sql.indexOf('\n');
        return nl < 0 ? sql : sql.substring(0, nl);
    }
}
