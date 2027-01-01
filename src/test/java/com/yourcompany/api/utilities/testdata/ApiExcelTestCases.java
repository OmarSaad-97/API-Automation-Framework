package com.yourcompany.api.utilities.testdata;

import com.yourcompany.api.utilities.config.ConfigReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.poi.ss.usermodel.*;

/**
 * Loads automated test cases from the API test workbook and resolves their placeholders.
 *
 * <p>The workbook is read once per JVM run and cached. Only rows whose Automation column is {@code
 * Yes} are loaded. Columns are located by header name, so column order in the sheet does not
 * matter.
 *
 * <p>The workbook path is read from the {@code api.testdata.path} key in {@code config.properties}.
 *
 * <p>Usage:
 *
 * <pre>{@code
 * List<ApiTestCaseRow> rows = ApiExcelTestCases.forParameterGroup("REG_POSITIVE");
 * String body = ApiExcelTestCases.resolve(rows.get(0).requestBody());
 * }</pre>
 */
public final class ApiExcelTestCases {

    /** Header of the Test Case ID column. */
    private static final String COL_TC_ID = "Test Case ID";

    /** Header of the Scenario ID column. */
    private static final String COL_SCENARIO_ID = "Scenario ID";

    /** Header of the Operation ID column. */
    private static final String COL_OPERATION_ID = "Operation ID";

    /** Header of the Test Case Title column. */
    private static final String COL_TITLE = "Test Case Title";

    /** Header of the HTTP method column. */
    private static final String COL_METHOD = "Method";

    /** Header of the endpoint column. */
    private static final String COL_ENDPOINT = "Endpoint";

    /** Header of the request parameter column: query parameters, if any. */
    private static final String COL_PARAMETER = "Request Parameter";

    /** Header of the request body column. */
    private static final String COL_BODY = "Request Body";

    /** Header of the expected HTTP status column. */
    private static final String COL_EXP_STATUS = "Expected Status";

    /** Header of the parameter group column. */
    private static final String COL_PARAM_GROUP = "Parameter Group";

    /** Header of the automation flag column. */
    private static final String COL_AUTOMATION = "Automation";

    /** Name of the worksheet that holds the test cases. */
    private static final String SHEET = ConfigReader.get("excel.sheet.cases");

    private static final Pattern LENGTH_TOKEN = Pattern.compile("<len:(\\d+)>");
    private static final Pattern DATE_TOKEN = Pattern.compile("<today((?:[+-]\\d+[ymd])*)>");
    private static final Pattern DATE_PART = Pattern.compile("([+-])(\\d+)([ymd])");

    /**
     * All automated rows, loaded on first use and reused for the rest of the JVM run. Null until
     * the workbook has been read.
     */
    private static List<ApiTestCaseRow> cache;

    /** Not instantiable; this class only has static members. */
    private ApiExcelTestCases() {}

    /**
     * Returns all automated rows that belong to the given parameter group.
     *
     * <p>The first call reads the workbook. Later calls filter the cached rows. Group names are
     * matched ignoring case. The returned list is unmodifiable.
     *
     * @param group the parameter group name, e.g. {@code REG_POSITIVE}
     * @return the matching rows in sheet order; empty if the group has no automated rows
     * @throws UncheckedIOException if the workbook cannot be opened or read
     * @throws IllegalStateException if a required column header is missing
     */
    public static synchronized List<ApiTestCaseRow> forParameterGroup(String group) {
        if (cache == null) cache = readAutomated(Path.of(ConfigReader.get("api.testdata.path")));
        return cache.stream().filter(r -> r.parameterGroup().equalsIgnoreCase(group)).toList();
    }

