package org.example.task1;

import java.lang.reflect.Field;
import java.util.Scanner;

public class ReflectionStringModifier {

    public static void main(String[] args) {
        String literalString = "Це оригінальний рядок-літерал";
        String safeLiteralCopy = new String(literalString);

        Scanner scanner = new Scanner(System.in);
        System.out.println("Введіть рядок для зміни:");
        String consoleString = scanner.nextLine();

        System.out.println("Введіть НОВЕ значення:");
        String newValue = scanner.nextLine();
        scanner.close();

        System.out.println("\nЗміна рядка-літерала (копії)");
        System.out.println("До:    " + safeLiteralCopy);
        changeStringValue(safeLiteralCopy, newValue);
        System.out.println("Після: " + safeLiteralCopy);

        System.out.println("\nЗміна рядка з консолі");
        System.out.println("До:    " + consoleString);
        changeStringValue(consoleString, newValue);
        System.out.println("Після: " + consoleString);

        System.out.println("\nПеревірка оригінального літерала");
        System.out.println("Оригінал: " + literalString);
    }

    private static void changeStringValue(String target, String newValue) {
        try {
            Field valueField = String.class.getDeclaredField("value");
            Field coderField = String.class.getDeclaredField("coder");

            valueField.setAccessible(true);
            coderField.setAccessible(true);

            byte[] newValueBytes = newValue.getBytes();
            byte newCoder = (byte) coderField.get(newValue);

            valueField.set(target, newValueBytes);
            coderField.set(target, newCoder);

            System.out.println("[INFO] Успішно змінено (Java 9+).");

        } catch (NoSuchFieldException e) {
            System.err.println("[ERROR] Не вдалося знайти поле 'value' або 'coder'.");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("\n[ERROR] Помилка рефлексії! Java блокує доступ (InaccessibleObjectException).");
            System.err.println("Це очікувана поведінка в Java 9+.");
            System.err.println("!!! Щоб це спрацювало, додайте VM опцію: --add-opens java.base/java.lang=ALL-UNNAMED");
            e.printStackTrace();
        }
    }
}