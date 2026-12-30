package edu.sst.independentmakersmarketplace.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class SellerProfileControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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
    void createAndFindByIdSucceedWithTrimmedValues() throws Exception {
        String body = """
            {
              "shopName": "  Clay & Kiln Studio  ",
              "email": "ClayStudio@Example.com",
              "shopDescription": "  Handmade stoneware mugs and bowls.  ",
              "tags": ["  ceramics  ", "pottery"]
            }
            """;

        MvcResult createResult = mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.shopName").value("Clay & Kiln Studio"))
            .andExpect(jsonPath("$.email").value("ClayStudio@Example.com"))
            .andExpect(jsonPath("$.shopDescription").value("Handmade stoneware mugs and bowls."))
            .andExpect(jsonPath("$.tags", contains("ceramics", "pottery")))
            .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long id = created.get("id").asLong();

        mockMvc.perform(get("/api/profiles/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.shopName").value("Clay & Kiln Studio"))
            .andExpect(jsonPath("$.email").value("ClayStudio@Example.com"));
    }

    @Test
    void findByIdReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/api/profiles/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.path").value("/api/profiles/99999"))
            .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void replaceUpdatesAllFieldsAndAllowsKeepingOwnEmailIgnoringCase() throws Exception {
        SellerProfile saved = sellerProfileRepository.saveAndFlush(
            new SellerProfile("Old Shop", "owner@Example.com", "Original shop description.", List.of("woodwork"))
        );

        String replaceBody = """
            {
              "shopName": "Updated Wood Studio",
              "email": "OWNER@example.com",
              "shopDescription": "Hand-carved walnut kitchenware and spoons.",
              "tags": ["woodwork", "kitchen"]
            }
            """;

        mockMvc.perform(put("/api/profiles/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(replaceBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(saved.getId()))
            .andExpect(jsonPath("$.shopName").value("Updated Wood Studio"))
            .andExpect(jsonPath("$.email").value("OWNER@example.com"))
            .andExpect(jsonPath("$.shopDescription").value("Hand-carved walnut kitchenware and spoons."))
            .andExpect(jsonPath("$.tags", contains("woodwork", "kitchen")));
    }

    @Test
    void patchPreservesOmittedFieldsAndSupportsEmptyPatchAndTagClearing() throws Exception {
        SellerProfile saved = sellerProfileRepository.saveAndFlush(
            new SellerProfile("Loom Craft", "loom@example.com", "Woven textiles and throws.", List.of("textiles", "weaving"))
        );

        // Empty JSON object is a valid no-op
        mockMvc.perform(patch("/api/profiles/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.shopName").value("Loom Craft"))
            .andExpect(jsonPath("$.email").value("loom@example.com"))
            .andExpect(jsonPath("$.shopDescription").value("Woven textiles and throws."))
            .andExpect(jsonPath("$.tags", contains("textiles", "weaving")));

        // Partial update preserves omitted fields
        mockMvc.perform(patch("/api/profiles/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"shopName": "Loom & Thread Studio"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.shopName").value("Loom & Thread Studio"))
            .andExpect(jsonPath("$.email").value("loom@example.com"))
            .andExpect(jsonPath("$.shopDescription").value("Woven textiles and throws."))
            .andExpect(jsonPath("$.tags", contains("textiles", "weaving")));

        // Empty tags array clears existing tags
        mockMvc.perform(patch("/api/profiles/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"tags": []}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tags", hasSize(0)))
            .andExpect(jsonPath("$.shopName").value("Loom & Thread Studio"));
    }

    @Test
    void patchRejectsExplicitNullValuesAndLeavesDatabaseUnchanged() throws Exception {
        SellerProfile saved = sellerProfileRepository.saveAndFlush(
            new SellerProfile("Glass Works", "glass@example.com", "Blown glass vases and bowls.", List.of("glass"))
        );

        String invalidPatch = """
            {
              "shopName": null,
              "email": null,
              "shopDescription": null,
              "tags": null
            }
            """;

        mockMvc.perform(patch("/api/profiles/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidPatch))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors.shopName").exists())
            .andExpect(jsonPath("$.errors.email").exists())
            .andExpect(jsonPath("$.errors.shopDescription").exists())
            .andExpect(jsonPath("$.errors.tags").exists());

        SellerProfile reloaded = sellerProfileRepository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getShopName()).isEqualTo("Glass Works");
        assertThat(reloaded.getEmail()).isEqualTo("glass@example.com");
        assertThat(reloaded.getShopDescription()).isEqualTo("Blown glass vases and bowls.");
    }

    @Test
    void createRejectsInvalidFieldsWithFieldLevelErrors() throws Exception {
        String tooLongTag = "a".repeat(41);
        String invalidBody = """
            {
              "shopName": "  A  ",
              "email": "not-an-email",
              "shopDescription": "  hi ",
              "tags": ["valid", "   ", "%s"]
            }
            """.formatted(tooLongTag);

        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.path").value("/api/profiles"))
            .andExpect(jsonPath("$.errors.shopName").exists())
            .andExpect(jsonPath("$.errors.email").exists())
            .andExpect(jsonPath("$.errors.shopDescription").exists())
            .andExpect(jsonPath("$.errors['tags[1]']").exists())
            .andExpect(jsonPath("$.errors['tags[2]']").exists());
    }

    @Test
    void createRejectsMoreThanTenTagsAndNullTagsArray() throws Exception {
        String elevenTagsBody = """
            {
              "shopName": "Eleven Tags Shop",
              "email": "eleven@example.com",
              "shopDescription": "Selling handmade ceramic wares.",
              "tags": ["t1","t2","t3","t4","t5","t6","t7","t8","t9","t10","t11"]
            }
            """;

        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(elevenTagsBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.tags").exists());

        String nullTagsBody = """
            {
              "shopName": "No Tags Array Shop",
              "email": "notags@example.com",
              "shopDescription": "Selling handmade ceramic wares.",
              "tags": null
            }
            """;

        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(nullTagsBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.tags").exists());
    }

    @Test
    void duplicateEmailIsRejectedCaseInsensitivelyOnCreateReplaceAndPatch() throws Exception {
        SellerProfile first = sellerProfileRepository.saveAndFlush(
            new SellerProfile("First Shop", "Maker@Example.com", "Handmade ceramic mugs.", List.of("ceramics"))
        );
        SellerProfile second = sellerProfileRepository.saveAndFlush(
            new SellerProfile("Second Shop", "second@example.com", "Handmade wooden spoons.", List.of("wood"))
        );

        // Duplicate on POST (case-insensitive)
        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "shopName": "Duplicate Shop",
                      "email": "maker@example.com",
                      "shopDescription": "Another studio description.",
                      "tags": ["ceramics"]
                    }
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.errors").isEmpty());

        // Duplicate on PUT leaves second profile unchanged
        mockMvc.perform(put("/api/profiles/{id}", second.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "shopName": "Changed Name",
                      "email": "MAKER@EXAMPLE.COM",
                      "shopDescription": "Changed description here.",
                      "tags": ["clay"]
                    }
                    """))
            .andExpect(status().isConflict());

        SellerProfile reloadedSecond = sellerProfileRepository.findById(second.getId()).orElseThrow();
        assertThat(reloadedSecond.getShopName()).isEqualTo("Second Shop");
        assertThat(reloadedSecond.getEmail()).isEqualTo("second@example.com");

        // Duplicate on PATCH leaves second profile unchanged
        mockMvc.perform(patch("/api/profiles/{id}", second.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "shopName": "Patched Name",
                      "email": "maker@EXAMPLE.com"
                    }
                    """))
            .andExpect(status().isConflict());

        SellerProfile reloadedAfterPatch = sellerProfileRepository.findById(second.getId()).orElseThrow();
        assertThat(reloadedAfterPatch.getShopName()).isEqualTo("Second Shop");
        assertThat(reloadedAfterPatch.getEmail()).isEqualTo("second@example.com");
        assertThat(first.getId()).isNotNull();
    }

    @Test
    void searchByTagReturnsDistinctMatchesAndEmptyPageForNoMatches() throws Exception {
        sellerProfileRepository.saveAndFlush(
            new SellerProfile("Kiln A", "a@example.com", "Ceramics studio A.", List.of("ceramics", "Ceramics"))
        );
        sellerProfileRepository.saveAndFlush(
            new SellerProfile("Kiln B", "b@example.com", "Ceramics studio B.", List.of("pottery", "ceramics"))
        );
        sellerProfileRepository.saveAndFlush(
            new SellerProfile("Wood C", "c@example.com", "Woodwork studio C.", List.of("woodwork"))
        );

        mockMvc.perform(get("/api/profiles/search").param("tag", "ceramics"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.totalPages").value(1))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/profiles/search").param("tag", "glassblowing"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(0)))
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.totalPages").value(0))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.last").value(true));
    }
}
