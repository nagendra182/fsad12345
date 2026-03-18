package com.inventory.hql;

import com.inventory.entity.Product;
import com.inventory.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.List;

public class HQLDemo {

    public static void main(String[] args) {

        // Task 2: Load 8 sample products (run once)
        ProductDataLoader.loadSampleProducts();

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {
            System.out.println("========== HQL DEMO - SKILL 3 ==========\n");

            // Task 3: Sort by price
            sortByPriceAsc(session);
            sortByPriceDesc(session);

            // Task 4: Sort by quantity
            sortByQuantityDesc(session);

            // Task 5: Pagination
            getFirstThree(session);
            getNextThree(session);
            getPaginated(session, 1, 3);
            getPaginated(session, 2, 3);

            // Task 6: Aggregates
            countAllProducts(session);
            countInStock(session);
            countByDescription(session);
            findMinMaxPrice(session);

            // Task 7: GROUP BY
            groupByDescription(session);
            groupWithAggregation(session);

            // Task 8: Price range
            filterByPriceRange(session, 20.0, 100.0);

            // Task 9: LIKE
            findStartingWith(session, "D");
            findStartingWith(session, "M");
            findEndingWith(session, "p");
            findEndingWith(session, "set");
            findContaining(session, "Desk");
            findContaining(session, "oo");
            findByNameLength(session, 5);
            findByNameLength(session, 7);

        } finally {
            session.close();
            HibernateUtil.shutdown();
        }
    }

    // ---- Task 3a: Sort by price ASC ----
    static void sortByPriceAsc(Session session) {
        List<Product> list = session.createQuery(
            "FROM Product p ORDER BY p.price ASC", Product.class).list();
        System.out.println("=== Products Sorted by Price (Ascending) ===");
        list.forEach(p -> System.out.println(p.getName() + " - $" + p.getPrice()));
        System.out.println();
    }

    // ---- Task 3b: Sort by price DESC ----
    static void sortByPriceDesc(Session session) {
        List<Product> list = session.createQuery(
            "FROM Product p ORDER BY p.price DESC", Product.class).list();
        System.out.println("=== Products Sorted by Price (Descending) ===");
        list.forEach(p -> System.out.println(p.getName() + " - $" + p.getPrice()));
        System.out.println();
    }

    // ---- Task 4: Sort by quantity DESC ----
    static void sortByQuantityDesc(Session session) {
        List<Product> list = session.createQuery(
            "FROM Product p ORDER BY p.quantity DESC", Product.class).list();
        System.out.println("=== Products Sorted by Quantity (Highest First) ===");
        list.forEach(p -> System.out.println(p.getName() + " - Quantity: " + p.getQuantity()));
        System.out.println();
    }

    // ---- Task 5a: First 3 products ----
    static void getFirstThree(Session session) {
        Query<Product> q = session.createQuery("FROM Product p", Product.class);
        q.setFirstResult(0);
        q.setMaxResults(3);
        System.out.println("=== First 3 Products ===");
        q.list().forEach(p -> System.out.println(p.getName() + " - $" + p.getPrice()));
        System.out.println();
    }

    // ---- Task 5b: Next 3 products ----
    static void getNextThree(Session session) {
        Query<Product> q = session.createQuery("FROM Product p", Product.class);
        q.setFirstResult(3);
        q.setMaxResults(3);
        System.out.println("=== Next 3 Products (Records 4-6) ===");
        q.list().forEach(p -> System.out.println(p.getName() + " - $" + p.getPrice()));
        System.out.println();
    }

    // ---- Generic pagination ----
    static void getPaginated(Session session, int pageNumber, int pageSize) {
        Query<Product> q = session.createQuery("FROM Product p", Product.class);
        q.setFirstResult((pageNumber - 1) * pageSize);
        q.setMaxResults(pageSize);
        System.out.println("=== Paginated Results: Page " + pageNumber + " (size=" + pageSize + ") ===");
        q.list().forEach(p -> System.out.println(p.getName() + " - $" + p.getPrice()));
        System.out.println();
    }

    // ---- Task 6a: COUNT all ----
    static void countAllProducts(Session session) {
        Long count = session.createQuery(
            "SELECT COUNT(p) FROM Product p", Long.class).uniqueResult();
        System.out.println("=== Total Number of Products ===");
        System.out.println("Total Products: " + count);
        System.out.println();
    }

