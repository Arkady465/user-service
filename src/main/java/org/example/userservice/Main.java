package org.example.userservice;

import org.example.userservice.dao.UserDAO;
import org.example.userservice.dao.impl.UserDAOImpl;
import org.example.userservice.entity.User;
import org.example.userservice.exception.DaoException;
import org.example.userservice.util.HibernateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private static final UserDAO userDAO = new UserDAOImpl();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        logger.info("Starting User Service application");
        try {
            while (true) {
                printMenu();
                String choice = scanner.nextLine();
                switch (choice) {
                    case "1":
                        createUser();
                        break;
                    case "2":
                        findUserById();
                        break;
                    case "3":
                        findAllUsers();
                        break;
                    case "4":
                        updateUser();
                        break;
                    case "5":
                        deleteUser();
                        break;
                    case "6":
                        logger.info("Exiting application");
                        HibernateUtil.shutdown();
                        scanner.close();
                        System.exit(0);
                    default:
                        System.out.println("Неверный ввод. Попробуйте снова.");
                }
            }
        } catch (DaoException e) {
            logger.error("DAO operation failed: {}", e.getMessage());
            System.err.println("Ошибка: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error", e);
            System.err.println("Непредвиденная ошибка: " + e.getMessage());
        } finally {
            HibernateUtil.shutdown();
            scanner.close();
        }
    }

    private static void printMenu() {
        System.out.println("\n=== USER MANAGEMENT ===");
        System.out.println("1. Создать пользователя");
        System.out.println("2. Найти пользователя по ID");
        System.out.println("3. Показать всех пользователей");
        System.out.println("4. Обновить пользователя");
        System.out.println("5. Удалить пользователя");
        System.out.println("6. Выход");
        System.out.print("Выберите действие: ");
    }

    private static void createUser() {
        try {
            System.out.print("Введите имя: ");
            String name = scanner.nextLine();
            System.out.print("Введите email: ");
            String email = scanner.nextLine();
            System.out.print("Введите возраст (или оставьте пустым): ");
            String ageStr = scanner.nextLine();
            Integer age = ageStr.isEmpty() ? null : Integer.parseInt(ageStr);

            User user = new User(name, email, age);
            userDAO.save(user);
            System.out.println("✅ Пользователь создан с ID: " + user.getId());
            logger.info("User created: {}", user);
        } catch (NumberFormatException e) {
            System.err.println("❌ Неверный формат возраста");
        } catch (DaoException e) {
            System.err.println("❌ " + e.getMessage());
        }
    }

    private static void findUserById() {
        System.out.print("Введите ID пользователя: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            Optional<User> userOpt = userDAO.findById(id);
            if (userOpt.isPresent()) {
                System.out.println(userOpt.get());
            } else {
                System.out.println("❌ Пользователь с ID " + id + " не найден");
            }
        } catch (NumberFormatException e) {
            System.err.println("❌ Некорректный ID");
        }
    }

    private static void findAllUsers() {
        List<User> users = userDAO.findAll();
        if (users.isEmpty()) {
            System.out.println("Список пользователей пуст");
        } else {
            System.out.println("=== Все пользователи ===");
            users.forEach(System.out::println);
        }
    }

    private static void updateUser() {
        try {
            System.out.print("Введите ID пользователя для обновления: ");
            Long id = Long.parseLong(scanner.nextLine());
            Optional<User> existingUserOpt = userDAO.findById(id);
            if (existingUserOpt.isEmpty()) {
                System.out.println("❌ Пользователь не найден");
                return;
            }
            User user = existingUserOpt.get();
            System.out.println("Текущие данные: " + user);

            System.out.print("Новое имя (Enter - оставить без изменений): ");
            String name = scanner.nextLine();
            if (!name.isEmpty()) user.setName(name);

            System.out.print("Новый email (Enter - без изменений): ");
            String email = scanner.nextLine();
            if (!email.isEmpty()) user.setEmail(email);

            System.out.print("Новый возраст (Enter - без изменений): ");
            String ageStr = scanner.nextLine();
            if (!ageStr.isEmpty()) {
                try {
                    user.setAge(Integer.parseInt(ageStr));
                } catch (NumberFormatException e) {
                    System.err.println("Неверный формат возраста, оставляем старое значение");
                }
            }

            userDAO.update(user);
            System.out.println("✅ Пользователь обновлен");
            logger.info("User updated: {}", user);
        } catch (NumberFormatException e) {
            System.err.println("❌ Некорректный ID");
        } catch (DaoException e) {
            System.err.println("❌ " + e.getMessage());
        }
    }

    private static void deleteUser() {
        System.out.print("Введите ID пользователя для удаления: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            userDAO.delete(id);
            System.out.println("✅ Пользователь удален (если существовал)");
            logger.info("User deleted with id: {}", id);
        } catch (NumberFormatException e) {
            System.err.println("❌ Некорректный ID");
        }
    }
}