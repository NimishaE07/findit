package com.findit.service;

import com.mongodb.client.gridfs.model.GridFSFile;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.UUID;

@Service
public class ImageService {
    private final GridFsTemplate gridFsTemplate;

    public ImageService(GridFsTemplate gridFsTemplate) {
        this.gridFsTemplate = gridFsTemplate;
    }

    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        String contentType = validateImage(file);
        try {
            String extension = extension(file.getOriginalFilename());
            String name = UUID.randomUUID() + extension;
            try (InputStream input = file.getInputStream()) {
                ObjectId id = gridFsTemplate.store(input, name, contentType,
                        new Document("contentType", contentType));
                return "/uploads/" + id.toHexString();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read uploaded image", e);
        }
    }

    public GridFSFile find(String id) {
        if (!ObjectId.isValid(id)) throw new IllegalArgumentException("Uploaded image not found");
        GridFSFile file = gridFsTemplate.findOne(
                Query.query(Criteria.where("_id").is(new ObjectId(id))));
        if (file == null) throw new IllegalArgumentException("Uploaded image not found");
        return file;
    }

    public byte[] read(GridFSFile file) {
        try (var input = gridFsTemplate.getResource(file).getInputStream()) {
            return input.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException("Could not read stored image", e);
        }
    }

    public String perceptualHash(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        try (InputStream input = file.getInputStream()) {
            BufferedImage image = ImageIO.read(input);
            if (image == null) {
                if ("image/webp".equalsIgnoreCase(file.getContentType())) return null;
                throw new IllegalArgumentException("The uploaded file is not a valid JPG or PNG image");
            }
            int[] luminance = new int[64];
            long total = 0;
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 8; x++) {
                    int rgb = image.getRGB(Math.min(image.getWidth() - 1, (x * image.getWidth()) / 8),
                            Math.min(image.getHeight() - 1, (y * image.getHeight()) / 8));
                    int gray = (int) (0.299 * ((rgb >> 16) & 0xff)
                            + 0.587 * ((rgb >> 8) & 0xff) + 0.114 * (rgb & 0xff));
                    luminance[y * 8 + x] = gray;
                    total += gray;
                }
            }
            long average = total / luminance.length;
            long hash = 0;
            for (int value : luminance) hash = (hash << 1) | (value >= average ? 1 : 0);
            return String.format("%016x", hash);
        } catch (IOException e) {
            throw new IllegalArgumentException("The uploaded image could not be decoded", e);
        }
    }

    private String validateImage(MultipartFile file) {
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("Each image must be 5 MB or smaller");
        }
        String extension = extension(file.getOriginalFilename());
        String expectedType = switch (extension) {
            case ".jpg", ".jpeg" -> "image/jpeg";
            case ".png" -> "image/png";
            case ".webp" -> "image/webp";
            default -> throw new IllegalArgumentException("Only JPG, JPEG, PNG and WebP images are allowed");
        };
        if (!expectedType.equalsIgnoreCase(file.getContentType())) {
            throw new IllegalArgumentException("The image extension and content type do not match");
        }
        try {
            byte[] bytes = file.getBytes();
            boolean validSignature = switch (expectedType) {
                case "image/jpeg" -> bytes.length >= 3
                        && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff;
                case "image/png" -> bytes.length >= 8
                        && bytes[0] == (byte) 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4e
                        && bytes[3] == 0x47 && bytes[4] == 0x0d && bytes[5] == 0x0a
                        && bytes[6] == 0x1a && bytes[7] == 0x0a;
                default -> bytes.length >= 12 && bytes[0] == (byte) 'R' && bytes[1] == (byte) 'I'
                        && bytes[2] == (byte) 'F' && bytes[3] == (byte) 'F'
                        && bytes[8] == (byte) 'W' && bytes[9] == (byte) 'E'
                        && bytes[10] == (byte) 'B' && bytes[11] == (byte) 'P';
            };
            if (!validSignature) {
                throw new IllegalArgumentException("The uploaded file is not a valid image");
            }
            if (!"image/webp".equals(expectedType) && ImageIO.read(new ByteArrayInputStream(bytes)) == null) {
                throw new IllegalArgumentException("The uploaded file is not a decodable JPG or PNG image");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("The uploaded image could not be read", e);
        }
        return expectedType;
    }

    private String extension(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("An image filename is required");
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            throw new IllegalArgumentException("Only JPG, JPEG, PNG and WebP images are allowed");
        }
        return filename.substring(dot).toLowerCase(Locale.ROOT);
    }
}
