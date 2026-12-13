package com.findit.config;

import com.findit.model.IdentifiedDocument;
import com.findit.model.MongoSequence;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertCallback;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

@Component
public class MongoIdGenerator implements BeforeConvertCallback<Object> {
    private final ObjectProvider<MongoTemplate> mongoTemplate;

    public MongoIdGenerator(ObjectProvider<MongoTemplate> mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Object onBeforeConvert(Object entity, String collection) {
        if (entity instanceof IdentifiedDocument document && document.getId() == null) {
            MongoSequence sequence = mongoTemplate.getObject().findAndModify(
                    Query.query(Criteria.where("_id").is(collection)),
                    new Update().inc("value", 1),
                    FindAndModifyOptions.options().upsert(true).returnNew(true),
                    MongoSequence.class);
            if (sequence == null) {
                throw new IllegalStateException("Could not allocate a MongoDB ID for " + collection);
            }
            document.setId(sequence.getValue());
        }
        return entity;
    }
}
