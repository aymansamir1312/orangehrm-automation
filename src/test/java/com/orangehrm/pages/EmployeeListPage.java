package com.orangehrm.pages;

import com.orangehrm.components.DataTable;
import com.orangehrm.components.Toast;
import com.orangehrm.data.EmployeeRow;
import com.orangehrm.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import java.util.List;
import java.util.stream.Collectors;

public class EmployeeListPage extends BasePage {

    private static final String URL_PATH = "/pim/viewEmployeeList";
    private static final String ID_COLUMN = "Id";
    private static final String FIRST_NAME_COLUMN = "First (& Middle) Name";
    private static final String LAST_NAME_COLUMN = "Last Name";

    private static final By ADD_EMPLOYEE_TAB = By.xpath("//a[normalize-space()='Add Employee']");
    private static final By NAME_FILTER = inputWithLabel("Employee Name");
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

    /** The suggestions come from every employee, not only those on the current page. */
    @Step("Type employee name: {fullName}")
    public List<String> typeNameAndGetSuggestions(String fullName) {
        return typeAndGetSuggestions(NAME_FILTER, fullName);
    }

    /** Call after {@link #typeNameAndGetSuggestions}. */
    @Step("Choose suggestion {fullName} and search")
    public EmployeeListPage chooseSuggestionAndSearch(String fullName) {
        chooseSuggestion(fullName);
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
    public void deleteEmployee(String id) {
        table.findRow(ID_COLUMN, id).click(DELETE_ICON);
        click(CONFIRM_DELETE);
        // Only waits for the confirmation; EmployeeCleaner proves the deletion by searching again
        new Toast().getSuccessMessage();
        WaitUtils.loaderGone();
    }

    private EmployeeListPage search() {
        table.reloadWith(() -> click(SEARCH_BUTTON));
        return this;
    }
}
