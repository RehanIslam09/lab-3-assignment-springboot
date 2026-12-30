package edu.sst.independentmakersmarketplace.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(
    name = "seller_profiles",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_seller_profiles_normalized_email", columnNames = "normalized_email")
    }
)
public class SellerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shop_name", nullable = false, length = 100)
    private String shopName;

    @Column(name = "email", nullable = false, length = 254)
    private String email;

    @Column(name = "normalized_email", nullable = false, length = 254)
    private String normalizedEmail;

    @Column(name = "shop_description", nullable = false, length = 1000)
    private String shopDescription;

    @ElementCollection(fetch = FetchType.LAZY)
    @BatchSize(size = 50)
    @CollectionTable(
        name = "seller_profile_tags",
        joinColumns = @JoinColumn(name = "seller_profile_id")
    )
    @OrderColumn(name = "tag_order")
    @Column(name = "tag", nullable = false, length = 40)
    private List<String> tags = new ArrayList<>();

    public SellerProfile() {
    }

    public SellerProfile(String shopName, String email, String shopDescription, List<String> tags) {
        this.shopName = shopName;
        setEmail(email);
        this.shopDescription = shopDescription;
        setTags(tags);
    }

    @PrePersist
    @PreUpdate
    private void syncNormalizedEmail() {
        if (this.email != null) {
            this.email = this.email.trim();
            this.normalizedEmail = this.email.toLowerCase(Locale.ROOT);
        }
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
        if (email != null) {
            this.email = email.trim();
            this.normalizedEmail = this.email.toLowerCase(Locale.ROOT);
        } else {
            this.email = null;
            this.normalizedEmail = null;
        }
    }

    public String getNormalizedEmail() {
        return normalizedEmail;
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
        this.tags.clear();
        if (tags != null) {
            this.tags.addAll(tags);
        }
    }
}
