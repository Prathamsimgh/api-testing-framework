package com.apitesting.tests.functional;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class QueryParamEncodingTest {

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("UTF-8 must always be available", e);
        }
    }

    @DataProvider(name = "params")
    public Object[][] params() {
        return new Object[][] {
            { "hello world", "hello+world" },
            { "a&b=c", "a%26b%3Dc" },
            { "plain", "plain" },
            { "", "" },
            { "100%", "100%25" },
        };
    }

    @Test(dataProvider = "params", groups = { "functional" })
    public void queryParamIsEncoded(String raw, String expected) {
        Assert.assertEquals(encode(raw), expected,
                "Query param '" + raw + "' encoded wrong");
    }
}
