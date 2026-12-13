package com.automation.api.db.repository;

import com.automation.api.db.HibernateUtil;

/** Read and write access to the rows of one entity. */
public abstract class EntityRepository<T> {

    private final Class<T> entityClass;

    protected EntityRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public T findById(int id) {
        return HibernateUtil.sessionFactory().fromSession(session -> session.find(entityClass, id));
    }

    /** Inserts the row, or updates it when a row with the same id exists. */
    public T save(T entity) {
        return HibernateUtil.sessionFactory().fromTransaction(session -> session.merge(entity));
    }

    public void deleteById(int id) {
        HibernateUtil.sessionFactory().inTransaction(session -> {
            T entity = session.find(entityClass, id);
            if (entity != null) {
                session.remove(entity);
            }
        });
    }

    public long count() {
        return HibernateUtil.sessionFactory()
                .fromSession(session -> session.createSelectionQuery(
                                "select count(*) from " + entityClass.getSimpleName(), Long.class)
                        .getSingleResult());
    }
}
