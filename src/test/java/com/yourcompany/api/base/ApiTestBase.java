package com.yourcompany.api.base;

import com.yourcompany.api.utilities.testdata.ApiExcelResultWriter;
import com.yourcompany.api.utilities.testdata.ApiTestResultRecorder;
import org.junit.jupiter.api.AfterAll;

/**
 * Parent class for every API test class.
 *
 * <p>Tests record their outcome through {@link ApiTestResultRecorder}. When all tests in a
 * class have finished, {@link #writeResults()} takes the recorded results and writes them to
 * the Excel workbook used for the API report. Any test class that extends this class gets
 * reporting without extra code.</p>
 *
 * <pre>{@code
 * class ProductServiceTests extends ApiTestBase {
 *     @Test
 *     void getProductReturns200() {
 *         // ...
 *     }
 * }
 * }</pre>
 */
public abstract class ApiTestBase {

    /**
     * Writes all results recorded so far to the results' workbook.
     *
     * <p>Runs once after the last test of each subclass. It is {@code static} because JUnit 5
     * calls {@code @AfterAll} methods without an instance.</p>
     */
    @AfterAll
    static void writeResults() {
        ApiExcelResultWriter.write(ApiTestResultRecorder.drain());
    }
}

