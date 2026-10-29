package com.apitesting.tests.functional;

import java.util.HashMap;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class JsonFieldValidationTest {

    @DataProvider(name = "responseBodies")
    public Object[][] responseBodies() {
        return new Object[][] {
            { body(1, "Sample post"), true },
            { body(0, "Sample post"), false },
            { body(1, ""), false },
            { body(1, null), false },
        };
    }

    @Test(dataProvider = "responseBodies", groups = { "functional" })
    public void resourceBodyIsValid(Map<String, Object> body, boolean valid) {
        Assert.assertEquals(isValidResource(body), valid, "Body classified wrong: " + body);
    }

    private static Map<String, Object> body(int id, String title) {
        Map<String, Object> body = new HashMap<>();
        body.put("id", id);
        body.put("title", title);
        return body;
    }

    private static boolean isValidResource(Map<String, Object> body) {
        Object id = body.get("id");
        Object title = body.get("title");
        return id instanceof Integer && (Integer) id > 0
                && title instanceof String && !((String) title).isBlank();
    }
}
