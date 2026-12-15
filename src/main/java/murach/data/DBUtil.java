package murach.data;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.math.BigDecimal;
import java.net.URI;
import java.util.Map;
import murach.business.Product;
import murach.business.User;

@WebListener
public class DBUtil implements ServletContextListener {
    private static EntityManagerFactory factory;

    public static synchronized EntityManagerFactory getEmFactory() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory("MyPU", settings(System.getenv()));
        }
        return factory;
    }

    static Map<String, String> settings(Map<String, String> env) {
        String url = env.getOrDefault("DB_URL", "").trim();
        String user = env.getOrDefault("DB_USER", "");
        String password = env.getOrDefault("DB_PASSWORD", "");
        if (url.isEmpty()) {
            String renderUrl = env.getOrDefault("DATABASE_URL", "").trim();
            if (renderUrl.isEmpty()) {
                return Map.of();
            }
            URI uri = URI.create(renderUrl);
            String[] credentials = (uri.getUserInfo() == null ? "" : uri.getUserInfo()).split(":", 2);
            user = credentials[0];
            password = credentials.length > 1 ? credentials[1] : "";
            url = "jdbc:postgresql://" + uri.getHost()
                    + (uri.getPort() < 0 ? "" : ":" + uri.getPort()) + uri.getRawPath()
                    + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
        }
        return Map.of("jakarta.persistence.jdbc.url", url,
                "jakarta.persistence.jdbc.user", user,
                "jakarta.persistence.jdbc.password", password);
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        var emf = getEmFactory();
        String url = (String) emf.getProperties().get("jakarta.persistence.jdbc.url");
        event.getServletContext().setAttribute("userTable",
                url.startsWith("jdbc:postgresql:") ? "\"User\"" : "User");
        seed(emf);
    }

    static void seed(EntityManagerFactory emf) {
        emf.runInTransaction(em -> {
            if (em.createQuery("select count(u) from User u", Long.class).getSingleResult() == 0) {
                em.persist(new User("John", "Smith", "jsmith@gmail.com"));
                em.persist(new User("Andrea", "Steelman", "andi@murach.com"));
                em.persist(new User("Joel", "Murach", "joelmurach@yahoo.com"));
            }
            if (em.createQuery("select count(p) from Product p", Long.class).getSingleResult() == 0) {
                em.persist(new Product("8601", "86 (the band) - True Life Songs and Pictures", new BigDecimal("14.95")));
                em.persist(new Product("pf01", "Paddlefoot - The First CD", new BigDecimal("12.95")));
                em.persist(new Product("pf02", "Paddlefoot - The Second CD", new BigDecimal("14.95")));
                em.persist(new Product("jr01", "Joe Rut - Genuine Wood Grained Finish", new BigDecimal("14.95")));
            }
        });
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        close();
    }

    static synchronized void close() {
        if (factory != null) {
            factory.close();
            factory = null;
        }
    }
}
