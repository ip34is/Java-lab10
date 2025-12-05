package org.example.cipher;

import java.io.*;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.util.logging.*;

public class CaesarCipher2_3tasks {
    private static final Logger logger = Logger.getLogger(CaesarCipher2_3tasks.class.getName());

    static {
        try {
            Logger.getLogger("").getHandlers()[0].setLevel(Level.OFF);

            logger.setLevel(Level.CONFIG);

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.WARNING);
            logger.addHandler(consoleHandler);

            FileHandler fileHandler = new FileHandler("cipher_app.log");
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.INFO);
            logger.addHandler(fileHandler);

            logger.config("Логгер успішно налаштовано.");
            // Оскільки рівень fileHandler INFO, а логера CONFIG,
            // це повідомлення не пройде.
            // треба змінити рівень логера на ALL, щоб продемонструвати.
            logger.setLevel(Level.ALL);
            fileHandler.setLevel(Level.CONFIG); // Тепер CONFIG пройде у файл

            logger.config("Логгер налаштовано (рівень CONFIG).");

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Не вдалося налаштувати FileHandler", e);
        }
    }

    public static void main(String[] args) {
        logger.info("Запуск програми 'Шифр Цезаря'");
        Scanner scanner = new Scanner(System.in);

        ResourceBundle messages = selectLanguage(scanner);
        boolean running = true;
        while (running) {
            System.out.println("\n--- " + messages.getString("menu.main") + " ---");
            System.out.println(messages.getString("menu.option1"));
            System.out.println(messages.getString("menu.option2"));
            System.out.println(messages.getString("menu.option3"));

            int choice = getUserChoice(scanner, messages);

            switch (choice) {
                case 1:
                    processFile(true, scanner, messages);
                    break;
                case 2:
                    processFile(false, scanner, messages);
                    break;
                case 3:
                    running = false;
                    break;
                default:
                    System.out.println(messages.getString("prompt.invalidChoice"));
                    logger.warning("Користувач ввів невірний пункт меню: " + choice);
            }
        }
        logger.info("Програма завершила роботу.");
        scanner.close();
    }

    private static ResourceBundle selectLanguage(Scanner scanner) {
        System.out.println("Select language / Оберіть мову / Seleccione idioma:");
        System.out.println("1 - English");
        System.out.println("2 - Українська");
        System.out.println("3 - Español");

        int choice = getUserChoice(scanner, null);
        Locale locale;
        switch (choice) {
            case 2:
                locale = new Locale("uk");
                logger.info("Обрана мова: Українська (uk)");
                break;
            case 3:
                locale = new Locale("es");
                logger.info("Обрана мова: Español (es)");
                break;
            default:
                locale = new Locale("en");
                logger.info("Обрана мова: English (en)");
                break;
        }

        return ResourceBundle.getBundle("location.messages", locale);
    }

    private static void processFile(boolean encrypt, Scanner scanner, ResourceBundle messages) {
        System.out.println(messages.getString("prompt.enterText"));
        String text = scanner.nextLine();

        System.out.println(messages.getString("prompt.enterKey"));
        char key = 'a';
        String keyInput = scanner.nextLine();
        if (keyInput.length() == 1) {
            key = keyInput.charAt(0);
        } else {
            logger.warning("Введено невірний ключ '" + keyInput + "', використано 'a' за замовчуванням.");
        }

        String fileName = encrypt ? "encrypted.txt" : "decrypted.txt";
        String action = encrypt ? messages.getString("action.encrypting") : messages.getString("action.decrypting");

        System.out.println(action);
        logger.info(action + " -> " + fileName + " з ключем: " + key);

        // Демонстрація логування рівня FINE (не має з'явитися ніде)
        logger.fine("Текст для обробки: " + text);

        try {
            if (encrypt) {
                try (Writer baseWriter = new FileWriter(fileName);
                     CaesarCipherWriter cipherWriter = new CaesarCipherWriter(baseWriter, key)) {
                    cipherWriter.write(text);
                }
            } else {
                try (Reader baseReader = new FileReader("encrypted.txt");
                     CaesarCipherReader cipherReader = new CaesarCipherReader(baseReader, key)) {

                    StringBuilder sb = new StringBuilder();
                    int c;
                    while ((c = cipherReader.read()) != -1) {
                        sb.append((char) c);
                    }
                    System.out.println(messages.getString("action.done") + " " + sb.toString());
                }
            }
            System.out.println(messages.getString("action.done"));

        } catch (FileNotFoundException e) {
            System.err.println(messages.getString("log.error.file"));
            logger.log(Level.SEVERE, "Не вдалося знайти файл", e); // Помилка в лог (консоль + файл)
        } catch (IOException e) {
            System.err.println(messages.getString("log.error.io"));
            logger.log(Level.SEVERE, "Помилка вводу-виводу", e);
        }
    }
    private static int getUserChoice(Scanner scanner, ResourceBundle messages) {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                if (messages != null) {
                    System.out.println(messages.getString("prompt.invalidChoice"));
                } else {
                    System.out.println("Invalid choice. Try again.");
                }
                logger.warning("Користувач ввів не-числове значення в меню.");
            }
        }
    }
}
