package com.yourcompany.api.base;

import com.yourcompany.api.utilities.logging.TestLogging;
import com.yourcompany.api.utilities.testdata.ApiExcelResultWriter;
import com.yourcompany.api.utilities.testdata.ApiTestResultRecorder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Parent class for every API test class.
 *
 * <p>Each subclass gets {@link TestLogging}, which logs a START, SUCCESS, or FAILED line for every
 * test. After the last test of the class, the recorded results are written to the results workbook.
 *
 * @see TestLogging
 * @see ApiExcelResultWriter
 */
@ExtendWith(TestLogging.class)
public abstract class ApiTestBase {

    /**
     * Writes all results recorded so far to the results workbook. Runs once after each test class.
     */
    @AfterAll
    static void writeResults() {
        ApiExcelResultWriter.write(ApiTestResultRecorder.drain());
    }
}
