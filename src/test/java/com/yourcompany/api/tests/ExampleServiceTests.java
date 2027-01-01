package com.yourcompany.api.tests;

import com.yourcompany.api.base.ApiTestBase;
import com.yourcompany.api.utilities.testdata.ApiExcelTestCases;
import com.yourcompany.api.utilities.testdata.ApiTestCaseRow;
import com.yourcompany.api.utilities.testdata.ApiTestResultRecorder;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

/**
 * Template example of a data-driven test class.
 *
 * <p>The class is {@link Disabled} because the template has no real endpoint yet. It still
 * compiles as part of the build, so broken imports or signatures are caught. To enable it:</p>
 * <ol>
 *     <li>Add a service method that sends the request, and assign its result to {@code response}.</li>
 *     <li>Remove {@code @Disabled} from this class.</li>
 *     <li>Set the repository variable {@code RUN_API_TESTS} to {@code true}.</li>
 * </ol>
 *
 * @see ApiTestBase
 * @see ApiExcelTestCases
 */
@Disabled("Template example: enable once a real endpoint is configured")
@Feature("Example service")
@Tag("template")
class ExampleServiceTests extends ApiTestBase {

    /**
     * Supplies one argument per row in the {@code REG_POSITIVE} group.
     *
     * @return rows with {@code Automation = Yes} in that group
     */
    static Stream<ApiTestCaseRow> registrationPositiveCases() {
        return ApiExcelTestCases.forParameterGroup("REG_POSITIVE").stream();
    }

    /**
     * Resolves the request body, sends the request, and records the status.
     *
     * <p>{@code response} is {@code null} until a service call is added, so this test
     * cannot pass yet. Any failure is recorded on the row and then rethrown.</p>
     *
     * @param tc one workbook row
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("registrationPositiveCases")
    @DisplayName("Example registration with valid data")
    @Tag("positive")
    void registerWithValidData(ApiTestCaseRow tc) {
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
