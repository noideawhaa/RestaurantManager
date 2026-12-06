package com.example.restaurantmanager;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class DiningTableDAO {

    public void save(DiningTable table) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.persist(table);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }

    public DiningTable findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(DiningTable.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<DiningTable> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM DiningTable", DiningTable.class).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public void update(DiningTable table) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.merge(table);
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
            DiningTable table = session.find(DiningTable.class, id);
            if (table != null) session.remove(table);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }
}