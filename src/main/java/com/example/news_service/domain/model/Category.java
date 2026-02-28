package com.example.news_service.domain.model;
import com.example.news_service.domain.exception.DomainException;
import lombok.Getter;

/**
 * Category domain entity
 * Represents a category for organizing articles
 */
@Getter
public class Category extends BaseEntity {

    private String name;
    private String slug;
    private String description;
    private Long parentId;
    private Integer displayOrder;
    private boolean active;

    // Private constructor
    private Category() {
        super();
        this.active = true;
        this.displayOrder = 0;
    }

    /**
     * Factory method to create a new category
     */
    public static Category create(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        category.slug = generateSlug(name);
        return category;
    }

    /**
     * Factory method to create a subcategory
     */
    public static Category createSubCategory(String name, String description, Long parentId) {
        Category category = create(name, description);
        category.parentId = parentId;
        return category;
    }

    // Business logic methods

    public void setName(String name) {
        validateName(name);
        this.name = name;
        this.slug = generateSlug(name);
        markAsUpdated();
    }

    public void setDescription(String description) {
        if (description != null && description.length() > 500) {
            throw new DomainException("Description cannot exceed 500 characters");
        }
        this.description = description;
        markAsUpdated();
    }

    public void setDisplayOrder(Integer order) {
        if (order != null && order < 0) {
            throw new DomainException("Display order cannot be negative");
        }
        this.displayOrder = order;
        markAsUpdated();
    }

    public void activate() {
        this.active = true;
        markAsUpdated();
    }

    public void deactivate() {
        this.active = false;
        markAsUpdated();
    }

    public boolean isRootCategory() {
        return this.parentId == null;
    }

    // Validation methods

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new DomainException("Category name cannot be empty");
        }
        if (name.length() < 2 || name.length() > 100) {
            throw new DomainException("Category name must be between 2 and 100 characters");
        }
    }

    /**
     * Generate URL-friendly slug from name
     */
    private static String generateSlug(String name) {
        if (name == null) return null;

        return name.toLowerCase()
                .replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a")
                .replaceAll("[èéẹẻẽêềếệểễ]", "e")
                .replaceAll("[ìíịỉĩ]", "i")
                .replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o")
                .replaceAll("[ùúụủũưừứựửữ]", "u")
                .replaceAll("[ỳýỵỷỹ]", "y")
                .replaceAll("[đ]", "d")
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", slug='" + slug + '\'' +
                ", active=" + active +
                '}';
    }
}