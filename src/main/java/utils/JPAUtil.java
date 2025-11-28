package utils;

import jakarta.persistence.EntityManagerFactory;  // MUDOU AQUI!
import jakarta.persistence.Persistence;           // MUDOU AQUI!

public class JPAUtil {
    private static final String PERSISTENCE_UNIT_NAME = "sistema_academico";
    private static EntityManagerFactory factory;

    public static EntityManagerFactory getEntityManagerFactory() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        }
        return factory;
    }

    public static void close() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
//.