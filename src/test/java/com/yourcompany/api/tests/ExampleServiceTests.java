package com.yourcompany.api.tests;

import com.yourcompany.api.base.ApiTestBase;
import com.yourcompany.api.utilities.testdata.ApiExcelTestCases;
import com.yourcompany.api.utilities.testdata.ApiTestCaseRow;
import com.yourcompany.api.utilities.testdata.ApiTestResultRecorder;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

/**
 * Data-driven tests for user registration.
 *
 * <p>Rows come from the Excel workbook, filtered by the parameter group {@code REG_POSITIVE}.
 * For each row the test:</p>
 * <ol>
 *     <li>resolves the request body from the row;</li>
 *     <li>sends the request (not wired yet, see the note in {@link #exampleTestCases(ApiTestCaseRow)});</li>
 *     <li>verifies the status against the expected value in the row and records the result.</li>
 * </ol>
 *
 * <p>Any exception is recorded as an error on the row and then rethrown, so JUnit still reports the failure.</p>
 *
 * @see ApiTestBase
 * @see ApiExcelTestCases
 */
@Feature("User registration")
class ExampleServiceTests extends ApiTestBase {

    /**
     * Supplies one argument per positive registration row in the workbook.
     *
     * @return rows in the {@code REG_POSITIVE} group
     */
    static Stream<ApiTestCaseRow> exampleTestCases() {
        return ApiExcelTestCases.forParameterGroup("REG_POSITIVE").stream();
    }

    /**
     * Registers a user with valid data and checks the response status.
     *
     * <p><b>Note:</b> the service call is not wired yet. {@code response} is {@code null}, so
     * {@code verifyStatus} will fail until you add a registration method (for example
     * {@code UserService.register(...)}) and assign its result here. The payload is already
     * resolved, ready to be sent.</p>
     *
     * @param tc one workbook row with the request body and the expected status
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("exampleTestCases")
    @DisplayName("")
    @Tag("")
    void exampleTestCases(ApiTestCaseRow tc) {
        try {
            String payload = ApiExcelTestCases.resolve(tc.requestBody());
            Response response = null;
            ApiTestResultRecorder.verifyStatus(tc, response);
        } catch (Throwable t) {
            ApiTestResultRecorder.recordError(tc, t.toString());
            throw t;
        }
    }
}
