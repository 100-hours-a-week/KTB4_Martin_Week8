package com.homework4.workapi.repository;

import com.homework4.workapi.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface PostRepository extends JpaRepository<Post,Long> {
    @Query("select distinct p from Post p left join fetch p.user left join fetch p.attaches")
    List<Post> findAllWithUserAndAttaches();
}
