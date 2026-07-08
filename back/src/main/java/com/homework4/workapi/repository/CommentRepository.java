package com.homework4.workapi.repository;

import com.homework4.workapi.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    @Query("select c from Comment c join fetch c.user where c.post.id = :postId")
    List<Comment> findByPostIdWithUser(@Param("postId") Long postId);
    int countByPost_Id(Long postId);
}
