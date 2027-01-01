package com.yourcompany.api.utilities.testdata;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.restassured.response.Response;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Collects the actual outcome of each executed test case so it can be written back to the workbook.
 *
 * <p>Results are stored in a thread-safe map keyed by Test Case ID. Call {@link
 * #verifyStatus(ApiTestCaseRow, Response)} from each test instead of a plain assertion.
 */
public final class ApiTestResultRecorder {

    /** Maximum characters of the response body stored in the workbook. */
    private static final int MAX_RESULT_LENGTH = 500;

    private static final Map<String, ActualResult> RESULTS = new ConcurrentHashMap<>();

    private ApiTestResultRecorder() {}

    /**
     * The outcome of one test case.
     *
     * @param actualStatus the HTTP status code the server returned
     * @param actualResult a shortened copy of the response body
     * @param status {@code PASSED} or {@code FAILED}
     */
    public record ActualResult(int actualStatus, String actualResult, String status) {}

    /**
     * Records the actual response, then asserts the expected status.
     *
     * <p>The result is stored before the assertion runs, so a failing test is still recorded.
     *
     * @param tc the test case being executed
     * @param response the response returned by the service
     * @throws AssertionError if the status does not match the expected status
     */
    public static void verifyStatus(ApiTestCaseRow tc, Response response) {
        int actual = response.statusCode();
        String body = truncate(response.asString());
        boolean passed = actual == tc.expectedStatus();

        RESULTS.put(tc.tcId(), new ActualResult(actual, body, passed ? "PASSED" : "FAILED"));

        assertEquals(
                tc.expectedStatus(),
                actual,
                () -> "Unexpected status for " + tc.tcId() + ": " + body);
    }

    /**
     * Records a test that failed before a response was received, such as a connection error.
     *
     * @param tc the test case being executed
     * @param message the failure message to store in the Actual Result column
     */
    public static void recordError(ApiTestCaseRow tc, String message) {
        RESULTS.putIfAbsent(tc.tcId(), new ActualResult(0, truncate(message), "FAILED"));
    }

    /**
     * Returns all recorded results and clears the store, so a result is written only once.
     *
     * @return an immutable copy of the recorded results keyed by Test Case ID
     */
    public static Map<String, ActualResult> drain() {
        Map<String, ActualResult> copy = Map.copyOf(RESULTS);
        RESULTS.clear();
        return copy;
    }

    private static String truncate(String text) {
        if (text == null) {
            return "";
        }
        return text.length() <= MAX_RESULT_LENGTH
                ? text
                : text.substring(0, MAX_RESULT_LENGTH) + "...";
    }
}
