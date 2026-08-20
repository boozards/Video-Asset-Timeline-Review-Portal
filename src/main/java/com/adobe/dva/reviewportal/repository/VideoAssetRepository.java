package com.adobe.dva.reviewportal.repository;

import com.adobe.dva.reviewportal.model.VideoAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VideoAssetRepository extends JpaRepository<VideoAsset, Long> {
}
