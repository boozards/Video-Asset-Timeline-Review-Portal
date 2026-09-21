package com.adobe.dva.reviewportal.bootstrap;

import com.adobe.dva.reviewportal.model.AssetStatus;
import com.adobe.dva.reviewportal.model.Comment;
import com.adobe.dva.reviewportal.model.VideoAsset;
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
    public void run(String... args) {
        if (assetRepository.count() > 0) {
            return;
        }

        log.info("Populating initial sample review projects...");

        VideoAsset sintel = VideoAsset.builder()
                .name("Sintel Cinematic Trailer")
                .description("Open-source animated project. Review color balance, foley sync, and visual transitions.")
                .videoUrl("https://media.w3.org/2010/05/sintel/trailer_hd.mp4")
                .thumbnailUrl("https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=400&q=80")
                .durationInSeconds(52.0)
                .status(AssetStatus.READY)
                .createdAt(LocalDateTime.now().minusDays(2))
                .build();
        VideoAsset savedSintel = assetRepository.save(sintel);

        commentRepository.save(Comment.builder()
                .videoAsset(savedSintel)
                .author("Alex M.")
                .content("Opening wide shot looks great, but let's push contrast slightly in the shadows.")
                .timestampInSeconds(4.5)
                .createdAt(LocalDateTime.now().minusDays(2).plusHours(1))
                .build());

        commentRepository.save(Comment.builder()
                .videoAsset(savedSintel)
                .author("Sarah K.")
                .content("Footstep foley is roughly 3 frames early right here.")
                .timestampInSeconds(12.2)
                .createdAt(LocalDateTime.now().minusDays(2).plusHours(2))
                .build());

        commentRepository.save(Comment.builder()
                .videoAsset(savedSintel)
                .author("Marcus R.")
                .content("Title card needs a 1-second fade out transition instead of hard cut.")
                .timestampInSeconds(22.8)
                .createdAt(LocalDateTime.now().minusDays(2).plusHours(3))
                .build());

        VideoAsset bunny = VideoAsset.builder()
                .name("Big Buck Bunny Sequence")
                .description("Sample animated short test clip.")
                .videoUrl("https://www.w3schools.com/html/mov_bbb.mp4")
                .thumbnailUrl("https://images.unsplash.com/photo-1509281373149-e957c6296406?w=400&q=80")
                .durationInSeconds(10.0)
                .status(AssetStatus.READY)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();
        VideoAsset savedBunny = assetRepository.save(bunny);

        commentRepository.save(Comment.builder()
                .videoAsset(savedBunny)
                .author("David T.")
                .content("Ear physics look clean on the jump.")
                .timestampInSeconds(4.5)
                .createdAt(LocalDateTime.now().minusDays(1).plusHours(2))
                .build());

        VideoAsset promo = VideoAsset.builder()
                .name("Commercial Cut - Short Form")
                .description("Lightweight promotional test cut.")
                .videoUrl("https://www.w3schools.com/html/movie.mp4")
                .thumbnailUrl("https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=400&q=80")
                .durationInSeconds(12.0)
                .status(AssetStatus.READY)
                .createdAt(LocalDateTime.now().minusHours(12))
                .build();
        assetRepository.save(promo);
    }
}
