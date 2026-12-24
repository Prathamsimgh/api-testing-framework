package com.apitesting.tests.functional;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class EtagConditionalRequestTest {

    private static String normalizeEtag(String etag) {
        if (etag == null || etag.isBlank()) {
            return null;
        }
        String value = etag.trim();
        if (value.startsWith("W/")) {
            value = value.substring(2).trim();
        }
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        return value.isEmpty() ? null : value;
    }

    private static boolean isNotModified(String ifNoneMatch, String currentEtag) {
        if (ifNoneMatch == null || currentEtag == null) {
            return false;
        }
        if (ifNoneMatch.trim().equals("*")) {
            return true;
        }
        String current = normalizeEtag(currentEtag);
        for (String candidate : ifNoneMatch.split(",")) {
            if (current != null && current.equals(normalizeEtag(candidate))) {
                return true;
            }
        }
        return false;
    }

    @DataProvider(name = "etagCases")
    public Object[][] etagCases() {
        return new Object[][] {
            { "\"abc123\"", "\"abc123\"", true },
            { "W/\"abc123\"", "\"abc123\"", true },
            { "\"old\", \"abc123\"", "\"abc123\"", true },
            { "*", "\"abc123\"", true },
            { "\"different\"", "\"abc123\"", false },
            { null, "\"abc123\"", false },
            { "\"abc123\"", null, false },
            { "", "\"abc123\"", false },
        };
    }

    @Test(dataProvider = "etagCases", groups = { "functional" })
    public void ifNoneMatchDecides304(String ifNoneMatch, String currentEtag,
            boolean expected) {
        Assert.assertEquals(isNotModified(ifNoneMatch, currentEtag), expected,
                "If-None-Match " + ifNoneMatch + " vs ETag " + currentEtag);
    }

    @Test(groups = { "functional" })
    public void weakAndStrongFormsCompareEqual() {
        Assert.assertEquals(normalizeEtag("W/\"v2\""), normalizeEtag("\"v2\""));
        Assert.assertNull(normalizeEtag("  "));
    }
}
