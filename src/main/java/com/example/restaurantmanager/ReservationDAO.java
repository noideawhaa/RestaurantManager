package com.example.restaurantmanager;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.time.LocalDateTime;
public class ReservationDAO {

    public void save(Reservation reservation) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.persist(reservation);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }

    public Reservation findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(Reservation.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    public List<Reservation> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT r FROM Reservation r " +
                            "JOIN FETCH r.customer " +
                            "JOIN FETCH r.diningTable " +
                            "ORDER BY r.reservationDateTime",
                    Reservation.class
            ).getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }


    public void update(Reservation reservation) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AuditContext.setCurrentUser(session);
            session.merge(reservation);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }
    public boolean delete(Long id) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            AuditContext.setCurrentUser(session);

            Reservation reservation = session.find(Reservation.class, id);

            if (reservation == null) {
                tx.rollback();
                return false;
            }

            session.remove(reservation);

            tx.commit();
            return true;

        } catch (Exception e) {

            if (tx != null && tx.isActive()) {
                tx.rollback();
            }

            System.out.println("Σφάλμα κατά τη διαγραφή κράτησης:");
            e.printStackTrace();

            return false;
        }
    }




    public Reservation findLatestByTableId(Long tableId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT r FROM Reservation r " +
                                    "JOIN FETCH r.customer " +
                                    "JOIN FETCH r.diningTable " +
                                    "WHERE r.diningTable.tableId = :tableId " +
                                    "AND r.status NOT IN ('CANCELLED', 'NO_SHOW') " +
                                    "ORDER BY r.reservationDateTime DESC",
                            Reservation.class
                    )
                    .setParameter("tableId", tableId)
                    .setMaxResults(1)
                    .uniqueResult();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    public boolean isTableAvailable(
            Long tableId,
            LocalDateTime start,
            LocalDateTime end,
            Long excludeReservationId) {

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createNativeQuery(
                            "SELECT ergasia.fn_is_table_available(" +
                                    ":tableId, :startTime, :endTime, :excludeId)",
                            Boolean.class
                    )
                    .setParameter("tableId", tableId)
                    .setParameter("startTime", start)
                    .setParameter("endTime", end)
                    .setParameter("excludeId", excludeReservationId)
                    .getSingleResult();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void setSerializableIsolation(Session session) {
        session.doWork(connection -> {
            try (java.sql.Statement statement =
                         connection.createStatement()) {
                statement.execute(
                        "SET TRANSACTION ISOLATION LEVEL SERIALIZABLE"
                );
            }
        });
    }


    public boolean saveWithSerializable(Reservation reservation) {

        Transaction tx = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            // Πρέπει να είναι η πρώτη SQL εντολή της συναλλαγής.
            setSerializableIsolation(session);
            AuditContext.setCurrentUser(session);
            Long tableId = reservation.getDiningTable().getTableId();

            // Έλεγχος διαθεσιμότητας μέσα στην ίδια συναλλαγή.
            boolean available = session.createNativeQuery(
                            "SELECT ergasia.fn_is_table_available(" +
                                    ":tableId, :startTime, :endTime, :excludeId)",
                            Boolean.class
                    )
                    .setParameter("tableId", tableId)
                    .setParameter("startTime", reservation.getReservationDateTime())
                    .setParameter("endTime", reservation.getReservationEnd())
                    .setParameter("excludeId", (Long) null)
                    .getSingleResult();

            if (!available) {
                tx.rollback();
                return false;
            }

            reservation.setCustomer(
                    session.getReference(
                            Customer.class,
                            reservation.getCustomer().getCustomerId()
                    )
            );

            reservation.setDiningTable(
                    session.getReference(DiningTable.class, tableId)
            );

            session.persist(reservation);

            tx.commit();
            return true;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }

            e.printStackTrace();
            return false;
        }
    }



    public boolean updateWithSerializable(Reservation reservation) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            setSerializableIsolation(session);
            AuditContext.setCurrentUser(session);

            Long tableId = reservation.getDiningTable().getTableId();

            boolean available = session.createNativeQuery(
                            "SELECT ergasia.fn_is_table_available(" +
                                    ":tableId, :startTime, :endTime, :excludeId)",
                            Boolean.class
                    )
                    .setParameter("tableId", tableId)
                    .setParameter("startTime", reservation.getReservationDateTime())
                    .setParameter("endTime", reservation.getReservationEnd())
                    .setParameter("excludeId", reservation.getReservationId())
                    .getSingleResult();

            if (!available) {
                System.out.println("Το τραπέζι δεν είναι διαθέσιμο.");
                tx.rollback();
                return false;
            }
            System.out.println("UPDATE RESERVATION: MERGE");
            session.merge(reservation);

            tx.commit();
            return true;

        } catch (Exception e) {

            if (tx != null && tx.isActive()) {
                tx.rollback();
            }

            System.out.println("Σφάλμα κατά την ενημέρωση κράτησης:");
            e.printStackTrace();

            return false;
        }
    }



    public List<Reservation> searchByCustomerName(String name) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            String search = "%" + name.trim().toLowerCase() + "%";

            return session.createQuery(
                            "SELECT r FROM Reservation r " +
                                    "JOIN FETCH r.customer c " +
                                    "JOIN FETCH r.diningTable " +
                                    "WHERE lower(c.firstName) LIKE :search " +
                                    "OR lower(c.lastName) LIKE :search " +
                                    "OR lower(concat(concat(c.firstName, ' '), c.lastName)) LIKE :search " +
                                    "ORDER BY r.reservationDateTime",
                            Reservation.class
                    )
                    .setParameter("search", search)
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<DiningTable> findAvailableTables(
            LocalDateTime start, LocalDateTime end) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                            "SELECT t FROM DiningTable t " +
                                    "WHERE NOT EXISTS (" +
                                    "   SELECT r.reservationId FROM Reservation r " +
                                    "   WHERE r.diningTable = t " +
                                    "   AND r.status IN ('PENDING', 'CONFIRMED', 'SEATED') " +
                                    "   AND r.reservationDateTime < :end " +
                                    "   AND r.reservationEnd > :start" +
                                    ") " +
                                    "ORDER BY t.tableNumber",
                            DiningTable.class
                    )
                    .setParameter("start", start)
                    .setParameter("end", end)
                    .getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public boolean hasOrders(Long reservationId) {
        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            Long count = session.createQuery(
                            "SELECT COUNT(o) FROM Order o " +
                                    "WHERE o.reservation.reservationId = :reservationId",
                            Long.class
                    )
                    .setParameter("reservationId", reservationId)
                    .getSingleResult();

            return count > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }


}