package com.example.news_service.infrastructure.persistence.jpa.repository;

import com.example.news_service.infrastructure.persistence.jpa.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaCategoryRepository extends JpaRepository<CategoryEntity, Long> {

    Optional<CategoryEntity> findBySlug(String slug);

    List<CategoryEntity> findAllByActiveTrue();

    List<CategoryEntity> findByParentIdIsNull();

    List<CategoryEntity> findByParentId(Long parentId);

    boolean existsBySlug(String slug);

    boolean existsByName(String name);
}