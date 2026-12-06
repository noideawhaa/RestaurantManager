
package com.example.restaurantmanager;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;

public class PaymentDAO {

    public boolean saveValidated(Payment payment) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            if (!isValidPayment(payment)) {
                tx.rollback();
                return false;
            }

            Long orderId = payment.getOrder().getOrderId();
            Order order = session.find(Order.class, orderId);

            if (order == null || order.getTotalAmount() == null) {
                tx.rollback();
                return false;
            }

            BigDecimal paid = getCompletedAmount(session, orderId, null);
            BigDecimal remaining = order.getTotalAmount().subtract(paid);

            if (payment.getAmount().compareTo(remaining) > 0) {
                tx.rollback();
                return false;
            }

            payment.setOrder(order);
            session.persist(payment);

            tx.commit();
            return true;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateValidated(Payment payment) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            if (!isValidPayment(payment) || payment.getPaymentId() == null) {
                tx.rollback();
                return false;
            }

            Payment existing = session.find(Payment.class, payment.getPaymentId());

            if (existing == null) {
                tx.rollback();
                return false;
            }

            Long orderId = existing.getOrder().getOrderId();
            Order order = session.find(Order.class, orderId);

            if (order == null || order.getTotalAmount() == null) {
                tx.rollback();
                return false;
            }

            BigDecimal paid = getCompletedAmount(
                    session, orderId, existing.getPaymentId()
            );

            BigDecimal remaining = order.getTotalAmount().subtract(paid);

            if (payment.getAmount().compareTo(remaining) > 0) {
                tx.rollback();
                return false;
            }

            existing.setAmount(payment.getAmount());
            existing.setPaymentMethod(payment.getPaymentMethod());
            existing.setStatus(payment.getStatus());

            tx.commit();
            return true;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    private boolean isValidPayment(Payment payment) {
        return payment != null
                && payment.getOrder() != null
                && payment.getOrder().getOrderId() != null
                && payment.getAmount() != null
                && payment.getAmount().compareTo(BigDecimal.ZERO) > 0
                && ("CASH".equals(payment.getPaymentMethod())
                || "CARD".equals(payment.getPaymentMethod()))
                && ("PENDING".equals(payment.getStatus())
                || "COMPLETED".equals(payment.getStatus()));
    }

    private BigDecimal getCompletedAmount(
            Session session, Long orderId, Long excludedPaymentId) {

        BigDecimal result;

        if (excludedPaymentId == null) {
            result = session.createQuery(
                            "SELECT SUM(p.amount) FROM Payment p " +
                                    "WHERE p.order.orderId = :orderId " +
                                    "AND p.status = 'COMPLETED'",
                            BigDecimal.class
                    ).setParameter("orderId", orderId)
                    .getSingleResult();

        } else {
            result = session.createQuery(
                            "SELECT SUM(p.amount) FROM Payment p " +
                                    "WHERE p.order.orderId = :orderId " +
                                    "AND p.status = 'COMPLETED' " +
                                    "AND p.paymentId <> :paymentId",
                            BigDecimal.class
                    ).setParameter("orderId", orderId)
                    .setParameter("paymentId", excludedPaymentId)
                    .getSingleResult();
        }

        return result != null ? result : BigDecimal.ZERO;
    }

    public void save(Payment payment) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.persist(payment);
            tx.commit();

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }

    public Payment findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(Payment.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Payment> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT p FROM Payment p " +
                            "JOIN FETCH p.order " +
                            "ORDER BY p.paymentDate DESC",
                    Payment.class
            ).getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public void update(Payment payment) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.merge(payment);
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
            Payment payment = session.find(Payment.class, id);
            if (payment != null) session.remove(payment);

            tx.commit();

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }

    public List<Object[]> findRevenueByMethod(String method) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT p.paymentMethod, SUM(p.amount) " +
                                    "FROM Payment p " +
                                    "WHERE p.status = 'COMPLETED' " +
                                    "AND (:method = 'ALL' OR p.paymentMethod = :method) " +
                                    "GROUP BY p.paymentMethod " +
                                    "ORDER BY p.paymentMethod",
                            Object[].class
                    ).setParameter("method", method)
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Payment> findByReservationId(Long reservationId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT p FROM Payment p " +
                                    "JOIN FETCH p.order o " +
                                    "JOIN FETCH o.reservation r " +
                                    "WHERE r.reservationId = :reservationId " +
                                    "ORDER BY p.paymentDate DESC",
                            Payment.class
                    ).setParameter("reservationId", reservationId)
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}
