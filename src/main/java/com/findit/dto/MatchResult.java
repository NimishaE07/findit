package com.findit.dto;

import com.findit.model.Item;

public class MatchResult {
    private final Item item;
    private final Item otherItem;
    private final int score;
    private final int imageScore;

    public MatchResult(Item item, Item otherItem, int score, int imageScore) {
        this.item = item;
        this.otherItem = otherItem;
        this.score = score;
        this.imageScore = imageScore;
    }
    public Item getItem() { return item; }
    public Item getOtherItem() { return otherItem; }
    public int getScore() { return score; }
    public int getImageScore() { return imageScore; }
}
