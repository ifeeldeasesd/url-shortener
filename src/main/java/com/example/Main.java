package com.example.main;

import com.example.model.ShortLink;
import com.example.service.UrlShortenerService;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class Main {
    private static UrlShortenerService shortenerService = new UrlShortenerService();
    private static UUID currentUserId;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("🚀 Запуск сервиса сокращения ссылок...");
        currentUserId = UUID.randomUUID();
        showMainMenu();
    }

    private static void showMainMenu() {
        while (true) {
            printMenuHeader();

            System.out.println("1. Создать короткую ссылку");
            System.out.println("2. Показать мои ссылки");
            System.out.println("3. Перейти по короткой ссылке");
            System.out.println("4. Удалить ссылку");
            System.out.println("5. Изменить лимит переходов");
            System.out.println("6. Очистить устаревшие ссылки");
            System.out.println("7. Статистика");
            System.out.println("8. Помощь");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    createShortLink();
                    break;
                case "2":
                    showUserLinks();
                    break;
                case "3":
                    redirectToLink();
                    break;
                case "4":
                    deleteUserLink();
                    break;
                case "5":
                    updateClickLimit();
                    break;
                case "6":
                    cleanupExpiredLinks();
                    break;
                case "7":
                    showStats();
                    break;
                case "8":
                    showHelp();
                    break;
                case "0":
                    System.out.println("👋 До свидания!");
                    return;
                default:
                    System.out.println("❌ Неверный выбор! Введите число от 0 до 8");
            }

            System.out.println("\nНажмите Enter для продолжения...");
            scanner.nextLine();
        }
    }

    private static void printMenuHeader() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("🔗 СЕРВИС СОКРАЩЕНИЯ ССЫЛОК");
        System.out.println("=".repeat(50));
        System.out.println("👤 Ваш ID: " + currentUserId);
        System.out.println("-".repeat(50));
    }

    private static void createShortLink() {
        System.out.println("\n📝 СОЗДАНИЕ КОРОТКОЙ ССЫЛКИ");
        System.out.print("Введите длинную ссылку: ");
        String originalUrl = scanner.nextLine().trim();

        if (originalUrl.isEmpty()) {
            System.out.println("❌ Ошибка: ссылка не может быть пустой!");
            return;
        }

        if (!originalUrl.startsWith("http://") && !originalUrl.startsWith("https://")) {
            originalUrl = "https://" + originalUrl;
            System.out.println("⚠️  Добавлен протокол: " + originalUrl);
        }

        try {
            ShortLink link = shortenerService.createShortLink(originalUrl, currentUserId);
            System.out.println("✅ Короткая ссылка создана: " + link.getShortUrl());
            System.out.println("📊 Лимит переходов: " + link.getClickLimit());
            System.out.println("⏰ Время жизни: 24 часа");
            System.out.println("💡 Уведомление: Ссылка будет автоматически удалена через 24 часа");
            System.out.println("💡 Уведомление: При достижении лимита ссылка заблокируется");
        } catch (Exception e) {
            System.out.println("❌ Ошибка при создании ссылки: " + e.getMessage());
        }
    }

    private static void showUserLinks() {
        System.out.println("\n📋 ВАШИ ССЫЛКИ");

        List<ShortLink> userLinks = shortenerService.getUserLinks(currentUserId);

        if (userLinks.isEmpty()) {
            System.out.println("У вас пока нет созданных ссылок.");
            return;
        }

        for (int i = 0; i < userLinks.size(); i++) {
            ShortLink link = userLinks.get(i);
            String status;
            String notification = "";

            if (link.isExpired()) {
                status = "⏰ ИСТЕКЛА";
                notification = " - Уведомление: время жизни ссылки истекло!";
            } else if (link.isLimitReached()) {
                status = "🚫 ЛИМИТ";
                notification = " - Уведомление: лимит переходов исчерпан!";
            } else if (link.isActive()) {
                status = "✅ АКТИВНА";
                int remaining = link.getClickLimit() - link.getClickCount();
                if (remaining <= 3) {
                    notification = " - Уведомление: осталось всего " + remaining + " перехода!";
                }
            } else {
                status = "❌ НЕАКТИВНА";
            }

            System.out.printf("%d. %s | %s | Переходов: %d/%d%s%n",
                    i + 1, link.getShortUrl(), status,
                    link.getClickCount(), link.getClickLimit(), notification);
        }
    }

    private static void redirectToLink() {
        System.out.println("\n🔗 ПЕРЕХОД ПО ССЫЛКЕ");
        System.out.print("Введите короткую ссылку (например: clck.ru/AbC123): ");
        String input = scanner.nextLine().trim();

        String shortCode = extractShortCode(input);
        if (shortCode == null) {
            System.out.println("❌ Неверный формат ссылки! Пример: clck.ru/AbC123");
            return;
        }

        String originalUrl = shortenerService.getOriginalUrl(shortCode);

        if (originalUrl == null) {
            ShortLink linkInfo = shortenerService.getLinkInfo(shortCode);
            if (linkInfo == null) {
                System.out.println("❌ Ссылка не найдена! Проверьте правильность ввода");
            } else if (linkInfo.isExpired()) {
                System.out.println("⏰ Время жизни ссылки истекло!");
                System.out.println("💡 Создайте новую ссылку");
            } else if (linkInfo.isLimitReached()) {
                System.out.println("🚫 Лимит переходов исчерпан!");
                System.out.println("💡 Создайте новую ссылку или увеличьте лимит");
            }
            return;
        }

        System.out.println("🔗 Открываю: " + originalUrl);

        try {
            java.awt.Desktop.getDesktop().browse(new java.net.URI(originalUrl));
            System.out.println("🌐 Браузер открыт! Переход успешно засчитан!");
        } catch (Exception e) {
            System.out.println("❌ Не удалось открыть браузер автоматически");
            System.out.println("🔗 Скопируйте ссылку вручную: " + originalUrl);
            System.out.println("📊 Переход успешно засчитан!");
        }
    }

    private static void deleteUserLink() {
        System.out.println("\n🗑️ УДАЛЕНИЕ ССЫЛКИ");

        List<ShortLink> userLinks = shortenerService.getUserLinks(currentUserId);
        if (userLinks.isEmpty()) {
            System.out.println("У вас нет ссылок для удаления.");
            return;
        }

        showUserLinks();
        System.out.print("Введите номер ссылки для удаления: ");

        try {
            int index = Integer.parseInt(scanner.nextLine()) - 1;
            if (index < 0 || index >= userLinks.size()) {
                System.out.println("❌ Неверный номер! Введите число от 1 до " + userLinks.size());
                return;
            }

            ShortLink linkToDelete = userLinks.get(index);
            boolean success = shortenerService.deleteUserLink(currentUserId, linkToDelete.getShortCode());

            if (success) {
                System.out.println("✅ Ссылка удалена: " + linkToDelete.getShortUrl());
            } else {
                System.out.println("❌ Ошибка при удалении! Ссылка не найдена");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Введите корректный номер!");
        }
    }

    private static void updateClickLimit() {
        System.out.println("\n📊 ИЗМЕНЕНИЕ ЛИМИТА ПЕРЕХОДОВ");

        List<ShortLink> userLinks = shortenerService.getUserLinks(currentUserId);
        if (userLinks.isEmpty()) {
            System.out.println("У вас нет ссылок для редактирования.");
            return;
        }

        showUserLinks();
        System.out.print("Введите номер ссылки для изменения лимита: ");

        try {
            int index = Integer.parseInt(scanner.nextLine()) - 1;
            if (index < 0 || index >= userLinks.size()) {
                System.out.println("❌ Неверный номер! Введите число от 1 до " + userLinks.size());
                return;
            }

            ShortLink linkToUpdate = userLinks.get(index);
            System.out.print("Введите новый лимит переходов (текущий: " + linkToUpdate.getClickLimit() + "): ");

            int newLimit = Integer.parseInt(scanner.nextLine());

            boolean success = shortenerService.updateClickLimit(currentUserId, linkToUpdate.getShortCode(), newLimit);

            if (success) {
                System.out.println("✅ Лимит обновлен: " + newLimit + " переходов");
            } else {
                System.out.println("❌ Ошибка! Новый лимит должен быть больше текущего количества переходов (" +
                        linkToUpdate.getClickCount() + ") и больше 0");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Введите корректное число!");
        }
    }

    private static void cleanupExpiredLinks() {
        System.out.println("\n🧹 ОЧИСТКА УСТАРЕВШИХ ССЫЛОК");
        shortenerService.cleanupExpiredLinks();
    }

    private static void showStats() {
        System.out.println("\n📊 СТАТИСТИКА СЕРВИСА");
        System.out.println(shortenerService.getStats());

        List<ShortLink> userLinks = shortenerService.getUserLinks(currentUserId);
        System.out.println("📈 Ваших ссылок: " + userLinks.size());
    }

    private static void showHelp() {
        System.out.println("\n📖 ПОМОЩЬ ПО КОМАНДАМ:");
        System.out.println("1 - Создать короткую ссылку из длинного URL");
        System.out.println("2 - Показать все ваши ссылки и их статус");
        System.out.println("3 - Перейти по короткой ссылке (откроется в браузере)");
        System.out.println("4 - Удалить вашу ссылку");
        System.out.println("5 - Изменить лимит переходов для ссылки");
        System.out.println("6 - Очистить устаревшие ссылки (автоматически удаляет ссылки старше 24 часов)");
        System.out.println("7 - Показать статистику сервиса");
        System.out.println("8 - Показать эту справку");
        System.out.println("0 - Выйти из программы");
        System.out.println("\n💡 Подсказки:");
        System.out.println("- Каждая ссылка живет 24 часа");
        System.out.println("- Лимит переходов по умолчанию: 10");
        System.out.println("- Только вы можете управлять своими ссылками");
    }

    private static String extractShortCode(String input) {
        if (input.contains("clck.ru/")) {
            return input.substring(input.lastIndexOf("/") + 1);
        } else if (input.length() == 6) {
            return input;
        }
        return null;
    }
}