    /**
     * Reads every row marked for automation from the Test Cases sheet.
     *
     * <p>Rows are skipped when the Test Case ID is blank, or when the Automation cell is not {@code
     * Yes} (case-insensitive). A blank Expected Status becomes {@code 0}. A value such as {@code
     * 201.0} is truncated to {@code 201}.
     *
     * @param file the workbook file to read; opened read-only
     * @return the automated rows in sheet order
     * @throws UncheckedIOException if the workbook cannot be opened or read
     * @throws IllegalStateException if a required column header is missing
     * @throws NumberFormatException if an Expected Status value is not numeric (e.g. {@code N/A})
     */
    private static List<ApiTestCaseRow> readAutomated(Path file) {
        try (Workbook wb = WorkbookFactory.create(file.toFile(), null, true)) {
            Sheet sheet = wb.getSheet(SHEET);
            DataFormatter fmt = new DataFormatter();

            Map<String, Integer> col = new HashMap<>();
            for (Cell h : sheet.getRow(0))
                col.put(h.getStringCellValue().trim(), h.getColumnIndex());

            List<ApiTestCaseRow> rows = new ArrayList<>();
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String tcId = get(fmt, row, col, COL_TC_ID);
                if (tcId.isBlank()) continue;

                // Only rows marked for automation (assumes "Yes"; adjust to your values)
                if (!"Yes".equalsIgnoreCase(get(fmt, row, col, COL_AUTOMATION))) continue;

                String status = get(fmt, row, col, COL_EXP_STATUS);
                rows.add(
                        new ApiTestCaseRow(
                                tcId,
                                get(fmt, row, col, COL_SCENARIO_ID),
                                get(fmt, row, col, COL_OPERATION_ID),
                                get(fmt, row, col, COL_TITLE),
                                get(fmt, row, col, COL_METHOD),
                                get(fmt, row, col, COL_ENDPOINT),
                                get(fmt, row, col, COL_PARAMETER),
                                get(fmt, row, col, COL_BODY),
                                status.isBlank()
                                        ? 0
                                        : Integer.parseInt(status.replaceAll("\\..*", "")),
                                get(fmt, row, col, COL_PARAM_GROUP)));
            }
            return rows;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read test data workbook", e);
        }
    }

    /**
     * Returns the trimmed display text of a cell, located by its column header.
     *
     * <p>Empty cells return an empty string.
     *
     * @param fmt the formatter that converts the cell to text
     * @param row the row to read from
     * @param col the map from header name to column index
     * @param name the header name of the column to read
     * @return the cell text without leading or trailing whitespace
     * @throws IllegalStateException if the header is not present in {@code col}
     */
    private static String get(DataFormatter fmt, Row row, Map<String, Integer> col, String name) {
        Integer idx = col.get(name);
        if (idx == null) throw new IllegalStateException("Missing column: " + name);
        return fmt.formatCellValue(row.getCell(idx)).trim();
    }

    /**
     * Replaces all runtime placeholders in a request body or parameter string.
     *
     * <p>Supported placeholders, applied in this order:
     *
     * <ul>
     *   <li>{@code {timestamp}}: the current time in milliseconds.
     *   <li>{@code {password}}: a newly generated password that meets common policy rules.
     *   <li>{@code <today...>}: a date relative to today, formatted as {@code yyyy-MM-dd}. Offsets
     *       use {@code y}, {@code m} or {@code d}, for example {@code <today-18y+1d>}.
     *   <li>{@code <len:N>}: a string of exactly {@code N} letters {@code a}.
     * </ul>
     *
     * <p>The input is not modified. Each call computes fresh values.
     *
     * @param template the text containing placeholders; may be {@code null} or blank
     * @return the resolved text, or an empty string if the input is {@code null} or blank
     */
    public static String resolve(String template) {
        if (template == null || template.isBlank()) {
            return "";
        }

        String result =
                template.replace("{timestamp}", String.valueOf(System.currentTimeMillis()))
                        .replace("{password}", generatePassword());

        result = resolveDateTokens(result);
        result = resolveLengthTokens(result);
        return result;
    }

    /**
     * Generates a password that satisfies common policy rules (upper, lower, digit, symbol) and is
     * unlikely to appear in a breach list.
     *
     * @return a new random password
     */
    private static String generatePassword() {
        return "Aa1!" + UUID.randomUUID();
    }

    /**
     * Replaces each {@code <today...>} token with a date relative to today.
     *
     * @param text the text to process
     * @return the text with every date token replaced by a {@code yyyy-MM-dd} date
     */
    private static String resolveDateTokens(String text) {
        Matcher tokens = DATE_TOKEN.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (tokens.find()) {
            LocalDate date = LocalDate.now();
            Matcher parts = DATE_PART.matcher(tokens.group(1));
            while (parts.find()) {
                int amount = Integer.parseInt(parts.group(2));
                if (parts.group(1).equals("-")) {
                    amount = -amount;
                }
                date =
                        switch (parts.group(3)) {
                            case "y" -> date.plusYears(amount);
                            case "m" -> date.plusMonths(amount);
                            default -> date.plusDays(amount);
                        };
            }
            tokens.appendReplacement(sb, Matcher.quoteReplacement(date.toString()));
        }
        tokens.appendTail(sb);
        return sb.toString();
    }

    /**
     * Replaces each {@code <len:N>} token with a string of N letters {@code a}.
     *
     * @param text the text to process
     * @return the text with every length token replaced
     */
    private static String resolveLengthTokens(String text) {
        Matcher m = LENGTH_TOKEN.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            int length = Integer.parseInt(m.group(1));
            m.appendReplacement(sb, Matcher.quoteReplacement("a".repeat(length)));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
