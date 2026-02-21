package klhlab3.lab3hibirnate;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

public class App 
{
    public static void main(String[] args)
    {
        // 1. Create SessionFactory
        SessionFactory factory = new Configuration()
                .configure()
                .addAnnotatedClass(product.class)   // ✅ lowercase
                .buildSessionFactory();

        // 2. Open Session and Insert Data
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        session.persist(new product("Pen","Stationery",10,50));
        session.persist(new product("Pencil","Stationery",5,30));
        session.persist(new product("Mouse","Electronics",500,10));
        session.persist(new product("Keyboard","Electronics",700,5));
        session.persist(new product("Bag","Accessories",1200,15));
        session.persist(new product("Bottle","Accessories",300,0));

        tx.commit();
        session.close();

        // ================= HQL OPERATIONS =================

        Session session2 = factory.openSession();

        // 3a. Sort by price ASC
        List<product> list1 = session2
                .createQuery("FROM product ORDER BY price ASC", product.class)
                .list();
        System.out.println("\nPrice Ascending:");
        list1.forEach(p -> System.out.println(p.getName()+" "+p.getPrice()));

        // 3b. Sort by price DESC
        List<product> list2 = session2
                .createQuery("FROM product ORDER BY price DESC", product.class)
                .list();
        System.out.println("\nPrice Descending:");
        list2.forEach(p -> System.out.println(p.getName()+" "+p.getPrice()));

        // 4. Sort by quantity (highest first)
        List<product> list3 = session2
                .createQuery("FROM product ORDER BY quantity DESC", product.class)
                .list();

        // 5a. Pagination (First 3 products)
        Query<product> q1 =
                session2.createQuery("FROM product p ORDER BY p.id", product.class);
        q1.setFirstResult(0);
        q1.setMaxResults(3);

        // 5b. Next 3 products
        Query<product> q2 =
                session2.createQuery("FROM product p ORDER BY p.id", product.class);
        q2.setFirstResult(3);
        q2.setMaxResults(3);

        // 6. Aggregate functions
        Long totalCount = session2
                .createQuery("SELECT COUNT(p) FROM product p", Long.class)
                .uniqueResult();
        System.out.println("\nTotal Products: " + totalCount);

        Long availableProducts = session2
                .createQuery("SELECT COUNT(p) FROM product p WHERE p.quantity > 0", Long.class)
                .uniqueResult();
        System.out.println("Products with quantity > 0: " + availableProducts);

        List<Object[]> groupCount = session2
                .createQuery(
                    "SELECT p.description, COUNT(p) FROM product p GROUP BY p.description",
                    Object[].class)
                .list();

        System.out.println("\nProduct count grouped by description:");
        for (Object[] row : groupCount) {
            System.out.println("Description: " + row[0] + ", Count: " + row[1]);
        }

        Object[] minMaxPrice = session2
                .createQuery(
                    "SELECT MIN(p.price), MAX(p.price) FROM product p",
                    Object[].class)
                .uniqueResult();

        System.out.println("Minimum Price: " + minMaxPrice[0]);
        System.out.println("Maximum Price: " + minMaxPrice[1]);

        // 8. Products with price > 500
        List<product> costlyProducts = session2
                .createQuery("FROM product p WHERE p.price > 500", product.class)
                .list();

        System.out.println("\nProducts with price > 500:");
        costlyProducts.forEach(p ->
                System.out.println(p.getName() + " " + p.getPrice()));

        // 9a. Names starting with B
        List<product> startWith = session2
                .createQuery("FROM product p WHERE p.name LIKE 'B%'", product.class)
                .list();

        System.out.println("\nProducts starting with 'B':");
        startWith.forEach(p -> System.out.println(p.getName()));

        // 9b. Names containing 'o'
        List<product> containsPattern = session2
                .createQuery("FROM product p WHERE p.name LIKE '%o%'", product.class)
                .list();

        System.out.println("\nProducts containing 'o':");
        containsPattern.forEach(p -> System.out.println(p.getName()));

        // 9c. Names with length = 3
        List<product> exactLength = session2
                .createQuery("FROM product p WHERE LENGTH(p.name) = 3", product.class)
                .list();

        System.out.println("\nProducts with name length = 3:");
        exactLength.forEach(p -> System.out.println(p.getName()));

        session2.close();
        factory.close();
    }
}
