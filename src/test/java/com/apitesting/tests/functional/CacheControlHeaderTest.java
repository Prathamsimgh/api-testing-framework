package com.apitesting.tests.functional;

import java.util.HashMap;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class CacheControlHeaderTest {

    private static Map<String, String> parse(String header) {
        Map<String, String> directives = new HashMap<>();
        if (header == null || header.trim().isEmpty()) {
            return directives;
        }
        for (String part : header.split(",")) {
            String directive = part.trim().toLowerCase();
            int eq = directive.indexOf('=');
            if (eq >= 0) {
                directives.put(directive.substring(0, eq).trim(),
                        directive.substring(eq + 1).trim().replace("\"", ""));
            } else if (!directive.isEmpty()) {
                directives.put(directive, null);
            }
        }
        return directives;
    }

    @DataProvider(name = "headers")
    public Object[][] headers() {
        return new Object[][] {
            { "max-age=3600", "max-age", "3600" },
            { "public, max-age=60", "max-age", "60" },
            { "no-store", "no-store", null },
            { "private, no-cache", "no-cache", null },
            { "MAX-AGE=0, must-revalidate", "max-age", "0" },
        };
    }

    @Test(dataProvider = "headers", groups = { "functional" })
    public void directiveIsParsed(String header, String name, String value) {
        Map<String, String> directives = parse(header);
        Assert.assertTrue(directives.containsKey(name),
                "Missing directive '" + name + "' in: " + header);
        Assert.assertEquals(directives.get(name), value,
                "Wrong value for '" + name + "' in: " + header);
    }

    @Test(groups = { "functional" })
    public void emptyHeaderHasNoDirectives() {
        Assert.assertTrue(parse("").isEmpty());
        Assert.assertTrue(parse(null).isEmpty());
    }
}
