package com.findit.controller;

import com.findit.service.ImageService;
import com.mongodb.client.gridfs.model.GridFSFile;
import org.bson.Document;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class UploadedImageController {
    private final ImageService images;

    public UploadedImageController(ImageService images) {
        this.images = images;
    }

    @GetMapping("/uploads/{id}")
    public ResponseEntity<byte[]> image(@PathVariable String id) {
        GridFSFile file;
        try {
            file = images.find(id);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Uploaded image not found", ex);
        }
        Document metadata = file.getMetadata();
        String contentType = metadata != null && metadata.containsKey("contentType")
                ? metadata.getString("contentType")
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(images.read(file));
    }
}
