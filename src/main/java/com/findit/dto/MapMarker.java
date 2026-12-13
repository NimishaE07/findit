package com.findit.dto;

import com.findit.model.Item;

public class MapMarker {
    private final Long id;
    private final String itemName;
    private final String reportType;
    private final String category;
    private final String city;
    private final String status;
    private final double latitude;
    private final double longitude;
    private final boolean urgent;

    public MapMarker(Item item) {
        id = item.getId();
        itemName = item.getItemName();
        reportType = item.getReportType();
        category = item.getCategory();
        city = item.getCity();
        status = item.getItemStatus();
        latitude = Math.rint(item.getLatitude() * 100.0) / 100.0;
        longitude = Math.rint(item.getLongitude() * 100.0) / 100.0;
        urgent = item.isUrgent();
    }
    public Long getId() { return id; }
    public String getItemName() { return itemName; }
    public String getReportType() { return reportType; }
    public String getCategory() { return category; }
    public String getCity() { return city; }
    public String getStatus() { return status; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public boolean isUrgent() { return urgent; }
}
