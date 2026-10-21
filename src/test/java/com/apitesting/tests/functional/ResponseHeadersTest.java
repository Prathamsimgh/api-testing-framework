package com.apitesting.tests.functional;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.TreeMap;

public class ResponseHeadersTest {

    /** HTTP header names are case-insensitive, so lookups fold case. */
    private Map<String, String> headersOf(String... pairs) {
        Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (int i = 0; i < pairs.length; i += 2) {
            headers.put(pairs[i], pairs[i + 1]);
        }
        return headers;
    }

    @DataProvider(name = "contentTypes")
    public Object[][] contentTypes() {
        return new Object[][] {
            { "application/json", true },
            { "application/json; charset=utf-8", true },
            { "application/problem+json", true },
            { "application/xml", false },
            { "text/html", false },
            { "", false },
        };
    }

    @Test(dataProvider = "contentTypes", groups = { "functional" })
    public void jsonContentTypeDetected(String contentType, boolean expected) {
        boolean isJson = contentType.startsWith("application/json")
                || contentType.contains("+json");
        Assert.assertEquals(isJson, expected, "Misclassified content type: " + contentType);
    }

    @Test(groups = { "functional" })
    public void headerLookupIsCaseInsensitive() {
        Map<String, String> headers = headersOf("Content-Type", "application/json");
        Assert.assertEquals(headers.get("content-type"), "application/json");
        Assert.assertEquals(headers.get("CONTENT-TYPE"), "application/json");
    }

    @Test(groups = { "functional" })
    public void missingHeaderFallsBackToDefault() {
        Map<String, String> headers = headersOf("Content-Type", "application/json");
        String requestId = headers.getOrDefault("X-Request-Id", "unknown");
        Assert.assertEquals(requestId, "unknown");
    }

    @Test(groups = { "functional" })
    public void rateLimitRemainingIsNumeric() {
        Map<String, String> headers = headersOf("X-RateLimit-Remaining", "499");
        int remaining = Integer.parseInt(headers.get("X-RateLimit-Remaining"));
        Assert.assertTrue(remaining >= 0, "Rate limit remaining should be non-negative");
    }
}
