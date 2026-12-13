package com.findit.repository;
import com.findit.model.Item;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;
public interface ItemRepository extends MongoRepository<Item, Long> {
    Optional<Item> findById(Long id);
    List<Item> findTop6ByOrderByCreatedAtDesc();
    List<Item> findTop6ByReportTypeOrderByCreatedAtDesc(String reportType);
    List<Item> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByReportType(String reportType);
    long countByItemStatus(String itemStatus);
    long countByUserIdAndItemStatus(Long userId, String itemStatus);
    long countByUserId(Long userId);
    List<Item> findByReportTypeAndItemStatusInOrderByCreatedAtDesc(String reportType, List<String> statuses);
    List<Item> findByUrgentTrueAndItemStatusInOrderByCreatedAtDesc(List<String> statuses);
    List<Item> findByLatitudeIsNotNullAndLongitudeIsNotNullAndItemStatusInOrderByCreatedAtDesc(List<String> statuses);
    Optional<Item> findByQrToken(String qrToken);
}
