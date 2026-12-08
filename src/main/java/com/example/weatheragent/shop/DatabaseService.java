package com.example.weatheragent.shop;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class DatabaseService {

    private static final Logger log = LoggerFactory.getLogger(DatabaseService.class);
    private static final Pattern FORBIDDEN_SQL = Pattern.compile(
            "\\b(INSERT|UPDATE|DELETE|DROP|ALTER|TRUNCATE|CREATE|REPLACE|GRANT|REVOKE|CALL)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private final JdbcTemplate jdbcTemplate;

    public DatabaseService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Tool(description = "Inspect the live database schema. Returns all table names, column names, data types, and foreign key relationships. Always call this first before writing any SQL query.")
    public String getDatabaseSchema() {
        log.info("AI Agent called getDatabaseSchema()");

        String columnsSql = """
                SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE, COLUMN_KEY
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE()
                ORDER BY TABLE_NAME, ORDINAL_POSITION
                """;

        List<Map<String, Object>> columns = jdbcTemplate.queryForList(columnsSql);

        String fkSql = """
                SELECT TABLE_NAME, COLUMN_NAME, REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME
                FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
                WHERE TABLE_SCHEMA = DATABASE()
                  AND REFERENCED_TABLE_NAME IS NOT NULL
                """;

        List<Map<String, Object>> foreignKeys = jdbcTemplate.queryForList(fkSql);

        StringBuilder schema = new StringBuilder("TABLES AND COLUMNS:\n");
        String currentTable = "";

        for (Map<String, Object> col : columns) {
            String table = col.get("TABLE_NAME").toString();
            if (!table.equals(currentTable)) {
                schema.append("\nTable: ").append(table).append("\n");
                currentTable = table;
            }
            schema.append(String.format("  - %s (%s) %s\n",
                    col.get("COLUMN_NAME"),
                    col.get("DATA_TYPE"),
                    col.get("COLUMN_KEY")));
        }

        if (!foreignKeys.isEmpty()) {
            schema.append("\nFOREIGN KEY RELATIONSHIPS:\n");
            for (Map<String, Object> fk : foreignKeys) {
                schema.append(String.format("  - %s.%s -> %s.%s\n",
                        fk.get("TABLE_NAME"), fk.get("COLUMN_NAME"),
                        fk.get("REFERENCED_TABLE_NAME"), fk.get("REFERENCED_COLUMN_NAME")));
            }
        }

        return schema.toString();
    }

    @Tool(description = "Execute a read-only SQL SELECT query against the MariaDB/MySQL database and return the resulting rows.")
    public String runReadOnlyQuery(
            @ToolParam(description = "A valid MySQL/MariaDB SELECT query based on the schema from getDatabaseSchema") String sql) {

        log.info("AI Agent requested SQL: {}", sql);

        String cleaned = sql.trim().replaceAll(";+$", "").trim();

        String upper = cleaned.toUpperCase();
        if (!upper.startsWith("SELECT") && !upper.startsWith("WITH")) {
            return "ERROR: Only read-only SELECT queries are allowed.";
        }

        if (cleaned.contains(";") || FORBIDDEN_SQL.matcher(cleaned).find()) {
            return "ERROR: Query rejected because it contains forbidden or multi-statement SQL.";
        }

        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(cleaned);

            if (rows.isEmpty()) {
                return "Query executed successfully, but returned 0 rows.";
            }

            int limit = Math.min(rows.size(), 50);
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < limit; i++) {
                result.append(rows.get(i).toString()).append("\n");
            }
            if (rows.size() > 50) {
                result.append("... (showing first 50 of ").append(rows.size()).append(" rows)");
            }
            return result.toString();

        } catch (Exception e) {
            log.warn("SQL execution failed: {}", e.getMessage());
            return "SQL ERROR: " + e.getMessage() + " — Please inspect the schema and fix the query.";
        }
    }
}