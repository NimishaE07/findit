package com.findit.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public class ItemDTO {
    @NotBlank(message="Item name is required") private String itemName;
    @NotBlank(message="Category is required") private String category;
    @NotBlank(message="Description is required") @Size(min=10,max=3000) private String description;
    @NotNull(message="Date is required") private LocalDate itemDate;
    @NotBlank(message="Location is required") private String location;
    @NotBlank(message="City is required") private String city;
    private String additionalDetails;
    private String contactPreference;
    private Double latitude;
    private Double longitude;
    private boolean urgent;
    public String getItemName(){return itemName;} public void setItemName(String v){itemName=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public LocalDate getItemDate(){return itemDate;} public void setItemDate(LocalDate v){itemDate=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public String getCity(){return city;} public void setCity(String v){city=v;}
    public String getAdditionalDetails(){return additionalDetails;} public void setAdditionalDetails(String v){additionalDetails=v;}
    public String getContactPreference(){return contactPreference;} public void setContactPreference(String v){contactPreference=v;}
    @DecimalMin(value="-90.0", message="Latitude must be between -90 and 90")
    @DecimalMax(value="90.0", message="Latitude must be between -90 and 90")
    public Double getLatitude(){return latitude;} public void setLatitude(Double v){latitude=v;}
    @DecimalMin(value="-180.0", message="Longitude must be between -180 and 180")
    @DecimalMax(value="180.0", message="Longitude must be between -180 and 180")
    public Double getLongitude(){return longitude;} public void setLongitude(Double v){longitude=v;}
    public boolean isUrgent(){return urgent;} public void setUrgent(boolean v){urgent=v;}
}
