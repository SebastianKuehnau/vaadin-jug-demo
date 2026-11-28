package org.vaadin.demo.views.aiui.services;

import com.vaadin.flow.component.ai.common.QueryPage;
import com.vaadin.flow.component.ai.provider.QueryExecutor;
import com.vaadin.flow.component.ai.provider.ToolException;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * {@link QueryExecutor} for the AI Grid and AI Chart tabs.
 * <p>
 * The LLM writes SQL against this provider, so it is deliberately narrow: it describes and allows
 * only the {@code EXPENSE} table (customer data never reaches the model), accepts read-only
 * {@code SELECT}/{@code WITH} statements only, and runs them on a read-only connection. Errors are
 * thrown as {@link ToolException} so the model sees the message and can fix its query.
 * <p>
 * The grid pages and counts by wrapping the model's query in a sub-select
 * ({@link QueryExecutor#executeQuery(String, QueryPage)}, {@link QueryExecutor#count(String)}), so a
 * trailing semicolon is stripped first — inside the sub-select it would be a syntax error.
 */
@Component
public class ExpenseDatabaseProvider implements QueryExecutor {

    private static final String ALLOWED_TABLE = "EXPENSE";
    /** Single-quoted SQL string literals, removed before looking for table names. */
    private static final Pattern STRING_LITERAL = Pattern.compile("'(?:[^']|'')*'");
    /** Semicolons (and whitespace) at the end of a statement. */
    private static final Pattern TRAILING_SEMICOLONS = Pattern.compile("[;\\s]+$");

    private static final String SCHEMA = """
            Database: H2 in PostgreSQL compatibility mode. Write standard PostgreSQL SQL.

            Table EXPENSE — one row per expense claim
              ID              BIGINT         primary key
              EXPENSE_DATE    DATE           date the expense was incurred
              MERCHANT        VARCHAR        hotel, airline, restaurant, shop, ...
              CATEGORY        VARCHAR        one of TRAVEL, HOTEL, MEALS, OFFICE, SOFTWARE, TRAINING
              AMOUNT          DECIMAL(38,2)  gross amount in CURRENCY (incl. VAT)
              CURRENCY        VARCHAR        ISO 4217 code, mostly EUR (also CHF, USD, CZK)
              VAT_AMOUNT      DECIMAL(38,2)  VAT included in AMOUNT
              PAYMENT_METHOD  VARCHAR        one of CORPORATE_CARD, PRIVATE_CARD, CASH, BANK_TRANSFER
              EMPLOYEE        VARCHAR        full name of the employee who submitted the claim
              DEPARTMENT      VARCHAR        Sales, Engineering, Marketing, Consulting
              DESCRIPTION     VARCHAR(1000)  business purpose as written by the employee
              STATUS          VARCHAR        one of SUBMITTED, APPROVED, REJECTED, REIMBURSED
            """;

    private final transient JdbcTemplate jdbcTemplate;
    private volatile Set<String> forbiddenNames;

    public ExpenseDatabaseProvider(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public String getSchema() {
        return SCHEMA;
    }

    @Override
    public List<Map<String, Object>> executeQuery(String sql, QueryPage page) {
        return QueryExecutor.super.executeQuery(stripTrailingSemicolons(sql), page);
    }

    @Override
    public int count(String sql) {
        return QueryExecutor.super.count(stripTrailingSemicolons(sql));
    }

    @Override
    public List<Map<String, Object>> executeQuery(String query) {
        String sql = stripTrailingSemicolons(query);
        validate(sql);
        try {
            return jdbcTemplate.execute((ConnectionCallback<List<Map<String, Object>>>) connection -> {
                boolean readOnly = connection.isReadOnly();
                connection.setReadOnly(true);
                try (Statement statement = connection.createStatement();
                     ResultSet resultSet = statement.executeQuery(sql)) {
                    ColumnMapRowMapper mapper = new ColumnMapRowMapper();
                    List<Map<String, Object>> rows = new ArrayList<>();
                    while (resultSet.next()) {
                        rows.add(mapper.mapRow(resultSet, rows.size()));
                    }
                    return rows;
                } finally {
                    connection.setReadOnly(readOnly);
                }
            });
        } catch (DataAccessException e) {
            throw new ToolException("SQL error: " + e.getMostSpecificCause().getMessage(), e);
        }
    }

    private static String stripTrailingSemicolons(String sql) {
        return TRAILING_SEMICOLONS.matcher(sql).replaceFirst("");
    }

    private void validate(String sql) {
        String normalized = sql.strip().toUpperCase(Locale.ROOT);
        if (!(normalized.startsWith("SELECT") || normalized.startsWith("WITH"))) {
            throw new ToolException("Only read-only SELECT queries are allowed.");
        }
        if (normalized.contains(";")) {
            throw new ToolException("Only a single SQL statement is allowed.");
        }
        // Deny-list every other table (and the catalog) as a whole word outside string literals.
        // A regex over FROM/JOIN would also reject EXTRACT(MONTH FROM EXPENSE_DATE) and the like.
        String withoutLiterals = STRING_LITERAL.matcher(normalized).replaceAll("''");
        for (String forbidden : forbiddenNames()) {
            if (Pattern.compile("\\b" + Pattern.quote(forbidden) + "\\b").matcher(withoutLiterals).find()) {
                throw new ToolException("Table " + forbidden + " is not available. Only EXPENSE can be queried.");
            }
        }
    }

    /** All table names in the database except EXPENSE, plus the system catalogs. */
    private Set<String> forbiddenNames() {
        if (forbiddenNames == null) {
            Set<String> names = new HashSet<>(jdbcTemplate.queryForList(
                    "SELECT UPPER(TABLE_NAME) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA <> 'INFORMATION_SCHEMA'",
                    String.class));
            names.remove(ALLOWED_TABLE);
            names.add("INFORMATION_SCHEMA");
            forbiddenNames = Set.copyOf(names);
        }
        return forbiddenNames;
    }
}
