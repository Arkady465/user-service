package org.example.userservice.dao.impl;

import jakarta.persistence.PersistenceException;
import org.example.userservice.dao.UserDAO;
import org.example.userservice.entity.User;
import org.example.userservice.exception.DaoException;
import org.example.userservice.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public class UserDAOImpl implements UserDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserDAOImpl.class);

    // Общий метод для операций, возвращающих результат (SELECT)
    private <R> R executeWithReturn(Function<Session, R> operation) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            R result = operation.apply(session);
            transaction.commit();
            return result;
        } catch (PersistenceException e) {
            logger.error("Database constraint violation or persistence error", e);
            throw new DaoException("Ошибка при выполнении запроса к БД (возможно, дубликат email)", e);
        } catch (Exception e) {
            logger.error("Transaction failed, rolling back", e);
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new DaoException("Ошибка при работе с БД", e);
        }
    }

    // Общий метод для операций без возврата (INSERT, UPDATE, DELETE)
    private void executeInTransaction(Consumer<Session> operation) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            operation.accept(session);
            transaction.commit();
        } catch (PersistenceException e) {
            logger.error("Database constraint violation or persistence error", e);
            throw new DaoException("Ошибка сохранения: email должен быть уникальным", e);
        } catch (Exception e) {
            logger.error("Transaction failed, rolling back", e);
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new DaoException("Ошибка при работе с БД", e);
        }
    }

    @Override
    public void save(User user) {
        logger.debug("Saving user: {}", user);
        executeInTransaction(session -> session.save(user));
    }

    @Override
    public Optional<User> findById(Long id) {
        logger.debug("Finding user by id: {}", id);
        return executeWithReturn(session ->
                Optional.ofNullable(session.get(User.class, id))
        );
    }

    @Override
    public List<User> findAll() {
        logger.debug("Finding all users");
        return executeWithReturn(session ->
                session.createQuery("SELECT u FROM User u ORDER BY u.id", User.class).list()
        );
    }

    @Override
    public void update(User user) {
        logger.debug("Updating user: {}", user);
        executeInTransaction(session -> session.update(user));
    }

    @Override
    public void delete(Long id) {
        logger.debug("Deleting user with id: {}", id);
        executeInTransaction(session -> {
            User user = session.get(User.class, id);
            if (user != null) {
                session.delete(user);
            } else {
                logger.warn("User with id {} not found for deletion", id);
            }
        });
    }
}