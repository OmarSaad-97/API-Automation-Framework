package com.yourcompany.api.utilities.testdata;


import org.jspecify.annotations.NonNull;
/**
 * One automated test case read from the Test Cases sheet.
 *
 * @param tcId            Test Case ID, used as the key for results
 * @param scenarioId      Scenario the case belongs to
 * @param operationId     API operation under test
 * @param title           Human-readable title, shown as the JUnit display name
 * @param method          HTTP method, for example {@code POST}
 * @param endpoint        Path relative to the base URL
 * @param requestParameter Query parameters, if any
 * @param requestBody     Request body, may contain placeholders resolved by ApiExcelTestCases
 * @param expectedStatus  Expected HTTP status code
 * @param parameterGroup  Group name such as {@code REG_POSITIVE}
 */
public record ApiTestCaseRow(String tcId, String scenarioId, String operationId, String title,
                             String method, String endpoint, String requestParameter, String requestBody,
                             int expectedStatus, String parameterGroup) {


    @Override
    @NonNull
    public String toString() { return tcId + " - " + title; } // clean JUnit display names
}

