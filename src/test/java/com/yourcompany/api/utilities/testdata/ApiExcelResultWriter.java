package com.yourcompany.api.utilities.testdata;

import com.yourcompany.api.utilities.config.ConfigReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import org.apache.poi.ss.usermodel.*;

/**
 * Writes actual results into a copy of the test workbook.
 *
 * <p>The master workbook is copied to the results path first, and only the copy is modified.
 */
public final class ApiExcelResultWriter {

    private static final String SHEET = ConfigReader.get("excel.sheet.cases");
    private static final String COL_TC_ID = "Test Case ID";
    private static final String COL_ACTUAL_STATUS = "Actual Status";
    private static final String COL_ACTUAL_RESULT = "Actual Result";
    private static final String COL_STATUS = "Status";
    private static boolean copiedThisRun = false;

    private ApiExcelResultWriter() {}

    /**
     * Copies the master workbook to the results path and fills in the result columns for every
     * executed test case found in the map.
     *
     * <p>Test cases with no recorded result are left unchanged. Synchronized so parallel test
     * classes do not write the file at the same time.
     *
     * @param results the outcomes to write, keyed by Test Case ID; does nothing if empty
     * @throws UncheckedIOException if the copy or the write fails, for example because the results
     *     file is open in Excel
     * @throws IllegalStateException if a required column header is missing
     */
    public static synchronized void write(Map<String, ApiTestResultRecorder.ActualResult> results) {

        if (results.isEmpty()) {
            return;
        }

        Path source = Path.of(ConfigReader.get("api.testdata.path"));
        Path target = Path.of(ConfigReader.get("api.results.path"));

        try {

            if (!copiedThisRun) {
                Files.createDirectories(target.getParent());
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                copiedThisRun = true;
            }

            // Read the copy into memory so no file handle is open while we write back to it
            byte[] original = Files.readAllBytes(target);

            byte[] updated;
            try (Workbook wb = WorkbookFactory.create(new ByteArrayInputStream(original))) {
                Sheet sheet = wb.getSheet(SHEET);
                Map<String, Integer> col = headerIndex(sheet);

                DataFormatter fmt = new DataFormatter();
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) {
                        continue;
                    }

                    String tcId = fmt.formatCellValue(row.getCell(col.get(COL_TC_ID))).trim();
                    ApiTestResultRecorder.ActualResult result = results.get(tcId);
                    if (result == null) {
                        continue;
                    }

                    row.getCell(
                                    col.get(COL_ACTUAL_STATUS),
                                    Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                            .setCellValue(result.actualStatus());
                    row.getCell(
                                    col.get(COL_ACTUAL_RESULT),
                                    Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                            .setCellValue(result.actualResult());
                    row.getCell(col.get(COL_STATUS), Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                            .setCellValue(result.status());
                }

                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                wb.write(buffer);
                updated = buffer.toByteArray();
            }

            // Only now touch the file on disk, after the workbook has been fully serialized
            Files.write(target, updated);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Cannot write results to " + target + ". Is the file open in Excel?", e);
        }
    }

    private static Map<String, Integer> headerIndex(Sheet sheet) {
        Map<String, Integer> col = new HashMap<>();
        for (Cell h : sheet.getRow(0)) {
            col.put(h.getStringCellValue().trim(), h.getColumnIndex());
        }
        for (String required :
                new String[] {COL_TC_ID, COL_ACTUAL_STATUS, COL_ACTUAL_RESULT, COL_STATUS}) {
            if (!col.containsKey(required)) {
                throw new IllegalStateException("Missing column: " + required);
            }
        }
        return col;
    }
}
