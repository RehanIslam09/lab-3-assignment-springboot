package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public class ProductReplaceRequest {

    @NotBlank(message = "Product name is required")
    @TrimmedSize(min = 2, max = 100, message = "Product name must be between 2 and 100 characters after trimming")
    private String name;

    @NotBlank(message = "Product description is required")
    @TrimmedSize(min = 5, max = 1000, message = "Product description must be between 5 and 1000 characters after trimming")
    private String description;

    @NotNull(message = "Category tags are required")
    @Size(max = 10, message = "At most 10 category tags are allowed")
    private List<
        @NotNull(message = "Tag must not be null")
        @NotBlank(message = "Tag must not be blank")
        @TrimmedSize(min = 1, max = 40, message = "Tag must be between 1 and 40 characters after trimming")
        String> tags;

    @NotNull(message = "Owner ID is required")
    @Positive(message = "Owner ID must be a positive integer")
    private Long ownerId;

    public ProductReplaceRequest() {
    }

    public ProductReplaceRequest(String name, String description, List<String> tags, Long ownerId) {
        this.name = name;
        this.description = description;
        this.tags = tags;
        this.ownerId = ownerId;
    }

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

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
