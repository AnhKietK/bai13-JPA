package murach.data;

import java.util.ArrayList;
import murach.business.User;

public class UserDB {
    public static int insert(User user) {
        DBUtil.getEmFactory().runInTransaction(em -> em.persist(user));
        return 1;
    }

    public static int update(User user) {
        return DBUtil.getEmFactory().callInTransaction(em -> em.createQuery(
                "update User u set u.firstName = :first, u.lastName = :last where u.email = :email")
                .setParameter("first", user.getFirstName())
                .setParameter("last", user.getLastName())
                .setParameter("email", user.getEmail())
                .executeUpdate());
    }

    public static int delete(User user) {
        return DBUtil.getEmFactory().callInTransaction(em -> em.createQuery(
                "delete from User u where u.email = :email")
                .setParameter("email", user.getEmail())
                .executeUpdate());
    }

    public static boolean emailExists(String email) {
        return selectUser(email) != null;
    }

    public static User selectUser(String email) {
        try (var em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("select u from User u where u.email = :email", User.class)
                    .setParameter("email", email)
                    .getSingleResultOrNull();
        }
    }

    public static ArrayList<User> selectUsers() {
        try (var em = DBUtil.getEmFactory().createEntityManager()) {
            return new ArrayList<>(em.createQuery(
                    "select u from User u order by u.userId", User.class).getResultList());
        }
    }
}
