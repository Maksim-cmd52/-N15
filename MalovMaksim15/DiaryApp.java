import java.io.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class DiaryApp {
    private static final int MAX_ENTRIES = 100;
    private static String[] entryTexts = new String[MAX_ENTRIES];
    private static long[] entryTimestamps = new long[MAX_ENTRIES];
    private static int entryCount = 0;
    private static String currentDisplayPattern = "yyyy-MM-dd HH:mm:ss";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("--- Щоденник ---");
        
        initDiary(scanner);

        while (true) {
            printMenu();
            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        addEntry(scanner);
                        break;
                    case "2":
                        viewEntries();
                        break;
                    case "3":
                        changeDateTimeFormat(scanner);
                        break;
                    case "4":
                        exitAndSave(scanner);
                        return;
                    default:
                        System.out.println("Помилка: Невірний вибір.");
                }
            } catch (Exception e) {
                System.out.println("Сталася помилка: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- МЕНЮ ---");
        System.out.println("1 - Додати новий запис");
        System.out.println("2 - Переглянути всі записи");
        System.out.println("3 - Змінити формат відображення дати/часу");
        System.out.println("4 - Вихід");
        System.out.print("Оберіть дію: ");
    }

    public static void initDiary(Scanner sc) {
        System.out.println("1 - Створити новий щоденник");
        System.out.println("2 - Відновити існуючий щоденник з файлу");
        System.out.print("Ваш вибір: ");
        String choice = sc.nextLine();

        if (choice.equals("2")) {
            System.out.print("Введіть шлях до файлу: ");
            String filePath = sc.nextLine();
            loadFromFile(filePath);
        } else {
            System.out.println("Створено новий порожній щоденник.");
        }
    }

    public static void addEntry(Scanner sc) {
        if (entryCount >= MAX_ENTRIES) {
            System.out.println("Помилка: Щоденник заповнений.");
            return;
        }

        System.out.println("Введіть дату та час у форматі 'yyyy-MM-dd HH:mm' (або Enter для поточного часу):");
        String dateInput = sc.nextLine();
        
        LocalDateTime dateTime;
        if (dateInput.trim().isEmpty()) {
            dateTime = LocalDateTime.now();
        } else {
            try {
                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                dateTime = LocalDateTime.parse(dateInput, inputFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("Помилка: Невірний формат дати.");
                return;
            }
        }

        System.out.print("Введіть текст запису: ");
        String text = sc.nextLine();

        entryTimestamps[entryCount] = dateTime.toEpochSecond(ZoneOffset.UTC);
        entryTexts[entryCount] = text;
        entryCount++;

        System.out.println("Запис успішно додано!");
    }

    public static void viewEntries() {
        if (entryCount == 0) {
            System.out.println("Щоденник порожній.");
            return;
        }

        System.out.println("\n=== ЗАПИСИ ЩОДЕННИКА ===");
        try {
            DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern(currentDisplayPattern);
            for (int i = 0; i < entryCount; i++) {
                LocalDateTime dateTime = LocalDateTime.ofEpochSecond(entryTimestamps[i], 0, ZoneOffset.UTC);
                System.out.println("[" + dateTime.format(displayFormatter) + "]");
                System.out.println(entryTexts[i]);
                System.out.println();
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка формату. Скидання до стандартного.");
            currentDisplayPattern = "yyyy-MM-dd HH:mm:ss";
        }
    }

    public static void changeDateTimeFormat(Scanner sc) {
        System.out.println("Оберіть формат дати:");
        System.out.println("1 - Стандартний (yyyy-MM-dd HH:mm:ss)");
        System.out.println("2 - Тільки дата (dd/MM/yyyy)");
        System.out.println("3 - Європейський короткий (dd.MM.yy HH:mm)");
        System.out.println("4 - Ввести свій власний паттерн");
        System.out.print("Ваш вибір: ");
        
        String choice = sc.nextLine();
        switch (choice) {
            case "1":
                currentDisplayPattern = "yyyy-MM-dd HH:mm:ss";
                break;
            case "2":
                currentDisplayPattern = "dd/MM/yyyy";
                break;
            case "3":
                currentDisplayPattern = "dd.MM.yy HH:mm";
                break;
            case "4":
                System.out.print("Введіть ваш патерн: ");
                String customPattern = sc.nextLine();
                try {
                    DateTimeFormatter.ofPattern(customPattern);
                    currentDisplayPattern = customPattern;
                    System.out.println("Формат змінено.");
                } catch (IllegalArgumentException e) {
                    System.out.println("Помилка: Некоректний патерн.");
                }
                break;
            default:
                System.out.println("Невірний вибір.");
        }
    }

    public static void exitAndSave(Scanner sc) {
        System.out.print("Бажаєте зберегти щоденник перед виходом? (так/ні): ");
        String answer = sc.nextLine();

        if (answer.equalsIgnoreCase("так")) {
            System.out.print("Введіть ім'я файлу для збереження: ");
            String filePath = sc.nextLine();
            saveToFile(filePath);
        }
    }

    private static void saveToFile(String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (int i = 0; i < entryCount; i++) {
                writer.write(Long.toString(entryTimestamps[i]));
                writer.newLine();
                writer.write(entryTexts[i]);
                writer.newLine();
                writer.newLine();
            }
            System.out.println("Щоденник збережено у файл " + filePath);
        } catch (IOException e) {
            System.out.println("Помилка при збереженні: " + e.getMessage());
        }
    }

    private static void loadFromFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Файл не знайдено. Створено новий щоденник.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String timestampLine;
            entryCount = 0;

            while ((timestampLine = reader.readLine()) != null && entryCount < MAX_ENTRIES) {
                if (timestampLine.trim().isEmpty()) {
                    continue;
                }

                String textLine = reader.readLine();
                if (textLine == null) break;

                entryTimestamps[entryCount] = Long.parseLong(timestampLine);
                entryTexts[entryCount] = textLine;
                entryCount++;

                reader.readLine();
            }
            System.out.println("Щоденник відновлено. Завантажено записів: " + entryCount);
        } catch (IOException | NumberFormatException e) {
            System.out.println("Помилка при читанні файлу: " + e.getMessage());
            entryCount = 0;
        }
    }
}