package edu.sst.independentmakersmarketplace.dto;

import java.util.ArrayList;
import java.util.List;

public class SellerProfileResponse {

    private Long id;
    private String shopName;
    private String email;
    private String shopDescription;
    private List<String> tags;

    public SellerProfileResponse() {
    }

    public SellerProfileResponse(Long id, String shopName, String email, String shopDescription, List<String> tags) {
        this.id = id;
        this.shopName = shopName;
        this.email = email;
        this.shopDescription = shopDescription;
        this.tags = tags == null ? List.of() : new ArrayList<>(tags);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
        this.tags = tags == null ? List.of() : new ArrayList<>(tags);
    }
}
