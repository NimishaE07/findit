package com.findit.repository;
import com.findit.model.Message;
import com.findit.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface MessageRepository extends MongoRepository<Message, Long> {
    List<Message> findBySenderIdAndReceiverIdOrSenderIdAndReceiverIdOrderBySentAtAsc(
            Long senderId, Long receiverId, Long otherSenderId, Long otherReceiverId);
    List<Message> findByReceiverIdOrderBySentAtDesc(Long receiverId);
    long countByReceiverIdAndIsReadFalse(Long receiverId);
}
