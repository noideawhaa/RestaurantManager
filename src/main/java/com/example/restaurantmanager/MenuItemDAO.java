package com.example.restaurantmanager;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class MenuItemDAO {

    public void save(MenuItem item) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.persist(item);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }

    public MenuItem findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(MenuItem.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<MenuItem> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT m FROM MenuItem m " +
                            "JOIN FETCH m.category " +
                            "ORDER BY m.itemId",
                    MenuItem.class
            ).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public void update(MenuItem item) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.merge(item);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }

    public void delete(Long id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            MenuItem item = session.find(MenuItem.class, id);
            if (item != null) session.remove(item);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }

    public List<MenuItem> findByCategory(String categoryName) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT m FROM MenuItem m " +
                                    "JOIN FETCH m.category c " +
                                    "WHERE (:category = 'ALL' OR c.categoryName = :category) " +
                                    "ORDER BY m.itemId",
                            MenuItem.class
                    ).setParameter("category", categoryName)
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

}