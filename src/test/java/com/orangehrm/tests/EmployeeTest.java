package com.orangehrm.tests;

import com.orangehrm.base.BaseTest;
import com.orangehrm.components.SideMenu;
import com.orangehrm.components.Toast;
import com.orangehrm.data.Employee;
import com.orangehrm.data.EmployeeRow;
import com.orangehrm.data.TestDataFactory;
import com.orangehrm.pages.AddEmployeePage;
import com.orangehrm.pages.EmployeeListPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.PersonalDetailsPage;
import com.orangehrm.utils.EmployeeCleaner;
import com.orangehrm.utils.ScreenshotUtils;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;
import java.util.stream.Collectors;

@Feature("Employee management")
public class EmployeeTest extends BaseTest {

    private static final int MAX_SEARCH_CANDIDATES = 10;

    private final SideMenu sideMenu = new SideMenu();
    private final Toast toast = new Toast();
    private final EmployeeCleaner cleaner = new EmployeeCleaner();

    @BeforeMethod(alwaysRun = true)
    public void logIn() {
        new LoginPage().loginAsAdmin();
    }

    // TestNG runs this before BaseTest closes the browser
    @AfterMethod(alwaysRun = true)
    public void deleteCreatedEmployees() {
        cleaner.deleteAll();
    }

    @Test(groups = {"smoke", "regression"},
            description = "Searching by name returns the matching employee with correct details")
    public void searchShouldReturnMatchingEmployee() {
        EmployeeListPage employeeList = sideMenu.openEmployeeList();
        EmployeeRow existing = typeUniqueEmployeeName(employeeList);

        List<EmployeeRow> results = employeeList.chooseSuggestionAndSearch(existing.getFullName()).getEmployees();
        ScreenshotUtils.attach("Employee search result");

        Assert.assertFalse(results.isEmpty(), "Search returned no results for " + existing);
        for (EmployeeRow result : results) {
            Assert.assertEquals(result.getFullName(), existing.getFullName(),
                    "Search returned an employee that does not match the searched name");
        }
        Assert.assertTrue(results.stream().anyMatch(result -> result.getId().equals(existing.getId())),
                "Expected " + existing + " in the results but found " + results);
    }

    @Test(groups = "regression",
            description = "A new employee is saved and can be found and opened afterwards")
    public void createdEmployeeShouldBePersisted() {
        Employee employee = TestDataFactory.newEmployee();
        AddEmployeePage addEmployee = sideMenu.openEmployeeList().openAddEmployee();
        Assert.assertFalse(addEmployee.getGeneratedId().isEmpty(), "No Employee ID was generated");

        create(addEmployee, employee);
        Assert.assertEquals(toast.getSuccessMessage(), "Successfully Saved", "Wrong message after creation");
        assertDetails(new PersonalDetailsPage().waitUntilLoaded(), employee, "right after creation");
        ScreenshotUtils.attach("Employee created");

        EmployeeListPage employeeList = sideMenu.openEmployeeList().searchById(employee.getId());
        assertOnlyResult(employeeList, employee);
        ScreenshotUtils.attach("Created employee in the list");

        assertDetails(employeeList.openEmployee(employee.getId()), employee, "after reopening the record");
    }

    @Test(groups = "regression",
            description = "An edited name is kept after saving, refreshing and reopening the record")
    public void editedEmployeeShouldBePersisted() {
        Employee original = TestDataFactory.newEmployee();
        Employee edited = TestDataFactory.editedCopyOf(original);
        create(sideMenu.openEmployeeList().openAddEmployee(), original);
        PersonalDetailsPage details = new PersonalDetailsPage().waitUntilLoaded();
        assertDetails(details, original, "before editing");

        details.updateName(edited);
        Assert.assertEquals(toast.getSuccessMessage(), "Successfully Updated", "Wrong message after update");
        assertDetails(details.waitUntilLoaded(), edited, "after saving");

        assertDetails(details.refresh(), edited, "after refreshing the page");
        ScreenshotUtils.attach("Updated employee after refresh");

        EmployeeListPage employeeList = sideMenu.openEmployeeList().searchById(edited.getId());
        assertOnlyResult(employeeList, edited);
        assertDetails(employeeList.openEmployee(edited.getId()), edited, "after navigating away and returning");
    }

    private void create(AddEmployeePage addEmployee, Employee employee) {
        cleaner.register(employee.getId());
        addEmployee.create(employee);
    }

    /**
     * Picks an employee from the list at runtime, because the shared demo data changes constantly.
     * The name must give exactly one suggestion: a suggestion selects one employee, so with
     * duplicates the search could correctly return the other one.
     */
    private EmployeeRow typeUniqueEmployeeName(EmployeeListPage employeeList) {
        List<EmployeeRow> candidates = employeeList.getEmployees().stream()
                .filter(EmployeeRow::isSearchable)
                .limit(MAX_SEARCH_CANDIDATES)
                .collect(Collectors.toList());
        for (EmployeeRow candidate : candidates) {
            // Also rejects "No Records Found", e.g. when another demo user just deleted the employee
            List<String> suggestions = employeeList.typeNameAndGetSuggestions(candidate.getFullName());
            if (suggestions.equals(List.of(candidate.getFullName()))) {
                return candidate;
            }
        }
        throw new AssertionError("None of these employees has a unique name: " + candidates);
    }

    private void assertOnlyResult(EmployeeListPage employeeList, Employee expected) {
        List<EmployeeRow> results = employeeList.getEmployees();
        Assert.assertEquals(results.size(), 1, "Expected one result for ID " + expected.getId() + ": " + results);
        Assert.assertEquals(results.get(0).getId(), expected.getId(), "Wrong employee ID in the list");
        Assert.assertEquals(results.get(0).getFullName(), expected.getFullName(), "Wrong employee name in the list");
    }

    private void assertDetails(PersonalDetailsPage details, Employee expected, String when) {
        Assert.assertEquals(details.getFullName(), expected.getFullName(), "Wrong employee name " + when);
        Assert.assertEquals(details.getEmployeeId(), expected.getId(), "Wrong employee ID " + when);
    }
}
