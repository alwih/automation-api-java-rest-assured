package com.automation.api.db;

import com.automation.api.db.entity.CommentEntity;
import com.automation.api.db.entity.PostEntity;
import com.automation.api.db.entity.TodoEntity;
import com.automation.api.db.entity.UserEntity;
import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import net.thucydides.model.environment.SystemEnvironmentVariables;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.community.dialect.SQLiteDialect;

/**
 * Builds the Hibernate session factory for the local SQLite test database.
 * Hibernate creates the tables from the entities and loads db/seed.sql on the first use in a test run.
 */
public final class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {}

    public static synchronized SessionFactory sessionFactory() {
        if (sessionFactory == null) {
            sessionFactory = new Configuration()
                    .addAnnotatedClass(UserEntity.class)
                    .addAnnotatedClass(PostEntity.class)
                    .addAnnotatedClass(CommentEntity.class)
                    .addAnnotatedClass(TodoEntity.class)
                    .setProperty("hibernate.connection.driver_class", "org.sqlite.JDBC")
                    .setProperty("hibernate.connection.url", dbUrl())
                    .setProperty("hibernate.dialect", SQLiteDialect.class.getName())
                    .setProperty("hibernate.hbm2ddl.auto", "create")
                    .setProperty("jakarta.persistence.sql-load-script-source", "db/seed.sql")
                    .buildSessionFactory();
        }
        return sessionFactory;
    }

    /**
     * Deletes the rows of every entity and loads db/seed.sql again.
     * SQLite has no TRUNCATE, so SchemaManager.truncateMappedObjects() does not work here.
     * Synchronized like the other methods: a reset must not overlap a close or another reset.
     */
    public static synchronized void reset() {
        SessionFactory factory = sessionFactory();
        factory.inTransaction(session -> factory.getMetamodel()
                .getEntities()
                .forEach(entity -> session.createMutationQuery("delete from " + entity.getName())
                        .executeUpdate()));
        factory.getSchemaManager().populate();
    }

    public static synchronized void close() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }

    private static String dbUrl() {
        return EnvironmentSpecificConfiguration.from(SystemEnvironmentVariables.currentEnvironmentVariables())
                .getProperty("db.url");
    }
}
