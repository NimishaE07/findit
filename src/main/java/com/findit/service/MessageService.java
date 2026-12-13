package com.findit.service;

import com.findit.model.Item;
import com.findit.model.Message;
import com.findit.model.User;
import com.findit.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {
    private final MessageRepository messages;
    public MessageService(MessageRepository messages) { this.messages=messages; }

    public Message send(User sender, User receiver, Item item, String text) {
        if (sender.getId().equals(receiver.getId())) throw new IllegalArgumentException("You cannot message yourself");
        if (text == null || text.trim().isEmpty()) throw new IllegalArgumentException("Message cannot be empty");
        Message message = new Message();
        message.setSender(sender); message.setReceiver(receiver); message.setItem(item);
        message.setMessage(text.trim());
        return messages.save(message);
    }

    public List<Message> conversation(User a, User b) {
        List<Message> result=messages.findBySenderIdAndReceiverIdOrSenderIdAndReceiverIdOrderBySentAtAsc(
                a.getId(), b.getId(), b.getId(), a.getId());
        result.stream().filter(m -> m.getReceiver().getId().equals(a.getId()) && !m.isRead())
                .forEach(m -> m.setRead(true));
        messages.saveAll(result);
        return result;
    }
    public List<Message> inbox(User user) { return messages.findByReceiverIdOrderBySentAtDesc(user.getId()); }
    public long unread(User user) { return messages.countByReceiverIdAndIsReadFalse(user.getId()); }
}
