package com.example.jpaexample;

import com.example.jpaexample.entity.Book;
import jakarta.persistence.*;


import java.util.List;

public class BookJpaExample {

    // EntityManagerFactory создает один раз для всего приложения
    private static EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("library-persistence-unit");

    // Сохранение книги через JPA
    public static void saveBook(Book book) {
        EntityManager em = emf.createEntityManager();   // Создаем менеджер
        EntityTransaction et = em.getTransaction();     // Получаем транзакцию

        try {
            et.begin();                 // Начинаем транзакцию
            em.persist(book);           // МАГИЯ!  JPA сгенерирует код для INSERT
            et.commit();                // Фиксируем изменения
        } catch (Exception e) {
            et.rollback();              // При ошибке откатываем изменения
            throw e;
        } finally {
            em.close();                 // Закрываем EntityManager
        }
    }

    // Получаем книгу по ID
    public static Book findBookById(Long id) {
        EntityManager em = emf.createEntityManager();

        try {
            // JPA сам сгенерирует SELECT и заполнит объект
            return em.find(Book.class, id);
        } finally {
            em.close();
        }
    }

    // Получаем книгу по названию
    public static Book findBookByTitle(String title) {

        try (EntityManager em = emf.createEntityManager()) {
            return em.find(Book.class, title);
        }
    }

    // update, delete написать самостоятельно в качестве ДЗ

    public static void updateBook(Book book) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction et = em.getTransaction();

        try{
            et.begin();
            em.merge(book);
            et.commit();
        } catch (Exception e) {
            et.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // Удаление delete
    public static void deleteBook(Long id) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            Book book = em.find(Book.class, id);
            if (book != null) {
                em.remove(book);
            }

            et.commit();
        } catch (Exception e) {
            et.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // Получение всех книг
    // будем использовать JPQL (похож на SQL)
    public static void findAllBooks() {

        try {
            EntityManager em = emf.createEntityManager();

            TypedQuery<Book> query = em.createQuery(
                    "SELECT b FROM Book b", // "SELECT b.title, b.author FROM books as b"
                    Book.class
            );

            List<Book> books = query.getResultList();

            for (Book book : books) {
                System.out.println(book);
            }
        } finally {
            emf.close();
        }
    }
}
