package com.example.shoesapp.Model;

public class User {

    private final int userId;
    private final String lastName;
    private final String firstName;
    private final String middleName;
    private final String login;
    private final String roleName;

    public User(int userId, String lastName, String firstName, String middleName,
                String login, String roleName) {
        this.userId = userId;
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
        this.login = login;
        this.roleName = roleName;
    }

    public int getUserId() {
        return userId;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public String getLogin() {
        return login;
    }

    public String getRoleName() {
        return roleName;
    }

    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        sb.append(lastName).append(' ').append(firstName);
        if (middleName != null && !middleName.isBlank()) {
            sb.append(' ').append(middleName);
        }
        return sb.toString();
    }

    public boolean isAdmin() {
        return roleName != null && roleName.equalsIgnoreCase("Администратор");
    }

    public boolean isManager() {
        return roleName != null && roleName.equalsIgnoreCase("Менеджер");
    }

    public boolean isManagerOrAdmin() {
        return isAdmin() || isManager();
    }

    @Override
    public String toString() {
        // В ComboBox выбора клиента отображается ФИО.
        return getFullName();
    }
}
