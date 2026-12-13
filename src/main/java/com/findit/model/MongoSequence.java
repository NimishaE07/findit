package com.findit.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "findit_sequences")
public class MongoSequence {
    @Id
    private String id;
    private long value;

    public String getId() { return id; }
    public long getValue() { return value; }
}
