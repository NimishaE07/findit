package com.findit.model;

public class ItemImage {
    private String imageName;
    private String imagePath;
    private String visualHash;
    @org.springframework.data.annotation.Transient
    private Item item;
    public ItemImage() {}
    public ItemImage(String imageName, String imagePath, Item item) { this.imageName=imageName; this.imagePath=imagePath; this.item=item; }
    public ItemImage(String imageName, String imagePath, String visualHash, Item item) {
        this.imageName=imageName; this.imagePath=imagePath; this.visualHash=visualHash; this.item=item;
    }
    public String getImageName() { return imageName; }
    public String getImagePath() { return imagePath; }
    public String getVisualHash() { return visualHash; }
    public Item getItem() { return item; }
}
