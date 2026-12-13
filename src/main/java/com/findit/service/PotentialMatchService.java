package com.findit.service;

import com.findit.dto.MatchResult;
import com.findit.model.Item;
import com.findit.model.ItemImage;
import com.findit.model.User;
import com.findit.repository.ItemRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

@Service
public class PotentialMatchService {
    private static final List<String> ACTIVE_LOST = List.of("LOST", "CLAIMED");
    private static final List<String> ACTIVE_FOUND = List.of("FOUND", "CLAIMED");
    private static final Pattern WORDS = Pattern.compile("[^\\p{L}\\p{N}]+");
    private static final Set<String> STOP_WORDS = Set.of("the", "and", "for", "with", "was", "have", "has",
            "item", "lost", "found", "near", "from", "this", "that", "a", "an", "of", "in", "on");
    private final ItemRepository items;
    private final NotificationService notifications;

    public PotentialMatchService(ItemRepository items, NotificationService notifications) {
        this.items = items;
        this.notifications = notifications;
    }

    public List<MatchResult> forUser(User user) {
        List<Item> ownItems = items.findByUserIdOrderByCreatedAtDesc(user.getId());
        List<Item> lostItems = items.findByReportTypeAndItemStatusInOrderByCreatedAtDesc("LOST", ACTIVE_LOST);
        List<Item> foundItems = items.findByReportTypeAndItemStatusInOrderByCreatedAtDesc("FOUND", ACTIVE_FOUND);
        List<MatchResult> matches = new ArrayList<>();
        for (Item own : ownItems) {
            if (!isActive(own)) continue;
            List<Item> candidates = "LOST".equals(own.getReportType()) ? foundItems : lostItems;
            for (Item candidate : candidates) {
                if (candidate.getUser().getId().equals(user.getId())) continue;
                MatchResult result = compare(own, candidate);
                if (result.getScore() >= 30) matches.add(result);
            }
        }
        matches.sort(Comparator.comparingInt(MatchResult::getScore).reversed());
        return matches.stream().limit(12).toList();
    }

    public void checkNewFoundItem(Item foundItem) {
        if (!"FOUND".equals(foundItem.getReportType())) return;
        for (Item lostItem : items.findByReportTypeAndItemStatusInOrderByCreatedAtDesc("LOST", ACTIVE_LOST)) {
            if (lostItem.getUser().getId().equals(foundItem.getUser().getId())) continue;
            MatchResult match = compare(foundItem, lostItem);
            if (match.getScore() < 45) continue;
            String link = "/dashboard/matches";
            notifications.create(lostItem.getUser(), "Potential match found",
                    "A new found-item report may match your \"" + lostItem.getItemName() + "\" report. Match score: " + match.getScore() + "%.", link);
            notifications.create(foundItem.getUser(), "Potential match found",
                    "Your found report may match \"" + lostItem.getItemName() + "\". Match score: " + match.getScore() + "%.", link);
        }
    }

    public MatchResult compare(Item first, Item second) {
        int imageScore = imageSimilarity(first, second);
        int category = equalsIgnoreCase(first.getCategory(), second.getCategory()) ? 100 : 0;
        int description = textSimilarity(first.getItemName() + " " + first.getDescription(),
                second.getItemName() + " " + second.getDescription());
        int location = locationSimilarity(first, second);
        int score;
        if (imageScore >= 0) {
            score = (int) Math.round(imageScore * 0.45 + category * 0.25 + description * 0.20 + location * 0.10);
        } else {
            score = (int) Math.round(category * 0.35 + description * 0.40 + location * 0.25);
        }
        return new MatchResult(first, second, score, Math.max(imageScore, 0));
    }

    private boolean isActive(Item item) {
        return !List.of("RETURNED", "CLOSED").contains(item.getItemStatus());
    }

    private int imageSimilarity(Item first, Item second) {
        int best = -1;
        for (ItemImage a : first.getImages()) {
            if (a.getVisualHash() == null) continue;
            for (ItemImage b : second.getImages()) {
                if (b.getVisualHash() == null) continue;
                try {
                    long hashA = Long.parseUnsignedLong(a.getVisualHash(), 16);
                    long hashB = Long.parseUnsignedLong(b.getVisualHash(), 16);
                    best = Math.max(best, 100 - Long.bitCount(hashA ^ hashB) * 100 / 64);
                } catch (NumberFormatException ignored) {
                    throw new IllegalStateException("A stored image fingerprint is invalid", ignored);
                }
            }
        }
        return best;
    }

    private int locationSimilarity(Item a, Item b) {
        int score = 0;
        if (equalsIgnoreCase(a.getCity(), b.getCity())) score += 50;
        if (equalsIgnoreCase(a.getLocation(), b.getLocation())) score += 50;
        if (a.getLatitude() != null && a.getLongitude() != null
                && b.getLatitude() != null && b.getLongitude() != null) {
            double distanceKm = distanceKm(a.getLatitude(), a.getLongitude(), b.getLatitude(), b.getLongitude());
            score = Math.max(score, (int) Math.max(0, 100 - distanceKm * 35));
        }
        return score;
    }

    private int textSimilarity(String a, String b) {
        Set<String> left = words(a);
        Set<String> right = words(b);
        if (left.isEmpty() || right.isEmpty()) return 0;
        Set<String> intersection = new HashSet<>(left);
        intersection.retainAll(right);
        Set<String> union = new HashSet<>(left);
        union.addAll(right);
        return (int) Math.round(100.0 * intersection.size() / union.size());
    }

    private Set<String> words(String text) {
        Set<String> tokens = new HashSet<>();
        if (text == null) return tokens;
        for (String token : WORDS.split(text.toLowerCase(Locale.ROOT))) {
            if (token.length() > 2 && !STOP_WORDS.contains(token)) tokens.add(token);
        }
        return tokens;
    }

    private boolean equalsIgnoreCase(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    private double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double value = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 6371 * 2 * Math.atan2(Math.sqrt(value), Math.sqrt(1 - value));
    }
}
