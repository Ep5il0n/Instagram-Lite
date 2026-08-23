package com.example.instaLite.instaLite.controller;

import com.example.instaLite.instaLite.dto.ImagePostResponse;
import com.example.instaLite.instaLite.service.ImagePostService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@Validated
@RequestMapping("/api/images")
public class ImagePostController {
    private final ImagePostService imagePostService;

    public ImagePostController(ImagePostService imagePostService) {
        this.imagePostService = imagePostService;
    }

    @GetMapping
    public List<ImagePostResponse> getImages() {
        return imagePostService.getFeed();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImagePostResponse createPost(
        @RequestParam MultipartFile file,
        @RequestParam String title,
        @RequestParam String tag
    ) {
        return imagePostService.createPost(file, title, tag);
    }
}
