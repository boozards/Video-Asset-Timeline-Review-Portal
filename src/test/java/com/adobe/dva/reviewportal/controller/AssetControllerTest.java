package com.adobe.dva.reviewportal.controller;

import com.adobe.dva.reviewportal.dto.request.CreateCommentRequest;
import com.adobe.dva.reviewportal.model.AssetStatus;
import com.adobe.dva.reviewportal.model.VideoAsset;
import com.adobe.dva.reviewportal.repository.CommentRepository;
import com.adobe.dva.reviewportal.repository.VideoAssetRepository;
import com.adobe.dva.reviewportal.service.WorkflowService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VideoAssetRepository assetRepository;

    @Autowired
    private CommentRepository commentRepository;

    @MockBean
    private WorkflowService workflowService;

    @Autowired
    private ObjectMapper objectMapper;

    private VideoAsset seededAsset;

    @BeforeEach
    public void setUp() {
        seededAsset = VideoAsset.builder()
                .name("Integration Test Video")
                .description("Sample video for integration tests.")
                .videoUrl("https://example.com/test.mp4")
                .thumbnailUrl("https://example.com/thumb.jpg")
                .durationInSeconds(60.0)
                .status(AssetStatus.READY)
                .createdAt(LocalDateTime.now())
                .build();
        seededAsset = assetRepository.save(seededAsset);
    }

    @Test
    public void testAddComment_BoundsTimestamp_WhenExceedsDuration() throws Exception {
        CreateCommentRequest request = new CreateCommentRequest(
                "Reviewer",
                "Late review note",
                120.0
        );

        mockMvc.perform(post("/api/assets/" + seededAsset.getId() + "/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.timestampInSeconds").value(60.0))
                .andExpect(jsonPath("$.author").value("Reviewer"))
                .andExpect(jsonPath("$.content").value("Late review note"));
    }

    @Test
    public void testAddComment_BoundsTimestamp_WhenNegative() throws Exception {
        CreateCommentRequest request = new CreateCommentRequest(
                "Reviewer",
                "Intro review note",
                -15.5
        );

        mockMvc.perform(post("/api/assets/" + seededAsset.getId() + "/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.timestampInSeconds").value(0.0))
                .andExpect(jsonPath("$.author").value("Reviewer"));
    }

    @Test
    public void testGetAssetById_ReturnsNotFound_WhenIdDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/assets/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    public void testCreateAsset_MultipartUpload_ReturnsCreated() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test-promo.mp4",
                "video/mp4",
                "mock video content bytes".getBytes()
        );

        mockMvc.perform(multipart("/api/assets")
                .file(file)
                .param("name", "Promo Cut")
                .param("description", "V1 draft"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Promo Cut"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }
}
