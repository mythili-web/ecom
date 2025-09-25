package com.ecom.service.dto;

import com.ecom.domain.enumeration.CategoryType;
import java.io.Serializable;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * A DTO for creating a {@link com.ecom.domain.Category} entity.
 */
public class CreateCategoryRequestDTO implements Serializable {

    @NotNull(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @NotNull(message = "Description is required")
    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;

    private String image;

    @NotNull(message = "Active status is required")
    private Boolean isActive;

    @NotNull(message = "Category type is required")
    private CategoryType categoryType;

    private Long parentCategoryId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public CategoryType getCategoryType() {
        return categoryType;
    }

    public void setCategoryType(CategoryType categoryType) {
        this.categoryType = categoryType;
    }

    public Long getParentCategoryId() {
        return parentCategoryId;
    }

    public void setParentCategoryId(Long parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }

    @Override
    public String toString() {
        return (
            "CreateCategoryRequestDTO{" +
            "name='" +
            name +
            '\'' +
            ", description='" +
            description +
            '\'' +
            ", image='" +
            image +
            '\'' +
            ", isActive=" +
            isActive +
            ", categoryType=" +
            categoryType +
            ", parentCategoryId=" +
            parentCategoryId +
            '}'
        );
    }
}
