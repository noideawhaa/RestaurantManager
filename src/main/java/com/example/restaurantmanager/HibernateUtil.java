
package com.example.restaurantmanager;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static final SessionFactory sessionFactory =
            new Configuration()
                    .configure("hibernate.cfg.xml")
                    .addAnnotatedClass(Customer.class)
                    .addAnnotatedClass(Employee.class)
                    .addAnnotatedClass(DiningTable.class)
                    .addAnnotatedClass(Category.class)
                    .addAnnotatedClass(MenuItem.class)
                    .addAnnotatedClass(Reservation.class)
                    .addAnnotatedClass(Order.class)
                    .addAnnotatedClass(OrderItem.class)
                    .addAnnotatedClass(Payment.class)
                    .addAnnotatedClass(AuditLog.class)
                    .buildSessionFactory();

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}
