package com.example.instaLite.instaLite.repository;

import com.example.instaLite.instaLite.model.ImagePostEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImagePostRepository extends JpaRepository<ImagePostEntity, Long> {
}
