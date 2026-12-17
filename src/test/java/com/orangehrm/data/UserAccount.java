package com.orangehrm.data;

/** Login details for an employee. toString() omits the password because Allure prints it in step parameters. */
public class UserAccount {

    private final String username;
    private final String password;

    public UserAccount(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return username;
    }
}
