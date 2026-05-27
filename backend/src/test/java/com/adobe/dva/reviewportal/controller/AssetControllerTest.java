package com.adobe.dva.reviewportal.controller;

import com.adobe.dva.reviewportal.model.*;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Automatically rolls back database modifications after each test
public class AssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VideoAssetRepository assetRepository;

    @Autowired
    private CommentRepository commentRepository;

    @MockBean
    private WorkflowService workflowService; // Mock the async workflow to isolate tests

    @Autowired
    private ObjectMapper objectMapper;

    private VideoAsset seededAsset;

    @BeforeEach
    public void setUp() {
        // Clear previous entities and seed a test asset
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
        Comment comment = Comment.builder()
                .author("Reviewer")
                .content("Late review note")
                .timestampInSeconds(120.0) // Exceeds video duration of 60s
                .build();

        mockMvc.perform(post("/api/assets/" + seededAsset.getId() + "/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(comment)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.timestampInSeconds").value(60.0)) // Bounds to 60.0 (video duration)
                .andExpect(jsonPath("$.author").value("Reviewer"))
                .andExpect(jsonPath("$.content").value("Late review note"));
    }

    @Test
    public void testAddComment_BoundsTimestamp_WhenNegative() throws Exception {
        Comment comment = Comment.builder()
                .author("Reviewer")
                .content("Intro review note")
                .timestampInSeconds(-15.5) // Negative timestamp
                .build();

        mockMvc.perform(post("/api/assets/" + seededAsset.getId() + "/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(comment)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.timestampInSeconds").value(0.0)) // Bounds to 0.0
                .andExpect(jsonPath("$.author").value("Reviewer"));
    }
}
