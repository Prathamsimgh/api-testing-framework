package com.apitesting.tests.functional;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class PaginationParamsTest {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private static int normalizePage(int page) {
        return Math.max(page, 1);
    }

    private static int normalizePageSize(int pageSize) {
        if (pageSize <= 0) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }

    private static int offsetFor(int page, int pageSize) {
        return (normalizePage(page) - 1) * normalizePageSize(pageSize);
    }

    @DataProvider(name = "pages")
    public Object[][] pages() {
        return new Object[][] {
            { 1, 20, 0 },
            { 2, 20, 20 },
            { 3, 10, 20 },
            { 0, 20, 0 },
            { -5, 20, 0 },
            { 2, 0, 20 },
            { 2, 500, 100 },
        };
    }

    @Test(dataProvider = "pages", groups = { "functional" })
    public void offsetIsComputedFromPageAndSize(int page, int pageSize, int expectedOffset) {
        Assert.assertEquals(offsetFor(page, pageSize), expectedOffset,
                "Offset for page " + page + " size " + pageSize + " computed wrong");
    }

    @Test(groups = { "functional" })
    public void pageSizeIsClampedToMax() {
        Assert.assertEquals(normalizePageSize(1000), MAX_PAGE_SIZE);
        Assert.assertEquals(normalizePageSize(100), MAX_PAGE_SIZE);
    }

    @Test(groups = { "functional" })
    public void invalidPageSizeFallsBackToDefault() {
        Assert.assertEquals(normalizePageSize(0), DEFAULT_PAGE_SIZE);
        Assert.assertEquals(normalizePageSize(-10), DEFAULT_PAGE_SIZE);
    }
}
