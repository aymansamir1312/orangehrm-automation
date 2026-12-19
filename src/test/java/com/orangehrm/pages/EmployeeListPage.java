package com.orangehrm.pages;

import com.orangehrm.components.DataTable;
import com.orangehrm.components.Toast;
import com.orangehrm.data.EmployeeRow;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

public class EmployeeListPage extends BasePage {

    private static final String URL_PATH = "/pim/viewEmployeeList";
    private static final String ID_COLUMN = "Id";
    private static final String FIRST_NAME_COLUMN = "First (& Middle) Name";
    private static final String LAST_NAME_COLUMN = "Last Name";

    private static final By ADD_EMPLOYEE_TAB = By.xpath("//a[normalize-space()='Add Employee']");
    private static final By NAME_FILTER = inputWithLabel("Employee Name");
    private static final By NAME_SUGGESTION = By.cssSelector(".oxd-autocomplete-option");
    private static final String SEARCHING = "Searching";
    private static final String NO_SUGGESTIONS = "No Records Found";
    private static final By ID_FILTER = inputWithLabel("Employee Id");
    private static final By SEARCH_BUTTON = By.cssSelector(".oxd-table-filter button[type='submit']");
    private static final By EDIT_ICON = By.cssSelector(".bi-pencil-fill");
    private static final By DELETE_ICON = By.cssSelector(".bi-trash");
    private static final By CONFIRM_DELETE = By.cssSelector(".orangehrm-dialog-popup .oxd-button--label-danger");

    private final DataTable table = new DataTable();

    public EmployeeListPage waitUntilLoaded() {
        WaitUtils.urlContains(URL_PATH);
        table.waitForRows();
        return this;
    }

    @Step("Open the Add Employee page")
    public AddEmployeePage openAddEmployee() {
        click(ADD_EMPLOYEE_TAB);
        return new AddEmployeePage().waitUntilLoaded();
    }

    /**
     * Types a name into the Employee Name filter and returns all suggestions, or "No Records Found".
     * The suggestions come from every employee, not only those on the current page.
     */
    @Step("Type employee name: {fullName}")
    public List<String> typeNameAndGetSuggestions(String fullName) {
        replaceText(NAME_FILTER, fullName);
        // Old suggestions or "Searching...." can still be shown; wait for the result of this name
        return WaitUtils.until(driver -> {
            List<String> suggestions = driver.findElements(NAME_SUGGESTION).stream()
                    .filter(WebElement::isDisplayed)
                    .map(suggestion -> suggestion.getText().trim())
                    .collect(Collectors.toList());
            boolean loaded = (suggestions.contains(fullName) || suggestions.contains(NO_SUGGESTIONS))
                    && suggestions.stream().noneMatch(text -> text.startsWith(SEARCHING));
            return loaded ? suggestions : null;
        }, "name suggestions for " + fullName);
    }

    /** Call after {@link #typeNameAndGetSuggestions}. */
    @Step("Choose suggestion {fullName} and search")
    public EmployeeListPage chooseSuggestionAndSearch(String fullName) {
        WaitUtils.visibleWithText(NAME_SUGGESTION, fullName).click();
        return search();
    }

    @Step("Search employee by ID: {id}")
    public EmployeeListPage searchById(String id) {
        replaceText(ID_FILTER, id);
        return search();
    }

    public List<EmployeeRow> getEmployees() {
        return table.rows().stream()
                .map(row -> new EmployeeRow(
                        row.get(ID_COLUMN), row.get(FIRST_NAME_COLUMN), row.get(LAST_NAME_COLUMN)))
                .collect(Collectors.toList());
    }

    @Step("Open employee {id}")
    public PersonalDetailsPage openEmployee(String id) {
        table.findRow(ID_COLUMN, id).click(EDIT_ICON);
        return new PersonalDetailsPage().waitUntilLoaded();
    }

    @Step("Delete employee {id}")
    public EmployeeListPage deleteEmployee(String id) {
        table.findRow(ID_COLUMN, id).click(DELETE_ICON);
        click(CONFIRM_DELETE);
        new Toast().getSuccessMessage();
        WaitUtils.loaderGone();
        return this;
    }

    private EmployeeListPage search() {
        table.reloadWith(() -> click(SEARCH_BUTTON));
        return this;
    }
}
