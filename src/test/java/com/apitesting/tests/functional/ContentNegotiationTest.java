package com.apitesting.tests.functional;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class ContentNegotiationTest {

    private static final String DEFAULT_MEDIA_TYPE = "application/json";

    private static String acceptHeaderFor(Integer version) {
        if (version == null || version < 1) {
            return DEFAULT_MEDIA_TYPE;
        }
        return "application/vnd.api.v" + version + "+json";
    }

    @DataProvider(name = "versions")
    public Object[][] versions() {
        return new Object[][] {
            { 1, "application/vnd.api.v1+json" },
            { 2, "application/vnd.api.v2+json" },
            { null, "application/json" },
            { 0, "application/json" },
            { -1, "application/json" },
        };
    }

    @Test(dataProvider = "versions", groups = { "functional" })
    public void acceptHeaderCarriesApiVersion(Integer version, String expectedHeader) {
        Assert.assertEquals(acceptHeaderFor(version), expectedHeader,
                "Accept header for version " + version + " built wrong");
    }

    @Test(groups = { "functional" })
    public void versionedMediaTypeKeepsJsonSuffix() {
        Assert.assertTrue(acceptHeaderFor(3).endsWith("+json"),
                "Versioned media type should keep the +json suffix");
    }

    @Test(groups = { "functional" })
    public void missingVersionFallsBackToPlainJson() {
        Assert.assertEquals(acceptHeaderFor(null), DEFAULT_MEDIA_TYPE);
    }
}
