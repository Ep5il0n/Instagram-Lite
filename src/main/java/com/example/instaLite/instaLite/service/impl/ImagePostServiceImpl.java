package com.example.instaLite.instaLite.service.impl;

import com.example.instaLite.instaLite.dto.ImagePostResponse;
import com.example.instaLite.instaLite.model.ImagePostEntity;
import com.example.instaLite.instaLite.repository.ImagePostRepository;
import com.example.instaLite.instaLite.service.ImagePostService;
import com.example.instaLite.instaLite.storage.LocalUploadStorage;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImagePostServiceImpl implements ImagePostService {
    private final ImagePostRepository imagePostRepository;
    private final LocalUploadStorage localUploadStorage;
    private final SimpMessagingTemplate messagingTemplate;

    public ImagePostServiceImpl(
        ImagePostRepository imagePostRepository,
        LocalUploadStorage localUploadStorage,
        SimpMessagingTemplate messagingTemplate
    ) {
        this.imagePostRepository = imagePostRepository;
        this.localUploadStorage = localUploadStorage;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public List<ImagePostResponse> getFeed() {
        return imagePostRepository.findAll().stream()
            .sorted(Comparator.comparing(ImagePostEntity::getCreatedAt).reversed())
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    public ImagePostResponse createPost(MultipartFile file, String title, String tag) {
        if (!StringUtils.hasText(title) || !StringUtils.hasText(tag)) {
            throw new IllegalArgumentException("Title and tag are required.");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required.");
        }

        String normalizedTitle = title.trim();
        String normalizedTag = tag.trim().replaceFirst("^#", "");
        String resolvedImageUrl = localUploadStorage.store(file);
        ImagePostEntity savedPost = imagePostRepository.save(
            new ImagePostEntity(resolvedImageUrl, normalizedTitle, normalizedTag, Instant.now())
        );
        ImagePostResponse response = toResponse(savedPost);
        messagingTemplate.convertAndSend("/topic/image-posts", response);
        return response;
    }

    private ImagePostResponse toResponse(ImagePostEntity entity) {
        return new ImagePostResponse(
            String.valueOf(entity.getId()),
            entity.getImageUrl(),
            entity.getTitle(),
            entity.getTag(),
            entity.getCreatedAt().toString()
        );
    }
}
