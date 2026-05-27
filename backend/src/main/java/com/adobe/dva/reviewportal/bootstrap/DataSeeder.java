package com.adobe.dva.reviewportal.bootstrap;

import com.adobe.dva.reviewportal.model.*;
import com.adobe.dva.reviewportal.repository.CommentRepository;
import com.adobe.dva.reviewportal.repository.VideoAssetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final VideoAssetRepository assetRepository;
    private final CommentRepository commentRepository;

    public DataSeeder(VideoAssetRepository assetRepository, CommentRepository commentRepository) {
        this.assetRepository = assetRepository;
        this.commentRepository = commentRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (assetRepository.count() > 0) {
            log.info("Database already seeded with video assets.");
            return;
        }

        log.info("Seeding database with default video assets and reviews...");

        // 1. Seed Asset 1: Sintel Cinematic Trailer (Hosted on W3.org - extremely fast)
        VideoAsset asset1 = VideoAsset.builder()
                .name("Sintel Cinematic Trailer")
                .description("Open-source cinematic project by the Blender Foundation. Review lighting, audio levels, and visual transitions.")
                .videoUrl("https://media.w3.org/2010/05/sintel/trailer_hd.mp4") // Universally unblocked W3.org CDN
                .thumbnailUrl("https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=400&q=80")
                .durationInSeconds(52.0)
                .status(AssetStatus.READY)
                .createdAt(LocalDateTime.now().minusDays(2))
                .build();
        VideoAsset savedAsset1 = assetRepository.save(asset1);

        // Seed Comments for Asset 1
        commentRepository.save(Comment.builder()
                .videoAsset(savedAsset1)
                .author("Lead Colorist")
                .content("Color grading in this opening landscape looks breathtaking, but could use a tiny bit more contrast.")
                .timestampInSeconds(4.5)
                .createdAt(LocalDateTime.now().minusDays(2).plusHours(1))
                .build());

        commentRepository.save(Comment.builder()
                .videoAsset(savedAsset1)
                .author("Audio Designer")
                .content("The foley sound of footsteps is slightly out of sync here. Shift it forward 3 frames.")
                .timestampInSeconds(12.2)
                .createdAt(LocalDateTime.now().minusDays(2).plusHours(2))
                .build());

        commentRepository.save(Comment.builder()
                .videoAsset(savedAsset1)
                .author("VFX Supervisor")
                .content("Ensure the title overlay has a smooth 1-second fade out transition.")
                .timestampInSeconds(22.8)
                .createdAt(LocalDateTime.now().minusDays(2).plusHours(3))
                .build());

        // 2. Seed Asset 2: Big Buck Bunny (Hosted on W3Schools - tiny and loads instantly!)
        VideoAsset asset2 = VideoAsset.builder()
                .name("Big Buck Bunny Classic")
                .description("Blender Foundation animated short movie. Tiny 2MB file, buffers instantly!")
                .videoUrl("https://www.w3schools.com/html/mov_bbb.mp4") // Universally supported W3Schools tiny test clip
                .thumbnailUrl("https://images.unsplash.com/photo-1509281373149-e957c6296406?w=400&q=80")
                .durationInSeconds(10.0) // 10s clip
                .status(AssetStatus.READY)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();
        VideoAsset savedAsset2 = assetRepository.save(asset2);

        commentRepository.save(Comment.builder()
                .videoAsset(savedAsset2)
                .author("Animation Lead")
                .content("Look at the secondary motion on the rabbit's ears. Incredible fluid motion!")
                .timestampInSeconds(4.5)
                .createdAt(LocalDateTime.now().minusDays(1).plusHours(2))
                .build());

        // 3. Seed Asset 3: W3Schools Movie Clip (Instant Load)
        VideoAsset asset3 = VideoAsset.builder()
                .name("Standard Playback Test Video")
                .description("A standard tiny placeholder movie clip that is universally supported on all clients.")
                .videoUrl("https://www.w3schools.com/html/movie.mp4") // Universal lightweight clip
                .thumbnailUrl("https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=400&q=80")
                .durationInSeconds(12.0)
                .status(AssetStatus.READY)
                .createdAt(LocalDateTime.now().minusHours(12))
                .build();
        assetRepository.save(asset3);

        log.info("Database seeding successfully completed.");
    }
}
