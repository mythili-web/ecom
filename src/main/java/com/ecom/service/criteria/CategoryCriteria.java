package com.ecom.service.criteria;

import com.ecom.domain.enumeration.CategoryType;
import com.ecom.domain.enumeration.StatusType;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.Category} entity. This class is used
 * in {@link com.ecom.web.rest.CategoryResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /categories?id.greaterThan=5&name.contains=something&isActive.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CategoryCriteria implements Serializable, Criteria {

    /**
     * Class for filtering CategoryType
     */
    public static class CategoryTypeFilter extends Filter<CategoryType> {

        public CategoryTypeFilter() {}

        public CategoryTypeFilter(CategoryTypeFilter filter) {
            super(filter);
        }

        @Override
        public CategoryTypeFilter copy() {
            return new CategoryTypeFilter(this);
        }
    }

    /**
     * Class for filtering StatusType
     */
    public static class StatusTypeFilter extends Filter<StatusType> {

        public StatusTypeFilter() {}

        public StatusTypeFilter(StatusTypeFilter filter) {
            super(filter);
        }

        @Override
        public StatusTypeFilter copy() {
            return new StatusTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter name;

    private StringFilter description;

    private StringFilter slug;

    private StringFilter image;

    private StringFilter icon;

    private BooleanFilter isActive;

    private IntegerFilter sortOrder;

    private StringFilter metaTitle;

    private StringFilter metaDescription;

    private StringFilter metaKeywords;

    private IntegerFilter level;

    private StringFilter path;

    private CategoryTypeFilter categoryType;

    private StatusTypeFilter status;

    private InstantFilter createdDate;

    private InstantFilter modifiedDate;

    private LongFilter createdById;

    private LongFilter modifiedById;

    private LongFilter parentId;

    private StringFilter parentName;

    private Boolean distinct;

    public CategoryCriteria() {}

    public CategoryCriteria(CategoryCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.name = other.name == null ? null : other.name.copy();
        this.description = other.description == null ? null : other.description.copy();
        this.slug = other.slug == null ? null : other.slug.copy();
        this.image = other.image == null ? null : other.image.copy();
        this.icon = other.icon == null ? null : other.icon.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.sortOrder = other.sortOrder == null ? null : other.sortOrder.copy();
        this.metaTitle = other.metaTitle == null ? null : other.metaTitle.copy();
        this.metaDescription = other.metaDescription == null ? null : other.metaDescription.copy();
        this.metaKeywords = other.metaKeywords == null ? null : other.metaKeywords.copy();
        this.level = other.level == null ? null : other.level.copy();
        this.path = other.path == null ? null : other.path.copy();
        this.categoryType = other.categoryType == null ? null : other.categoryType.copy();
        this.status = other.status == null ? null : other.status.copy();
        this.createdDate = other.createdDate == null ? null : other.createdDate.copy();
        this.modifiedDate = other.modifiedDate == null ? null : other.modifiedDate.copy();
        this.createdById = other.createdById == null ? null : other.createdById.copy();
        this.modifiedById = other.modifiedById == null ? null : other.modifiedById.copy();
        this.parentId = other.parentId == null ? null : other.parentId.copy();
        this.parentName = other.parentName == null ? null : other.parentName.copy();
        this.distinct = other.distinct;
    }

    @Override
    public CategoryCriteria copy() {
        return new CategoryCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public LongFilter id() {
        if (id == null) {
            id = new LongFilter();
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getName() {
        return name;
    }

    public StringFilter name() {
        if (name == null) {
            name = new StringFilter();
        }
        return name;
    }

    public void setName(StringFilter name) {
        this.name = name;
    }

    public StringFilter getDescription() {
        return description;
    }

    public StringFilter description() {
        if (description == null) {
            description = new StringFilter();
        }
        return description;
    }

    public void setDescription(StringFilter description) {
        this.description = description;
    }

    public StringFilter getSlug() {
        return slug;
    }

    public StringFilter slug() {
        if (slug == null) {
            slug = new StringFilter();
        }
        return slug;
    }

    public void setSlug(StringFilter slug) {
        this.slug = slug;
    }

    public StringFilter getImage() {
        return image;
    }

    public StringFilter image() {
        if (image == null) {
            image = new StringFilter();
        }
        return image;
    }

    public void setImage(StringFilter image) {
        this.image = image;
    }

    public StringFilter getIcon() {
        return icon;
    }

    public StringFilter icon() {
        if (icon == null) {
            icon = new StringFilter();
        }
        return icon;
    }

    public void setIcon(StringFilter icon) {
        this.icon = icon;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public BooleanFilter isActive() {
        if (isActive == null) {
            isActive = new BooleanFilter();
        }
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public IntegerFilter getSortOrder() {
        return sortOrder;
    }

    public IntegerFilter sortOrder() {
        if (sortOrder == null) {
            sortOrder = new IntegerFilter();
        }
        return sortOrder;
    }

    public void setSortOrder(IntegerFilter sortOrder) {
        this.sortOrder = sortOrder;
    }

    public StringFilter getMetaTitle() {
        return metaTitle;
    }

    public StringFilter metaTitle() {
        if (metaTitle == null) {
            metaTitle = new StringFilter();
        }
        return metaTitle;
    }

    public void setMetaTitle(StringFilter metaTitle) {
        this.metaTitle = metaTitle;
    }

    public StringFilter getMetaDescription() {
        return metaDescription;
    }

    public StringFilter metaDescription() {
        if (metaDescription == null) {
            metaDescription = new StringFilter();
        }
        return metaDescription;
    }

    public void setMetaDescription(StringFilter metaDescription) {
        this.metaDescription = metaDescription;
    }

    public StringFilter getMetaKeywords() {
        return metaKeywords;
    }

    public StringFilter metaKeywords() {
        if (metaKeywords == null) {
            metaKeywords = new StringFilter();
        }
        return metaKeywords;
    }

    public void setMetaKeywords(StringFilter metaKeywords) {
        this.metaKeywords = metaKeywords;
    }

    public IntegerFilter getLevel() {
        return level;
    }

    public IntegerFilter level() {
        if (level == null) {
            level = new IntegerFilter();
        }
        return level;
    }

    public void setLevel(IntegerFilter level) {
        this.level = level;
    }

    public StringFilter getPath() {
        return path;
    }

    public StringFilter path() {
        if (path == null) {
            path = new StringFilter();
        }
        return path;
    }

    public void setPath(StringFilter path) {
        this.path = path;
    }

    public CategoryTypeFilter getCategoryType() {
        return categoryType;
    }

    public CategoryTypeFilter categoryType() {
        if (categoryType == null) {
            categoryType = new CategoryTypeFilter();
        }
        return categoryType;
    }

    public void setCategoryType(CategoryTypeFilter categoryType) {
        this.categoryType = categoryType;
    }

    public StatusTypeFilter getStatus() {
        return status;
    }

    public StatusTypeFilter status() {
        if (status == null) {
            status = new StatusTypeFilter();
        }
        return status;
    }

    public void setStatus(StatusTypeFilter status) {
        this.status = status;
    }

    public InstantFilter getCreatedDate() {
        return createdDate;
    }

    public InstantFilter createdDate() {
        if (createdDate == null) {
            createdDate = new InstantFilter();
        }
        return createdDate;
    }

    public void setCreatedDate(InstantFilter createdDate) {
        this.createdDate = createdDate;
    }

    public InstantFilter getModifiedDate() {
        return modifiedDate;
    }

    public InstantFilter modifiedDate() {
        if (modifiedDate == null) {
            modifiedDate = new InstantFilter();
        }
        return modifiedDate;
    }

    public void setModifiedDate(InstantFilter modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public LongFilter getCreatedById() {
        return createdById;
    }

    public LongFilter createdById() {
        if (createdById == null) {
            createdById = new LongFilter();
        }
        return createdById;
    }

    public void setCreatedById(LongFilter createdById) {
        this.createdById = createdById;
    }

    public LongFilter getModifiedById() {
        return modifiedById;
    }

    public LongFilter modifiedById() {
        if (modifiedById == null) {
            modifiedById = new LongFilter();
        }
        return modifiedById;
    }

    public void setModifiedById(LongFilter modifiedById) {
        this.modifiedById = modifiedById;
    }

    public LongFilter getParentId() {
        return parentId;
    }

    public LongFilter parentId() {
        if (parentId == null) {
            parentId = new LongFilter();
        }
        return parentId;
    }

    public void setParentId(LongFilter parentId) {
        this.parentId = parentId;
    }

    public StringFilter getParentName() {
        return parentName;
    }

    public StringFilter parentName() {
        if (parentName == null) {
            parentName = new StringFilter();
        }
        return parentName;
    }

    public void setParentName(StringFilter parentName) {
        this.parentName = parentName;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final CategoryCriteria that = (CategoryCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(name, that.name) &&
            Objects.equals(description, that.description) &&
            Objects.equals(slug, that.slug) &&
            Objects.equals(image, that.image) &&
            Objects.equals(icon, that.icon) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(sortOrder, that.sortOrder) &&
            Objects.equals(metaTitle, that.metaTitle) &&
            Objects.equals(metaDescription, that.metaDescription) &&
            Objects.equals(metaKeywords, that.metaKeywords) &&
            Objects.equals(level, that.level) &&
            Objects.equals(path, that.path) &&
            Objects.equals(categoryType, that.categoryType) &&
            Objects.equals(status, that.status) &&
            Objects.equals(createdDate, that.createdDate) &&
            Objects.equals(modifiedDate, that.modifiedDate) &&
            Objects.equals(createdById, that.createdById) &&
            Objects.equals(modifiedById, that.modifiedById) &&
            Objects.equals(parentId, that.parentId) &&
            Objects.equals(parentName, that.parentName) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            name,
            description,
            slug,
            image,
            icon,
            isActive,
            sortOrder,
            metaTitle,
            metaDescription,
            metaKeywords,
            level,
            path,
            categoryType,
            status,
            createdDate,
            modifiedDate,
            createdById,
            modifiedById,
            parentId,
            parentName,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CategoryCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (name != null ? "name=" + name + ", " : "") +
            (description != null ? "description=" + description + ", " : "") +
            (slug != null ? "slug=" + slug + ", " : "") +
            (image != null ? "image=" + image + ", " : "") +
            (icon != null ? "icon=" + icon + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (sortOrder != null ? "sortOrder=" + sortOrder + ", " : "") +
            (metaTitle != null ? "metaTitle=" + metaTitle + ", " : "") +
            (metaDescription != null ? "metaDescription=" + metaDescription + ", " : "") +
            (metaKeywords != null ? "metaKeywords=" + metaKeywords + ", " : "") +
            (level != null ? "level=" + level + ", " : "") +
            (path != null ? "path=" + path + ", " : "") +
            (categoryType != null ? "categoryType=" + categoryType + ", " : "") +
            (status != null ? "status=" + status + ", " : "") +
            (createdDate != null ? "createdDate=" + createdDate + ", " : "") +
            (modifiedDate != null ? "modifiedDate=" + modifiedDate + ", " : "") +
            (createdById != null ? "createdById=" + createdById + ", " : "") +
            (modifiedById != null ? "modifiedById=" + modifiedById + ", " : "") +
            (parentId != null ? "parentId=" + parentId + ", " : "") +
            (parentName != null ? "parentName=" + parentName + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
