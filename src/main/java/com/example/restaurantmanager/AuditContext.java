
package com.example.restaurantmanager;

import org.hibernate.Session;

public class AuditContext {

    public static void setCurrentUser(Session session) {

        Employee employee = UserSession.getCurrentEmployee();

        if (employee == null || employee.getUsername() == null) {
            return;
        }

        session.createNativeQuery(
                        "SELECT set_config('app.username', :username, true)"
                )
                .setParameter("username", employee.getUsername())
                .getSingleResult();
    }
}
