import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

record ExportResult(String format, int rowCount, String content, String auditSummary) {
    ExportResult {
        if (format == null || format.isBlank()) {
            throw new IllegalArgumentException("format must not be null or blank");
        }
        if (rowCount < 0) {
            throw new IllegalArgumentException("rowCount must be non-negative");
        }
        if (content == null) {
            throw new IllegalArgumentException("content must not be null");
        }
        if (auditSummary == null) {
            throw new IllegalArgumentException("auditSummary must not be null");
        }
    }
}

abstract class DataExporter {
    public final ExportResult export(List<String> columns, List<Map<String, String>> rows) {
        validate(columns, rows);

        String header = formatHeader(columns);
        String body = formatBody(columns, rows);
        String footer = formatFooter();

        List<String> sections = new ArrayList<>();
        if (header != null && !header.isEmpty()) {
            sections.add(header);
        }
        if (body != null && !body.isEmpty()) {
            sections.add(body);
        }
        if (footer != null && !footer.isEmpty()) {
            sections.add(footer);
        }

        String assembled = String.join("\n", sections);
        String finalContent = postProcess(assembled);
        String auditSummary = buildAuditSummary(rows.size());
        return new ExportResult(formatName(), rows.size(), finalContent, auditSummary);
    }

    private void validate(List<String> columns, List<Map<String, String>> rows) {
        if (columns == null || columns.isEmpty()) {
            throw new IllegalArgumentException("columns must not be null or empty");
        }
        for (String col : columns) {
            if (col == null || col.isBlank()) {
                throw new IllegalArgumentException("column name must not be null or blank");
            }
        }
        if (rows == null || rows.isEmpty()) {
            throw new IllegalArgumentException("rows must not be null or empty");
        }
        for (Map<String, String> row : rows) {
            if (row == null) {
                throw new IllegalArgumentException("row entry must not be null");
            }
        }
    }

    private String buildAuditSummary(int rowCount) {
        return "[AUDIT] format=" + formatName() + ", rows=" + rowCount;
    }

    protected abstract String formatName();

    protected abstract String formatHeader(List<String> columns);

    protected abstract String formatBody(List<String> columns, List<Map<String, String>> rows);

    protected String formatFooter() {
        return "";
    }

    protected String postProcess(String raw) {
        return raw;
    }
}

class CsvExporter extends DataExporter {
    private final boolean uppercaseHeader;

    CsvExporter() {
        this(false);
    }

    CsvExporter(boolean uppercaseHeader) {
        this.uppercaseHeader = uppercaseHeader;
    }

    @Override
    protected String formatName() {
        return "CSV";
    }

    @Override
    protected String formatHeader(List<String> columns) {
        String joined = String.join(",", columns);
        return uppercaseHeader ? joined.toUpperCase() : joined;
    }

    @Override
    protected String formatBody(List<String> columns, List<Map<String, String>> rows) {
        List<String> lines = new ArrayList<>(rows.size());
        for (Map<String, String> row : rows) {
            List<String> values = new ArrayList<>(columns.size());
            for (String col : columns) {
                values.add(row.getOrDefault(col, ""));
            }
            lines.add(String.join(",", values));
        }
        return String.join("\n", lines);
    }

    @Override
    protected String postProcess(String raw) {
        return raw.stripTrailing();
    }
}

class JsonExporter extends DataExporter {
    @Override
    protected String formatName() {
        return "JSON";
    }

    @Override
    protected String formatHeader(List<String> columns) {
        return "[";
    }

    @Override
    protected String formatBody(List<String> columns, List<Map<String, String>> rows) {
        List<String> objects = new ArrayList<>(rows.size());
        for (Map<String, String> row : rows) {
            List<String> fields = new ArrayList<>(columns.size());
            for (String col : columns) {
                String val = row.getOrDefault(col, "");
                fields.add("\"" + col + "\":\"" + val + "\"");
            }
            objects.add("  {" + String.join(",", fields) + "}");
        }
        return String.join(",\n", objects);
    }

    @Override
    protected String formatFooter() {
        return "]";
    }
}

public class TemplateMethodDemo {
    private static Map<String, String> row(String id, String name) {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("name", name);
        return map;
    }

    private static void assertThrowsIllegalArg(Runnable action, String caseName) {
        boolean threw = false;
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            threw = true;
        }
        assert threw : "Expected IllegalArgumentException for: " + caseName;
    }

    public static void main(String[] args) {
        List<String> columns = List.of("id", "name");
        List<Map<String, String>> multiRows = List.of(
            row("1", "Alice"),
            row("2", "Bob")
        );
        List<Map<String, String>> singleRow = List.of(row("1", "Alice"));

        DataExporter csvDefault = new CsvExporter();
        ExportResult csvRes = csvDefault.export(columns, multiRows);
        assert "CSV".equals(csvRes.format());
        assert csvRes.rowCount() == 2;
        assert "id,name\n1,Alice\n2,Bob".equals(csvRes.content());
        assert "[AUDIT] format=CSV, rows=2".equals(csvRes.auditSummary());

        DataExporter csvUpper = new CsvExporter(true);
        ExportResult csvUpperRes = csvUpper.export(columns, singleRow);
        assert csvUpperRes.rowCount() == 1;
        assert "ID,NAME\n1,Alice".equals(csvUpperRes.content());
        assert "[AUDIT] format=CSV, rows=1".equals(csvUpperRes.auditSummary());

        DataExporter jsonExporter = new JsonExporter();
        ExportResult jsonMulti = jsonExporter.export(columns, multiRows);
        assert "JSON".equals(jsonMulti.format());
        assert jsonMulti.rowCount() == 2;
        assert "[\n  {\"id\":\"1\",\"name\":\"Alice\"},\n  {\"id\":\"2\",\"name\":\"Bob\"}\n]".equals(jsonMulti.content());
        assert "[AUDIT] format=JSON, rows=2".equals(jsonMulti.auditSummary());

        ExportResult jsonSingle = jsonExporter.export(columns, singleRow);
        assert jsonSingle.rowCount() == 1;
        assert "[\n  {\"id\":\"1\",\"name\":\"Alice\"}\n]".equals(jsonSingle.content());

        assertThrowsIllegalArg(() -> csvDefault.export(null, multiRows), "null columns");
        assertThrowsIllegalArg(() -> csvDefault.export(List.of(), multiRows), "empty columns");
        assertThrowsIllegalArg(() -> csvDefault.export(List.of("id", "  "), multiRows), "blank column");
        assertThrowsIllegalArg(() -> jsonExporter.export(columns, null), "null rows");
        assertThrowsIllegalArg(() -> jsonExporter.export(columns, List.of()), "empty rows");

        List<Map<String, String>> withNullRow = new ArrayList<>();
        withNullRow.add(row("1", "Alice"));
        withNullRow.add(null);
        assertThrowsIllegalArg(() -> jsonExporter.export(columns, withNullRow), "null row element");

        System.out.println("CSV Output:\n" + csvRes.content());
        System.out.println(csvRes.auditSummary());
        System.out.println("JSON Output:\n" + jsonMulti.content());
        System.out.println(jsonMulti.auditSummary());
        System.out.println("All TemplateMethodDemo assertions passed!");
    }
}
