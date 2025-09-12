package com.ecom.service.dto;

import java.util.List;

public class HomeCategoryDTO {

    private Long id;
    private String name;
    private List<SubCategoryDTO> subcategories;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<SubCategoryDTO> getSubcategories() {
        return subcategories;
    }

    public void setSubcategories(List<SubCategoryDTO> subcategories) {
        this.subcategories = subcategories;
    }
}
