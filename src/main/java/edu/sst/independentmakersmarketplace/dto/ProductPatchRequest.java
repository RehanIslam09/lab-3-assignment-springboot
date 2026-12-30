package edu.sst.independentmakersmarketplace.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

@ValidProductPatch
public class ProductPatchRequest {

    private String name;

    @JsonIgnore
    private boolean nameProvided;

    private String description;

    @JsonIgnore
    private boolean descriptionProvided;

    @Size(max = 10, message = "At most 10 category tags are allowed")
    private List<
        @NotNull(message = "Tag must not be null")
        @NotBlank(message = "Tag must not be blank")
        @TrimmedSize(min = 1, max = 40, message = "Tag must be between 1 and 40 characters after trimming")
        String> tags;

    @JsonIgnore
    private boolean tagsProvided;

    private Long ownerId;

    @JsonIgnore
    private boolean ownerIdProvided;

    public ProductPatchRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    @JsonIgnore
    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    @JsonIgnore
    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
        this.tagsProvided = true;
    }

    @JsonIgnore
    public boolean isTagsProvided() {
        return tagsProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    @JsonIgnore
    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }
}
