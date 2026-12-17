package com.apitesting.tests.functional;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class RateLimitHeadersTest {

    private static int parseRemaining(String headerValue) {
        if (headerValue == null || headerValue.isBlank()) {
            return -1;
        }
        try {
            int remaining = Integer.parseInt(headerValue.trim());
            return Math.max(remaining, 0);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static boolean shouldBackOff(String headerValue) {
        int remaining = parseRemaining(headerValue);
        return remaining == 0;
    }

    @DataProvider(name = "remainingHeaders")
    public Object[][] remainingHeaders() {
        return new Object[][] {
            { "42", 42 },
            { " 7 ", 7 },
            { "0", 0 },
            { "-3", 0 },
            { "", -1 },
            { null, -1 },
            { "not-a-number", -1 },
        };
    }

    @Test(dataProvider = "remainingHeaders", groups = { "functional" })
    public void remainingHeaderParsesSafely(String headerValue, int expected) {
        Assert.assertEquals(parseRemaining(headerValue), expected,
                "X-RateLimit-Remaining value " + headerValue + " parsed wrong");
    }

    @Test(groups = { "functional" })
    public void backOffOnlyWhenQuotaIsExhausted() {
        Assert.assertTrue(shouldBackOff("0"));
        Assert.assertFalse(shouldBackOff("1"));
        Assert.assertFalse(shouldBackOff(null),
                "Missing header should not trigger back-off");
    }
}
