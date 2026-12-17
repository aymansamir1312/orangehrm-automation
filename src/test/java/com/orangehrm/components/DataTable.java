package com.orangehrm.components;

import com.orangehrm.driver.DriverManager;
import com.orangehrm.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

/** An OrangeHRM result table. Rows are found by cell value and columns by header text, never by index. */
public class DataTable {

    private static final By HEADER_CELL = By.cssSelector(".oxd-table-header-cell");
    private static final By ROW = By.cssSelector(".oxd-table-card");
    private static final By CELL = By.cssSelector(".oxd-table-cell");

    public void waitForRows() {
        WaitUtils.allVisible(ROW);
        WaitUtils.loaderGone();
    }

    /** Runs an action that reloads the table, then waits for the old rows to be replaced. */
    public void reloadWith(Runnable action) {
        List<WebElement> oldRows = findRows();
        action.run();
        if (!oldRows.isEmpty()) {
            WaitUtils.stale(oldRows.get(0));
        }
        WaitUtils.loaderGone();
    }

    /** Current rows; empty when nothing was found. */
    public List<Row> rows() {
        List<String> headers = DriverManager.getDriver().findElements(HEADER_CELL).stream()
                .map(header -> header.getText().trim())
                .collect(Collectors.toList());
        return findRows().stream()
                .map(element -> new Row(element, headers))
                .collect(Collectors.toList());
    }

    public Row findRow(String column, String value) {
        return rows().stream()
                .filter(row -> row.get(column).equals(value))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "No table row where '" + column + "' is '" + value + "'"));
    }

    private List<WebElement> findRows() {
        return DriverManager.getDriver().findElements(ROW);
    }

    public static class Row {

        private final WebElement element;
        private final List<String> headers;

        private Row(WebElement element, List<String> headers) {
            this.element = element;
            this.headers = headers;
        }

        public String get(String column) {
            int index = headers.indexOf(column);
            if (index < 0) {
                throw new NoSuchElementException("No table column '" + column + "' in " + headers);
            }
            return element.findElements(CELL).get(index).getText().trim();
        }

        public void click(By button) {
            element.findElement(button).click();
        }
    }
}
