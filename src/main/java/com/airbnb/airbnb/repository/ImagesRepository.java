package com.airbnb.airbnb.repository;

import com.airbnb.airbnb.entity.Images;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImagesRepository extends JpaRepository<Images, Long> {
}