package com.klu.hqloperations;



import java.util.*;
import org.hibernate.*;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;
public class Controller {

    static SessionFactory sf = new Configuration()
            .configure("hibernate.cfg.xml")
            .addAnnotatedClass(Product.class)
            .buildSessionFactory();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n--- SKILL 3 MENU ---");
            System.out.println("1. Insert 5 Products");
            System.out.println("2. Sort Price ASC");
            System.out.println("3. Sort Price DESC");
            System.out.println("4. Sort Quantity DESC");
            System.out.println("5. First 3 Products");
            System.out.println("6. Next 3 Products");
            System.out.println("7. Count Total");
            System.out.println("8. Count Quantity > 0");
            System.out.println("9. Count Group By Description");
            System.out.println("10. Min & Max Price");
            System.out.println("11. Price Range Filter");
            System.out.println("12. LIKE Operations");
            System.out.println("0. Exit");

            int ch = sc.nextInt();

            switch (ch) {

                case 1: insertProducts(); break;
                case 2: sortPriceAsc(); break;
                case 3: sortPriceDesc(); break;
                case 4: sortQuantityDesc(); break;
                case 5: pagination(0); break;
                case 6: pagination(3); break;
                case 7: countTotal(); break;
                case 8: countAvailable(); break;
                case 9: groupByDescription(); break;
                case 10: minMaxPrice(); break;
                case 11: priceRange(); break;
                case 12: likeMenu(); break;
                case 0: sf.close(); System.exit(0);
                default: System.out.println("Invalid Choice");
            }
        }
    }

    public static void insertProducts() {
        Session s = sf.openSession();
        Transaction t = s.beginTransaction();

        s.save(new Product("Laptop", "Electronics", 50000, 5));
        s.save(new Product("Mouse", "Electronics", 500, 40));
        s.save(new Product("Chair", "Furniture", 3500, 10));
        s.save(new Product("Table", "Furniture", 7000, 3));
        s.save(new Product("Pen", "Stationery", 20, 100));

        t.commit();
        s.close();
        System.out.println("Products Inserted Successfully");
    }

    public static void sortPriceAsc() {
        Session s = sf.openSession();
        s.createQuery("FROM Product ORDER BY price ASC", Product.class)
                .list().forEach(System.out::println);
        s.close();
    }

    public static void sortPriceDesc() {
        Session s = sf.openSession();
        s.createQuery("FROM Product ORDER BY price DESC", Product.class)
                .list().forEach(System.out::println);
        s.close();
    }

    public static void sortQuantityDesc() {
        Session s = sf.openSession();
        s.createQuery("FROM Product ORDER BY quantity DESC", Product.class)
                .list().forEach(System.out::println);
        s.close();
    }

    public static void pagination(int start) {
        Session s = sf.openSession();
        Query<Product> q = s.createQuery("FROM Product", Product.class);
        q.setFirstResult(start);
        q.setMaxResults(3);
        q.list().forEach(System.out::println);
        s.close();
    }

    public static void countTotal() {
        Session s = sf.openSession();
        Long count = (Long) s.createQuery("SELECT COUNT(*) FROM Product")
                .uniqueResult();
        System.out.println("Total Products: " + count);
        s.close();
    }

    public static void countAvailable() {
        Session s = sf.openSession();
        Long count = (Long) s.createQuery(
                "SELECT COUNT(*) FROM Product WHERE quantity > 0")
                .uniqueResult();
        System.out.println("Available Products: " + count);
        s.close();
    }

    public static void groupByDescription() {
        Session s = sf.openSession();
        List<Object[]> list = s.createQuery(
                "SELECT description, COUNT(*) FROM Product GROUP BY description")
                .list();
        list.forEach(obj ->
                System.out.println(obj[0] + " -> " + obj[1]));
        s.close();
    }

    public static void minMaxPrice() {
        Session s = sf.openSession();
        Object[] result = (Object[]) s.createQuery(
                "SELECT MIN(price), MAX(price) FROM Product")
                .uniqueResult();
        System.out.println("Min Price: " + result[0]);
        System.out.println("Max Price: " + result[1]);
        s.close();
    }

    public static void priceRange() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Min Price: ");
        double min = sc.nextDouble();
        System.out.print("Enter Max Price: ");
        double max = sc.nextDouble();

        Session s = sf.openSession();
        Query<Product> q = s.createQuery(
                "FROM Product WHERE price BETWEEN :min AND :max",
                Product.class);
        q.setParameter("min", min);
        q.setParameter("max", max);
        q.list().forEach(System.out::println);
        s.close();
    }

    public static void likeMenu() {
        Scanner sc = new Scanner(System.in);
        System.out.println("1. Starts With");
        System.out.println("2. Ends With");
        System.out.println("3. Contains");
        System.out.println("4. Exact Length");

        int ch = sc.nextInt();

        Session s = sf.openSession();

        switch (ch) {

            case 1:
                System.out.print("Letter: ");
                String start = sc.next();
                s.createQuery("FROM Product WHERE name LIKE :v", Product.class)
                        .setParameter("v", start + "%")
                        .list().forEach(System.out::println);
                break;

            case 2:
                System.out.print("Letter: ");
                String end = sc.next();
                s.createQuery("FROM Product WHERE name LIKE :v", Product.class)
                        .setParameter("v", "%" + end)
                        .list().forEach(System.out::println);
                break;

            case 3:
                System.out.print("Pattern: ");
                String contain = sc.next();
                s.createQuery("FROM Product WHERE name LIKE :v", Product.class)
                        .setParameter("v", "%" + contain + "%")
                        .list().forEach(System.out::println);
                break;

            case 4:
                System.out.print("Length: ");
                int len = sc.nextInt();
                s.createQuery("FROM Product WHERE LENGTH(name)=:l", Product.class)
                        .setParameter("l", len)
                        .list().forEach(System.out::println);
                break;
        }

        s.close();
    }
}