package com.example.restaurantmanager;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CustomerDAO {

    // CREATE
    public void save(Customer customer) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            Object result = session.createNativeQuery(
                    "SELECT current_setting('app.username', true)"
            ).getSingleResult();

            System.out.println("Database username: " + result);
            System.out.println(
                    UserSession.getCurrentEmployee().getUsername()
            );
            session.persist(customer);

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    // READ - Find by ID
    public Customer findById(Long id) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.find(Customer.class, id);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // READ - Find all customers using HQL
    public List<Customer> findAll() {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Customer", Customer.class
            ).getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // UPDATE
    public void update(Customer customer) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.merge(customer);

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    // DELETE
    public void delete(Long id) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            Customer customer = session.find(Customer.class, id);

            if (customer != null) {
                session.remove(customer);
            }

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
}
