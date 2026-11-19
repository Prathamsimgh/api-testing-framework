package com.apitesting.tests.functional;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class RetryPolicyTest {

    private static final int MAX_RETRIES = 3;
    private static final long BASE_DELAY_MS = 100;

    @DataProvider(name = "retryableStatuses")
    public Object[][] retryableStatuses() {
        return new Object[][] {
            { 408, true },
            { 429, true },
            { 500, true },
            { 502, true },
            { 503, true },
            { 504, true },
            { 200, false },
            { 400, false },
            { 404, false },
        };
    }

    @Test(dataProvider = "retryableStatuses", groups = { "functional" })
    public void retryableStatusIsClassified(int code, boolean retryable) {
        boolean isRetryable = code == 408 || code == 429 || (code >= 500 && code < 600);
        Assert.assertEquals(isRetryable, retryable, "Status " + code + " classified wrong");
    }

    @Test(groups = { "functional" })
    public void backoffDelayGrowsExponentially() {
        Assert.assertEquals(backoffDelay(0), 100L);
        Assert.assertEquals(backoffDelay(1), 200L);
        Assert.assertEquals(backoffDelay(2), 400L);
    }

    @Test(groups = { "functional" })
    public void retriesStopAfterMaxAttempts() {
        Assert.assertFalse(shouldRetry(500, MAX_RETRIES), "must not retry past max attempts");
        Assert.assertTrue(shouldRetry(500, MAX_RETRIES - 1), "must retry below max attempts");
        Assert.assertFalse(shouldRetry(200, 0), "must not retry a success");
    }

    private static long backoffDelay(int attempt) {
        return BASE_DELAY_MS * (1L << attempt);
    }

    private static boolean shouldRetry(int status, int attemptsUsed) {
        boolean retryable = status == 408 || status == 429 || (status >= 500 && status < 600);
        return retryable && attemptsUsed < MAX_RETRIES;
    }
}
