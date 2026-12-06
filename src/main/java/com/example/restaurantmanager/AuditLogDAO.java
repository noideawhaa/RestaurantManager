package com.example.restaurantmanager;

import org.hibernate.Session;
import java.util.List;

public class AuditLogDAO {

    public AuditLog findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(AuditLog.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<AuditLog> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM AuditLog ORDER BY changedAt DESC",
                    AuditLog.class).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}