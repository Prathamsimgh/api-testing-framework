package com.apitesting.tests.functional;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class ContentTypeTest {

    private static boolean isJsonContentType(String contentType) {
        if (contentType == null) {
            return false;
        }
        String mediaType = contentType.split(";", 2)[0].trim().toLowerCase();
        return mediaType.equals("application/json") || mediaType.endsWith("+json");
    }

    @DataProvider(name = "contentTypes")
    public Object[][] contentTypes() {
        return new Object[][] {
            { "application/json", true },
            { "application/json; charset=utf-8", true },
            { "Application/JSON", true },
            { "application/vnd.api+json", true },
            { "application/hal+json; charset=utf-8", true },
            { "text/html", false },
            { "application/xml", false },
            { "text/plain", false },
            { "", false },
            { null, false },
        };
    }

    @Test(dataProvider = "contentTypes", groups = { "functional" })
    public void jsonContentTypeDetected(String contentType, boolean expected) {
        Assert.assertEquals(isJsonContentType(contentType), expected,
                "Content-Type '" + contentType + "' classified wrong");
    }
}
