package com.inventory.hql;

import com.inventory.entity.Product;
import com.inventory.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class ProductDataLoader {

    public static void loadSampleProducts() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        // Electronics
        session.persist(new Product("Laptop",     899.99, 15, "Electronics"));
        session.persist(new Product("Monitor",    299.99, 20, "Electronics"));
        session.persist(new Product("Keyboard",    45.00, 30, "Electronics"));
        session.persist(new Product("Mouse",       25.50, 50, "Electronics"));
        // Furniture
        session.persist(new Product("Desk Chair", 150.00,  0, "Furniture"));
        session.persist(new Product("Desk Lamp",   35.75, 25, "Furniture"));
        // Stationery
        session.persist(new Product("Pen Set",     12.50, 75, "Stationery"));
        session.persist(new Product("Notebook",     5.99,100, "Stationery"));

        tx.commit();
        session.close();
        System.out.println("8 sample products loaded successfully.\n");
    }
}
