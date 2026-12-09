package com.automation.api.db.repository;

import com.automation.api.db.HibernateUtil;

/** Read access to the rows of one entity. */
public abstract class EntityRepository<T> {

    private final Class<T> entityClass;

    protected EntityRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public T findById(int id) {
        return HibernateUtil.sessionFactory().fromSession(session -> session.find(entityClass, id));
    }

    public long count() {
        return HibernateUtil.sessionFactory().fromSession(session -> session
                .createSelectionQuery("select count(*) from " + entityClass.getSimpleName(), Long.class)
                .getSingleResult());
    }
}
