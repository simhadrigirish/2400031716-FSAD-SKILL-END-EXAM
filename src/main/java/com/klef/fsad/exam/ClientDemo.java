package com.klef.fsad.exam;

import org.hibernate.*;
import org.hibernate.cfg.Configuration;

import java.util.*;

public class ClientDemo {

    public static void main(String[] args) {

        SessionFactory sf = new Configuration().configure().buildSessionFactory();
        Session session = sf.openSession();

        try {

            // ------------------ OPTIONAL: CLEAR OLD DATA ------------------
            session.beginTransaction();
            session.createQuery("delete from Booking").executeUpdate();
            session.getTransaction().commit();

            // ------------------ INSERT ------------------
            Transaction tx = session.beginTransaction();

            Booking b1 = new Booking();
            b1.setName("Girish");
            b1.setDate(new Date());
            b1.setStatus("Confirmed");
            b1.setAmount(5000);

            Booking b2 = new Booking();
            b2.setName("Ravi");
            b2.setDate(new Date());
            b2.setStatus("Pending");
            b2.setAmount(3000);

            session.save(b1);
            session.save(b2);

            tx.commit();

            // ------------------ SELECT ALL ------------------
            Query<Booking> query = session.createQuery("from Booking", Booking.class);
            List<Booking> list = query.getResultList();

            System.out.println("\n--- All Bookings ---");
            for (Booking b : list) {
                System.out.println(b.getId() + " " + b.getName() + " " + b.getStatus() + " " + b.getAmount());
            }

            // ------------------ WHERE + POSITIONAL PARAMETER ------------------
            Query<Booking> query2 = session.createQuery(
                    "from Booking where status = ?1", Booking.class
            );
            query2.setParameter(1, "Confirmed");

            List<Booking> filteredList = query2.getResultList();

            System.out.println("\n--- Filtered Bookings (Confirmed) ---");
            for (Booking b : filteredList) {
                System.out.println(b.getId() + " " + b.getName() + " " + b.getStatus());
            }

            // ------------------ UPDATE ------------------
            Transaction tx2 = session.beginTransaction();

            Query updateQuery = session.createQuery(
                    "update Booking set amount = amount + 1000 where name = ?1"
            );
            updateQuery.setParameter(1, "Girish");

            int rowsUpdated = updateQuery.executeUpdate();
            System.out.println("\nRows Updated: " + rowsUpdated);

            tx2.commit();

            // ------------------ DELETE ------------------
            Transaction tx3 = session.beginTransaction();

            Query deleteQuery = session.createQuery(
                    "delete from Booking where status = ?1"
            );
            deleteQuery.setParameter(1, "Pending");

            int rowsDeleted = deleteQuery.executeUpdate();
            System.out.println("Rows Deleted: " + rowsDeleted);

            tx3.commit();

            // ------------------ FINAL SELECT ------------------
            Query<Booking> finalQuery = session.createQuery("from Booking", Booking.class);
            List<Booking> finalList = finalQuery.getResultList();

            System.out.println("\n--- Final Data ---");
            for (Booking b : finalList) {
                System.out.println(b.getId() + " " + b.getName() + " " + b.getStatus() + " " + b.getAmount());
            }

        } finally {
            session.close();
            sf.close();
        }
    }
}