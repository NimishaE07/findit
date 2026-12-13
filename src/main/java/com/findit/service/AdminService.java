package com.findit.service;

import com.findit.model.Item;
import com.findit.model.User;
import com.findit.repository.ItemRepository;
import com.findit.repository.ReportRepository;
import com.findit.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private final UserRepository users;
    private final ItemRepository items;
    private final ReportRepository reports;
    public AdminService(UserRepository users, ItemRepository items, ReportRepository reports) {
        this.users=users; this.items=items; this.reports=reports;
    }
    public long userCount(){ return users.count(); }
    public long itemCount(){ return items.count(); }
    public long lostCount(){ return items.countByReportType("LOST"); }
    public long foundCount(){ return items.countByReportType("FOUND"); }
    public long returnedCount(){ return items.countByItemStatus("RETURNED"); }
    public long reportCount(){ return reports.count(); }
    public void deleteItem(Item item){ items.delete(item); }
    public void deleteUser(User user){
        if ("ADMIN".equals(user.getRole())) throw new IllegalArgumentException("Administrator accounts cannot be deleted");
        users.delete(user);
    }
}
