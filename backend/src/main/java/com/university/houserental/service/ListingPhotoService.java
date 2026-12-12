package com.university.houserental.service;

import com.university.houserental.entity.Listing;
import com.university.houserental.entity.ListingPhoto;
import com.university.houserental.repository.ListingPhotoRepository;
import com.university.houserental.repository.ListingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ListingPhotoService {
    private static final long MAX_BYTES = 2 * 1024 * 1024;
    private static final long MAX_PIXELS = 12_000_000;
    private final ListingPhotoRepository photos;
    private final ListingRepository listings;
    private final AuditService audit;

    public ListingPhotoService(ListingPhotoRepository photos, ListingRepository listings, AuditService audit) {
        this.photos = photos;
        this.listings = listings;
        this.audit = audit;
    }

    @Transactional
    public void upload(Long listingId, String email, MultipartFile file) {
        Listing listing = ownedListing(listingId, email);
        if (listing.getStatus().equals("ARCHIVED")) throw new ResponseStatusException(HttpStatus.CONFLICT, "Tin đã ẩn");
        if (photos.countByListingId(listingId) >= 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mỗi tin được tải tối đa 5 ảnh");
        }
        if (file.isEmpty() || file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chọn ảnh JPEG hoặc PNG có dung lượng tối đa 2 MB");
        }
        try {
            byte[] input = file.getBytes();
            try (ImageInputStream stream = ImageIO.createImageInputStream(new ByteArrayInputStream(input))) {
                var readers = ImageIO.getImageReaders(stream);
                if (!readers.hasNext()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không đọc được ảnh");
                ImageReader reader = readers.next();
                try {
                    String format = reader.getFormatName().toLowerCase(java.util.Locale.ROOT);
                    if (!format.equals("jpeg") && !format.equals("png")) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ hỗ trợ ảnh JPEG và PNG");
                    }
                    reader.setInput(stream, true, true);
                    int width = reader.getWidth(0);
                    int height = reader.getHeight(0);
                    if (width <= 0 || height <= 0 || (long) width * height > MAX_PIXELS) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kích thước ảnh vượt quá giới hạn");
                    }
                    BufferedImage image = reader.read(0);
                    if (image == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không đọc được ảnh");
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    if (!ImageIO.write(image, format, output) || output.size() > MAX_BYTES) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ảnh sau xử lý vượt quá 2 MB");
                    }
                    ListingPhoto saved = photos.save(new ListingPhoto(listing, "image/" + format, output.toByteArray()));
                    audit.record(email, "UPLOAD", "PHOTO", saved.getId());
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không đọc được ảnh", ex);
        }
    }

    @Transactional
    public void delete(Long listingId, Long photoId, String email) {
        ownedListing(listingId, email);
        ListingPhoto photo = photos.findByIdAndListingId(photoId, listingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        photos.delete(photo);
        audit.record(email, "DELETE", "PHOTO", photoId);
    }

    @Transactional(readOnly = true)
    public ListingPhoto publicPhoto(Long id) {
        ListingPhoto photo = photos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!photo.getListing().getStatus().equals("AVAILABLE")) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return photo;
    }

    @Transactional(readOnly = true)
    public ListingPhoto privatePhoto(Long id, String email, boolean admin) {
        ListingPhoto photo = photos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!admin && !photo.getListing().getOwner().getEmail().equalsIgnoreCase(email))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return photo;
    }

    @Transactional(readOnly = true)
    public List<Long> photoIds(Long listingId) {
        return photos.findIdsByListingId(listingId);
    }

    @Transactional(readOnly = true)
    public Map<Long, Long> firstPhotos(Collection<Long> listingIds) {
        if (listingIds.isEmpty()) return Map.of();
        Map<Long, Long> result = new HashMap<>();
        for (var photo : photos.findFirstPhotos(listingIds)) result.put(photo.getListingId(), photo.getPhotoId());
        return result;
    }

    private Listing ownedListing(Long id, String email) {
        Listing listing = listings.findForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!listing.getOwner().getEmail().equalsIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return listing;
    }
}
