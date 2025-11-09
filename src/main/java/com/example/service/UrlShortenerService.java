package com.example.service;

import com.example.model.ShortLink;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UrlShortenerService {
    private final Map<String, ShortLink> links = new ConcurrentHashMap<>();
    private final Map<UUID, List<String>> userLinks = new ConcurrentHashMap<>();
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final Random random = new Random();

    public ShortLink createShortLink(String originalUrl, UUID userId) {
        String shortCode = generateUniqueShortCode();
        ShortLink link = new ShortLink(originalUrl, shortCode, userId);

        links.put(shortCode, link);
        userLinks.computeIfAbsent(userId, k -> new ArrayList<>()).add(shortCode);

        System.out.println("✅ Ссылка создана: " + link.getShortUrl());
        return link;
    }

    public boolean updateClickLimit(UUID userId, String shortCode, int newLimit) {
        ShortLink link = links.get(shortCode);
        if (link == null || !link.getOwnerId().equals(userId)) {
            return false;
        }

        if (newLimit <= 0) {
            return false;
        }

        if (newLimit < link.getClickCount()) {
            return false;
        }

        link.setClickLimit(newLimit);
        return true;
    }

    public String getOriginalUrl(String shortCode) {
        ShortLink link = links.get(shortCode);

        if (link == null) {
            return null;
        }

        if (!link.isActive()) {
            return null;
        }

        link.incrementClickCount();
        return link.getOriginalUrl();
    }

    public ShortLink getLinkInfo(String shortCode) {
        return links.get(shortCode);
    }

    public List<ShortLink> getUserLinks(UUID userId) {
        List<String> userShortCodes = userLinks.get(userId);
        if (userShortCodes == null) {
            return new ArrayList<>();
        }

        List<ShortLink> result = new ArrayList<>();
        for (String shortCode : userShortCodes) {
            ShortLink link = links.get(shortCode);
            if (link != null) {
                result.add(link);
            }
        }
        return result;
    }

    public boolean deleteUserLink(UUID userId, String shortCode) {
        ShortLink link = links.get(shortCode);
        if (link == null || !link.getOwnerId().equals(userId)) {
            return false;
        }

        links.remove(shortCode);
        List<String> userCodes = userLinks.get(userId);
        if (userCodes != null) {
            userCodes.remove(shortCode);
        }

        return true;
    }

    private String generateUniqueShortCode() {
        String code;
        do {
            code = generateRandomCode();
        } while (links.containsKey(code));

        return code;
    }

    private String generateRandomCode() {
        int codeLength = ConfigManager.getShortCodeLength();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < codeLength; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return code.toString();
    }

    public void cleanupExpiredLinks() {
        int removedCount = 0;
        Iterator<Map.Entry<String, ShortLink>> iterator = links.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<String, ShortLink> entry = iterator.next();
            ShortLink link = entry.getValue();

            if (link.isExpired()) {
                iterator.remove();
                List<String> userCodes = userLinks.get(link.getOwnerId());
                if (userCodes != null) {
                    userCodes.remove(link.getShortCode());
                }
                removedCount++;
            }
        }

        if (removedCount > 0) {
            System.out.println("🗑️ Удалено устаревших ссылок: " + removedCount);
        }
    }

    public String getStats() {
        return String.format("Всего ссылок: %d, Всего пользователей: %d",
                links.size(), userLinks.size());
    }
}