package com.adobe.dva.reviewportal.service;

import com.adobe.dva.reviewportal.dto.response.AssetResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface AssetService {
    List<AssetResponse> getAllAssets();
    AssetResponse getAssetById(Long id);
    AssetResponse createAsset(MultipartFile file, String name, String description);
    AssetResponse retryWorkflow(Long id);
}
