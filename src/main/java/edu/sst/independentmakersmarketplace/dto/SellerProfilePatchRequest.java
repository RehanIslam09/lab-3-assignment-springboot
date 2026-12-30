package edu.sst.independentmakersmarketplace.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

@ValidSellerProfilePatch
public class SellerProfilePatchRequest {

    private String shopName;

    @JsonIgnore
    private boolean shopNameProvided;

    private String email;

    @JsonIgnore
    private boolean emailProvided;

    private String shopDescription;

    @JsonIgnore
    private boolean shopDescriptionProvided;

    @Size(max = 10, message = "At most 10 category tags are allowed")
    private List<
        @NotNull(message = "Tag must not be null")
        @NotBlank(message = "Tag must not be blank")
        @TrimmedSize(min = 1, max = 40, message = "Tag must be between 1 and 40 characters after trimming")
        String> tags;

    @JsonIgnore
    private boolean tagsProvided;

    public SellerProfilePatchRequest() {
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
        this.shopNameProvided = true;
    }

    @JsonIgnore
    public boolean isShopNameProvided() {
        return shopNameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    @JsonIgnore
    public boolean isEmailProvided() {
        return emailProvided;
    }

    public String getShopDescription() {
        return shopDescription;
    }

    public void setShopDescription(String shopDescription) {
        this.shopDescription = shopDescription;
        this.shopDescriptionProvided = true;
    }

    @JsonIgnore
    public boolean isShopDescriptionProvided() {
        return shopDescriptionProvided;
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
}
