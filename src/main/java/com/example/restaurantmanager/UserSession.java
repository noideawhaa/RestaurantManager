
package com.example.restaurantmanager;

public class UserSession {

    private static Employee currentEmployee;

    public static void setCurrentEmployee(Employee employee) {
        currentEmployee = employee;
    }

    public static Employee getCurrentEmployee() {
        return currentEmployee;
    }

    public static void logout() {
        currentEmployee = null;
    }
}
