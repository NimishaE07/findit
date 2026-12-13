package com.findit.service;

import com.findit.dto.ItemDTO;
import com.findit.model.Item;
import com.findit.model.ItemImage;
import com.findit.model.User;
import com.findit.repository.ItemRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class ItemService {
    private final ItemRepository items;
    private final ImageService images;
    private final PotentialMatchService potentialMatches;
    private final MongoTemplate mongoTemplate;

    public ItemService(ItemRepository items, ImageService images, PotentialMatchService potentialMatches,
                       MongoTemplate mongoTemplate) {
        this.items = items;
        this.images = images;
        this.potentialMatches = potentialMatches;
        this.mongoTemplate = mongoTemplate;
    }

    public Item create(ItemDTO dto, String reportType, User user, MultipartFile[] files) {
        Item item = new Item();
        item.setItemName(dto.getItemName().trim());
        item.setDescription(dto.getDescription().trim());
        item.setCategory(dto.getCategory());
        item.setReportType(reportType);
        item.setItemStatus(reportType);
        item.setLocation(dto.getLocation().trim());
        item.setCity(dto.getCity().trim());
        item.setItemDate(dto.getItemDate());
        item.setAdditionalDetails(dto.getAdditionalDetails());
        validateCoordinates(dto);
        item.setLatitude(dto.getLatitude());
        item.setLongitude(dto.getLongitude());
        item.setUrgent("LOST".equals(reportType) && dto.isUrgent());
        item.setQrToken(UUID.randomUUID().toString().replace("-", ""));
        item.setUser(user);
        if (files != null) {
            for (MultipartFile file : files) {
                String fingerprint = images.perceptualHash(file);
                String path = images.save(file);
                if (path != null) {
                    String storedName = path.substring(path.lastIndexOf('/') + 1);
                    item.getImages().add(new ItemImage(storedName, path, fingerprint, item));
                }
            }
        }
        Item saved = items.save(item);
        potentialMatches.checkNewFoundItem(saved);
        return saved;
    }

    public Page<Item> browse(String q, String type, String category, String city, Boolean urgent, String sort, Pageable pageable) {
        List<Criteria> filters = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            String pattern = Pattern.quote(q.trim());
            filters.add(new Criteria().orOperator(
                    Criteria.where("itemName").regex(pattern, "i"),
                    Criteria.where("description").regex(pattern, "i"),
                    Criteria.where("location").regex(pattern, "i"),
                    Criteria.where("city").regex(pattern, "i")));
        }
        if (type != null && !type.isBlank()) filters.add(Criteria.where("reportType").is(type));
        if (category != null && !category.isBlank()) filters.add(Criteria.where("category").is(category));
        if (city != null && !city.isBlank()) filters.add(Criteria.where("city").regex(Pattern.quote(city.trim()), "i"));
        if (Boolean.TRUE.equals(urgent)) filters.add(Criteria.where("urgent").is(true));
        Query countQuery = filters.isEmpty()
                ? new Query()
                : new Query(new Criteria().andOperator(filters.toArray(Criteria[]::new)));
        long total = mongoTemplate.count(countQuery, Item.class);
        List<Item> content = mongoTemplate.find(filters.isEmpty()
                ? new Query().with(pageable)
                : new Query(new Criteria().andOperator(filters.toArray(Criteria[]::new))).with(pageable), Item.class);
        return new PageImpl<>(content, pageable, total);
    }

    public Item get(Long id) { return items.findById(id).orElseThrow(() -> new IllegalArgumentException("Item not found")); }
    public Item findByQrToken(String token) {
        return items.findByQrToken(token).orElseThrow(() -> new IllegalArgumentException("This recovery QR code is invalid or has been revoked"));
    }

    public List<com.findit.dto.MapMarker> mapMarkers(String type, String category, String city, boolean urgent) {
        List<Item> mapped = items.findByLatitudeIsNotNullAndLongitudeIsNotNullAndItemStatusInOrderByCreatedAtDesc(
                List.of("LOST", "FOUND", "CLAIMED"));
        return mapped.stream()
                .filter(item -> type == null || type.isBlank() || type.equals(item.getReportType()))
                .filter(item -> category == null || category.isBlank() || category.equalsIgnoreCase(item.getCategory()))
                .filter(item -> city == null || city.isBlank() || item.getCity().toLowerCase().contains(city.trim().toLowerCase()))
                .filter(item -> !urgent || item.isUrgent())
                .limit(300)
                .map(com.findit.dto.MapMarker::new)
                .toList();
    }

    public void updateStatus(Item item, String status) {
        if (!"CLOSED".equals(status) && !item.getReportType().equals(status)) {
            throw new IllegalArgumentException("Status can only be restored to the report type or closed. Recovery requires mutual confirmation.");
        }
        item.setItemStatus(status);
        item.setUpdatedAt(LocalDateTime.now());
        items.save(item);
    }

    public void delete(Item item) { items.delete(item); }
    public void updateDetails(Item item, ItemDTO dto) {
        validateCoordinates(dto);
        item.setItemName(dto.getItemName().trim());
        item.setDescription(dto.getDescription().trim());
        item.setCategory(dto.getCategory());
        item.setLocation(dto.getLocation().trim());
        item.setCity(dto.getCity().trim());
        item.setItemDate(dto.getItemDate());
        item.setAdditionalDetails(dto.getAdditionalDetails());
        item.setLatitude(dto.getLatitude());
        item.setLongitude(dto.getLongitude());
        item.setUrgent("LOST".equals(item.getReportType()) && dto.isUrgent());
        item.setUpdatedAt(LocalDateTime.now());
        items.save(item);
    }

    public void regenerateQr(Item item) {
        item.setQrToken(UUID.randomUUID().toString().replace("-", ""));
        items.save(item);
    }

    public void revokeQr(Item item) {
        item.setQrToken(null);
        items.save(item);
    }

    private void validateCoordinates(ItemDTO dto) {
        if ((dto.getLatitude() == null) != (dto.getLongitude() == null)) {
            throw new IllegalArgumentException("Select both latitude and longitude on the map");
        }
    }
}
