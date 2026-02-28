package com.example.news_service.infrastructure.persistence.adapter;

import com.example.news_service.domain.model.User;
import com.example.news_service.domain.model.UserStatus;
import com.example.news_service.domain.repository.Page;
import com.example.news_service.domain.repository.PageImpl;
import com.example.news_service.domain.repository.Pageable;
import com.example.news_service.domain.repository.UserRepository;
import com.example.news_service.infrastructure.persistence.jpa.entity.UserEntity;
import com.example.news_service.infrastructure.persistence.jpa.mapper.EntityMapper;
import com.example.news_service.infrastructure.persistence.jpa.repository.JpaUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Adapter that implements UserRepository using JPA
 */
@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final JpaUserRepository jpaRepository;
    private final EntityMapper entityMapper;

    @Override
    public User save(User user) {
        UserEntity entity;
        if (user.getId() == null) {
            entity = entityMapper.toEntity(user);
        } else {
            entity = jpaRepository.findById(user.getId())
                    .orElseGet(() -> entityMapper.toEntity(user));
            entityMapper.updateEntity(entity, user);
        }

        UserEntity saved = jpaRepository.save(entity);
        return entityMapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id)
                .map(entityMapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jpaRepository.findByUsername(username)
                .map(entityMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email)
                .map(entityMapper::toDomain);
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        var springPageable = toSpringPageable(pageable);
        var page = jpaRepository.findAll(springPageable);

        return new PageImpl<>(
                page.getContent().stream()
                        .map(entityMapper::toDomain)
                        .collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Override
    public Page<User> findByStatus(UserStatus status, Pageable pageable) {
        var springPageable = toSpringPageable(pageable);
        UserStatus statusEntity = UserStatus.valueOf(status.name());
        var page = jpaRepository.findByStatus(statusEntity, springPageable);

        return new PageImpl<>(
                page.getContent().stream()
                        .map(entityMapper::toDomain)
                        .collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByUsername(String username) {
        return jpaRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    private org.springframework.data.domain.Pageable toSpringPageable(Pageable pageable) {
        return org.springframework.data.domain.PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize());
    }
}