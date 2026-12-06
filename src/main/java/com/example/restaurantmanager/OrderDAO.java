
package com.example.restaurantmanager;

import java.math.BigDecimal;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.time.LocalDateTime;

public class OrderDAO {

    public boolean save(Order order) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            System.out.println("Employee: " +
                    UserSession.getCurrentEmployee().getUsername());

            Object result = session.createNativeQuery(
                    "SELECT current_setting('app.username', true)"
            ).getSingleResult();

            System.out.println("Database username: " + result);
            Order newOrder = new Order();

            newOrder.setReservation(
                    session.getReference(
                            Reservation.class,
                            order.getReservation().getReservationId()
                    )
            );

            newOrder.setEmployee(
                    session.getReference(
                            Employee.class,
                            order.getEmployee().getEmployeeId()
                    )
            );

            newOrder.setOrderDate(order.getOrderDate());
            newOrder.setTotalAmount(order.getTotalAmount());
            newOrder.setStatus(order.getStatus());

            session.persist(newOrder);
            tx.commit();
            return true;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    public Order findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(Order.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Order> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT o FROM Order o " +
                            "JOIN FETCH o.reservation r " +
                            "JOIN FETCH r.customer " +
                            "JOIN FETCH r.diningTable " +
                            "JOIN FETCH o.employee " +
                            "ORDER BY o.orderDate DESC",
                    Order.class
            ).getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public boolean updateStatus(Long id, String status) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            Order order = session.find(Order.class, id);

            if (order == null) {
                tx.rollback();
                return false;
            }

            order.setStatus(status);
            tx.commit();
            return true;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Long id) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            Long itemCount = session.createQuery(
                    "SELECT COUNT(oi) FROM OrderItem oi " +
                            "WHERE oi.order.orderId = :id",
                    Long.class
            ).setParameter("id", id).getSingleResult();

            Long paymentCount = session.createQuery(
                    "SELECT COUNT(p) FROM Payment p " +
                            "WHERE p.order.orderId = :id",
                    Long.class
            ).setParameter("id", id).getSingleResult();

            if (itemCount > 0 || paymentCount > 0) {
                tx.rollback();
                return false;
            }

            Order order = session.find(Order.class, id);

            if (order != null) {
                session.remove(order);
            }

            tx.commit();
            return true;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }


    public BigDecimal calculateOrderTotal(Long orderId) {
        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createNativeQuery(
                            "SELECT ergasia.fn_calculate_order_total(:orderId)",
                            BigDecimal.class
                    )
                    .setParameter("orderId", orderId)
                    .getSingleResult();

        } catch (Exception e) {
            e.printStackTrace();
            return BigDecimal.ZERO;
        }
    }

    public List<Order> findByDateRange(
            LocalDateTime start, LocalDateTime end) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                            "SELECT o FROM Order o " +
                                    "JOIN FETCH o.reservation r " +
                                    "JOIN FETCH r.customer " +
                                    "JOIN FETCH r.diningTable " +
                                    "JOIN FETCH o.employee " +
                                    "WHERE o.orderDate BETWEEN :start AND :end " +
                                    "ORDER BY o.orderDate DESC",
                            Order.class
                    )
                    .setParameter("start", start)
                    .setParameter("end", end)
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }


}
