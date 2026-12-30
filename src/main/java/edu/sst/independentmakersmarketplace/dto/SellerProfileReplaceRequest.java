package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public class SellerProfileReplaceRequest {

    @NotBlank(message = "Shop name is required")
    @TrimmedSize(min = 2, max = 100, message = "Shop name must be between 2 and 100 characters after trimming")
    private String shopName;

    @NotBlank(message = "Contact email is required")
    @Email(
        regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$",
        message = "Contact email must be a valid email address"
    )
    @Size(max = 254, message = "Contact email must not exceed 254 characters")
    private String email;

    @NotBlank(message = "Shop description is required")
    @TrimmedSize(min = 5, max = 1000, message = "Shop description must be between 5 and 1000 characters after trimming")
    private String shopDescription;

    @NotNull(message = "Category tags are required")
    @Size(max = 10, message = "At most 10 category tags are allowed")
    private List<
        @NotNull(message = "Tag must not be null")
        @NotBlank(message = "Tag must not be blank")
        @TrimmedSize(min = 1, max = 40, message = "Tag must be between 1 and 40 characters after trimming")
        String> tags;

    public SellerProfileReplaceRequest() {
    }

    public SellerProfileReplaceRequest(String shopName, String email, String shopDescription, List<String> tags) {
        this.shopName = shopName;
        this.email = email;
        this.shopDescription = shopDescription;
        this.tags = tags;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getShopDescription() {
        return shopDescription;
    }

    public void setShopDescription(String shopDescription) {
        this.shopDescription = shopDescription;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