    // ---- Task 6b: COUNT where quantity > 0 ----
    static void countInStock(Session session) {
        Long count = session.createQuery(
            "SELECT COUNT(p) FROM Product p WHERE p.quantity > 0", Long.class).uniqueResult();
        System.out.println("=== Products in Stock (Quantity > 0) ===");
        System.out.println("Products in Stock: " + count);
        System.out.println();
    }

    // ---- Task 6c: COUNT grouped by description ----
    static void countByDescription(Session session) {
        List<Object[]> results = session.createQuery(
            "SELECT p.description, COUNT(p) FROM Product p GROUP BY p.description",
            Object[].class).list();
        System.out.println("=== Product Count by Category ===");
        results.forEach(r -> System.out.println(r[0] + ": " + r[1] + " products"));
        System.out.println();
    }

    // ---- Task 6d: MIN and MAX price ----
    static void findMinMaxPrice(Session session) {
        Object[] result = session.createQuery(
            "SELECT MIN(p.price), MAX(p.price) FROM Product p",
            Object[].class).uniqueResult();
        System.out.println("=== Min and Max Price ===");
        System.out.println("Minimum Price: $" + result[0]);
        System.out.println("Maximum Price: $" + result[1]);
        System.out.println();
    }

    // ---- Task 7: GROUP BY with details ----
    static void groupByDescription(Session session) {
        List<Object[]> results = session.createQuery(
            "SELECT p.description, p.name, p.price FROM Product p ORDER BY p.description",
            Object[].class).list();
        System.out.println("=== Products Listed by Category ===");
        results.forEach(r -> System.out.println("[" + r[0] + "] " + r[1] + " - $" + r[2]));
        System.out.println();
    }

    static void groupWithAggregation(Session session) {
        List<Object[]> results = session.createQuery(
            "SELECT p.description, COUNT(p), AVG(p.price), SUM(p.quantity) " +
            "FROM Product p GROUP BY p.description",
            Object[].class).list();
        System.out.println("=== Category Aggregation (Count, AvgPrice, TotalQty) ===");
        results.forEach(r ->
            System.out.printf("[%s]  count=%s  avgPrice=%.2f  totalQty=%s%n", r[0], r[1], r[2], r[3]));
        System.out.println();
    }

    // ---- Task 8: Price range filter ----
    static void filterByPriceRange(Session session, double min, double max) {
        Query<Product> q = session.createQuery(
            "FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice", Product.class);
        q.setParameter("minPrice", min);
        q.setParameter("maxPrice", max);
        System.out.println("=== Products Between $" + min + " and $" + max + " ===");
        q.list().forEach(p -> System.out.println(p.getName() + " - $" + p.getPrice()));
        System.out.println();
    }

    // ---- Task 9a: LIKE starts with ----
    static void findStartingWith(Session session, String prefix) {
        Query<Product> q = session.createQuery(
            "FROM Product p WHERE p.name LIKE :pattern", Product.class);
        q.setParameter("pattern", prefix + "%");
        System.out.println("=== Products Starting With '" + prefix + "' ===");
        q.list().forEach(p -> System.out.println(p.getName()));
        System.out.println();
    }

    // ---- Task 9b: LIKE ends with ----
    static void findEndingWith(Session session, String suffix) {
        Query<Product> q = session.createQuery(
            "FROM Product p WHERE p.name LIKE :pattern", Product.class);
        q.setParameter("pattern", "%" + suffix);
        System.out.println("=== Products Ending With '" + suffix + "' ===");
        q.list().forEach(p -> System.out.println(p.getName()));
        System.out.println();
    }

    // ---- Task 9c: LIKE contains ----
    static void findContaining(Session session, String substring) {
        Query<Product> q = session.createQuery(
            "FROM Product p WHERE p.name LIKE :pattern", Product.class);
        q.setParameter("pattern", "%" + substring + "%");
        System.out.println("=== Products Containing '" + substring + "' ===");
        q.list().forEach(p -> System.out.println(p.getName()));
        System.out.println();
    }

    // ---- Task 9d: Name length ----
    static void findByNameLength(Session session, int length) {
        Query<Product> q = session.createQuery(
            "FROM Product p WHERE LENGTH(p.name) = :length", Product.class);
        q.setParameter("length", length);
        System.out.println("=== Products With Name Length = " + length + " ===");
        q.list().forEach(p ->
            System.out.println(p.getName() + " (length=" + p.getName().length() + ")"));
        System.out.println();
    }
}
