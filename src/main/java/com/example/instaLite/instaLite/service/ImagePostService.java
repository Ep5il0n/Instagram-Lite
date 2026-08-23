package com.example.instaLite.instaLite.service;

import com.example.instaLite.instaLite.dto.ImagePostResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface ImagePostService {
    List<ImagePostResponse> getFeed();

    ImagePostResponse createPost(MultipartFile file, String title, String tag);
}
