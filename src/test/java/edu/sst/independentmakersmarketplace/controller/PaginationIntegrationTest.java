package edu.sst.independentmakersmarketplace.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PaginationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SellerProfileRepository sellerProfileRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        sellerProfileRepository.deleteAll();
    }

    @Test
    void emptyDatabaseReturnsZeroTotalsAndBothFirstAndLastTrueAcrossAllFiveRoutes() throws Exception {
        SellerProfile emptyOwner = sellerProfileRepository.saveAndFlush(
            new SellerProfile("Solo Studio", "solo@example.com", "Empty studio listings.", List.of("metal"))
        );

        // by-owner route with 0 products
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", emptyOwner.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(0)))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(10))
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.totalPages").value(0))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.last").value(true));

        // Out-of-range page on empty search still returns first=true, last=true
        mockMvc.perform(get("/api/profiles/search").param("tag", "ceramics").param("page", "2").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(0)))
            .andExpect(jsonPath("$.page").value(2))
            .andExpect(jsonPath("$.size").value(5))
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.totalPages").value(0))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/listings/search").param("tag", "ceramics"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(0)))
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.totalPages").value(0))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.last").value(true));

        // Clean profiles and verify /api/profiles and /api/listings when completely empty
        sellerProfileRepository.deleteAll();

        mockMvc.perform(get("/api/profiles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(0)))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(10))
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.totalPages").value(0))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/listings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(0)))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(10))
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.totalPages").value(0))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void allFivePaginatedRoutesReturnSortedPagesMetadataAndOutOfRangeEmptyPages() throws Exception {
        List<SellerProfile> profiles = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            List<String> tags = i <= 7 ? List.of("ceramics", "clay") : List.of("woodwork");
            profiles.add(sellerProfileRepository.saveAndFlush(
                new SellerProfile(
                    "Maker " + String.format("%02d", i),
                    "maker" + i + "@example.com",
                    "Workshop description number " + i,
                    tags
                )
            ));
        }

        SellerProfile mainOwner = profiles.get(0);
        for (int i = 1; i <= 12; i++) {
            SellerProfile owner = i <= 7 ? mainOwner : profiles.get(1);
            List<String> tags = i <= 5 ? List.of("ceramics") : List.of("woodwork");
            productRepository.saveAndFlush(
                new Product(
                    "Item " + String.format("%02d", i),
                    "Handcrafted listing description " + i,
                    tags,
                    owner
                )
            );
        }

        // 1. GET /api/profiles default page=0, size=10 -> 10 of 12
        mockMvc.perform(get("/api/profiles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(10)))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(10))
            .andExpect(jsonPath("$.totalElements").value(12))
            .andExpect(jsonPath("$.totalPages").value(2))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.last").value(false))
            .andExpect(jsonPath("$.content[0].shopName").value("Maker 01"))
            .andExpect(jsonPath("$.content[9].shopName").value("Maker 10"));

        // Second page + out-of-range page
        mockMvc.perform(get("/api/profiles").param("page", "1").param("size", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.first").value(false))
            .andExpect(jsonPath("$.last").value(true))
            .andExpect(jsonPath("$.content[0].shopName").value("Maker 11"))
            .andExpect(jsonPath("$.content[1].shopName").value("Maker 12"));

        mockMvc.perform(get("/api/profiles").param("page", "5").param("size", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(0)))
            .andExpect(jsonPath("$.totalElements").value(12))
            .andExpect(jsonPath("$.totalPages").value(2))
            .andExpect(jsonPath("$.first").value(false))
            .andExpect(jsonPath("$.last").value(true));

        // 2. GET /api/profiles/search?tag=ceramics&page=1&size=3 -> 7 total, page 1 has 3
        mockMvc.perform(get("/api/profiles/search").param("tag", "ceramics").param("page", "1").param("size", "3"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(3)))
            .andExpect(jsonPath("$.page").value(1))
            .andExpect(jsonPath("$.size").value(3))
            .andExpect(jsonPath("$.totalElements").value(7))
            .andExpect(jsonPath("$.totalPages").value(3))
            .andExpect(jsonPath("$.first").value(false))
            .andExpect(jsonPath("$.last").value(false))
            .andExpect(jsonPath("$.content[0].shopName").value("Maker 04"));

        // 3. GET /api/listings default pagination
        mockMvc.perform(get("/api/listings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(10)))
            .andExpect(jsonPath("$.totalElements").value(12))
            .andExpect(jsonPath("$.totalPages").value(2))
            .andExpect(jsonPath("$.content[0].name").value("Item 01"));

        // 4. GET /api/listings/search?tag=ceramics&page=1&size=2 -> 5 total, page 1 has 2
        mockMvc.perform(get("/api/listings/search").param("tag", "ceramics").param("page", "1").param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.totalElements").value(5))
            .andExpect(jsonPath("$.totalPages").value(3))
            .andExpect(jsonPath("$.first").value(false))
            .andExpect(jsonPath("$.last").value(false))
            .andExpect(jsonPath("$.content[0].name").value("Item 03"));

        // 5. GET /api/listings/by-owner/{ownerId}?page=1&size=4 -> 7 total, page 1 has 3
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", mainOwner.getId())
                .param("page", "1")
                .param("size", "4"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(3)))
            .andExpect(jsonPath("$.totalElements").value(7))
            .andExpect(jsonPath("$.totalPages").value(2))
            .andExpect(jsonPath("$.first").value(false))
            .andExpect(jsonPath("$.last").value(true))
            .andExpect(jsonPath("$.content[0].name").value("Item 05"));
    }

    @Test
    void invalidPaginationBoundsReturn400AcrossCollectionRoutes() throws Exception {
        mockMvc.perform(get("/api/profiles").param("page", "-1"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.page").exists());

        mockMvc.perform(get("/api/profiles").param("size", "0"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.size").exists());

        mockMvc.perform(get("/api/listings").param("size", "101"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.size").exists());

        mockMvc.perform(get("/api/listings/search").param("tag", "ceramics").param("page", "-2").param("size", "150"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.page").exists())
            .andExpect(jsonPath("$.errors.size").exists());
    }
}
