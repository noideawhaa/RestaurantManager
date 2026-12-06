
package com.example.restaurantmanager;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;

public class OrderItemDAO {

    public void save(OrderItem orderItem) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.persist(orderItem);
            tx.commit();

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }

    public OrderItem findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(OrderItem.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<OrderItem> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT oi FROM OrderItem oi JOIN FETCH oi.menuItem",
                    OrderItem.class
            ).getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<OrderItem> findByOrderId(Long orderId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT oi FROM OrderItem oi " +
                                    "JOIN FETCH oi.menuItem " +
                                    "WHERE oi.order.orderId = :orderId " +
                                    "ORDER BY oi.orderItemId",
                            OrderItem.class
                    ).setParameter("orderId", orderId)
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<OrderItem> findByReservationId(Long reservationId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT oi FROM OrderItem oi " +
                                    "JOIN FETCH oi.order o " +
                                    "JOIN FETCH o.reservation r " +
                                    "JOIN FETCH oi.menuItem " +
                                    "WHERE r.reservationId = :reservationId " +
                                    "ORDER BY o.orderDate, oi.orderItemId",
                            OrderItem.class
                    ).setParameter("reservationId", reservationId)
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public boolean addItem(Long orderId, Long itemId, int quantity) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            Order order = session.find(Order.class, orderId);
            MenuItem menuItem = session.find(MenuItem.class, itemId);

            if (order == null || menuItem == null ||
                    !"OPEN".equals(order.getStatus()) ||
                    !Boolean.TRUE.equals(menuItem.getAvailable()) ||
                    quantity <= 0 || hasPayment(session, orderId)) {
                tx.rollback();
                return false;
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(menuItem.getPrice());

            session.persist(orderItem);
            session.flush();

            updateOrderTotal(session, order);

            tx.commit();
            return true;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteItem(Long orderItemId) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            OrderItem orderItem = session.find(OrderItem.class, orderItemId);

            if (orderItem == null) {
                tx.rollback();
                return false;
            }

            Order order = orderItem.getOrder();

            if (!"OPEN".equals(order.getStatus()) ||
                    hasPayment(session, order.getOrderId())) {
                tx.rollback();
                return false;
            }

            session.remove(orderItem);
            session.flush();

            updateOrderTotal(session, order);

            tx.commit();
            return true;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    private boolean hasPayment(Session session, Long orderId) {
        Long count = session.createQuery(
                        "SELECT COUNT(p) FROM Payment p WHERE p.order.orderId = :orderId",
                        Long.class
                ).setParameter("orderId", orderId)
                .getSingleResult();

        return count > 0;
    }


    private void updateOrderTotal(Session session, Order order) {

        BigDecimal total = session.createNativeQuery(
                        "SELECT ergasia.fn_calculate_order_total(:orderId)",
                        BigDecimal.class
                )
                .setParameter("orderId", order.getOrderId())
                .getSingleResult();

        order.setTotalAmount(
                total != null ? total : BigDecimal.ZERO
        );
    }


    public void update(OrderItem orderItem) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.merge(orderItem);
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
            OrderItem orderItem = session.find(OrderItem.class, id);
            if (orderItem != null) session.remove(orderItem);

            tx.commit();

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }
}
