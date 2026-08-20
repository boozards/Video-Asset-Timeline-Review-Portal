package com.adobe.dva.reviewportal.repository;

import com.adobe.dva.reviewportal.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByVideoAssetIdOrderByTimestampInSecondsAsc(Long videoAssetId);
}
