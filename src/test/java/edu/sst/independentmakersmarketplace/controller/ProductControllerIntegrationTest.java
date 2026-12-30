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
import edu.sst.independentmakersmarketplace.entity.Product;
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
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SellerProfileRepository sellerProfileRepository;

    private SellerProfile ownerOne;
    private SellerProfile ownerTwo;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        sellerProfileRepository.deleteAll();
        ownerOne = sellerProfileRepository.saveAndFlush(
            new SellerProfile("Studio One", "one@example.com", "Ceramics workshop one.", List.of("ceramics"))
        );
        ownerTwo = sellerProfileRepository.saveAndFlush(
            new SellerProfile("Studio Two", "two@example.com", "Woodcraft workshop two.", List.of("woodwork"))
        );
    }

    @Test
    void createAndRetrieveProductSucceeds() throws Exception {
        String body = """
            {
              "name": "  Stoneware Pitcher  ",
              "description": "  Wheel-thrown speckled stoneware pitcher.  ",
              "tags": ["  ceramics  ", "tableware"],
              "ownerId": %d
            }
            """.formatted(ownerOne.getId());

        MvcResult result = mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.name").value("Stoneware Pitcher"))
            .andExpect(jsonPath("$.description").value("Wheel-thrown speckled stoneware pitcher."))
            .andExpect(jsonPath("$.tags", contains("ceramics", "tableware")))
            .andExpect(jsonPath("$.ownerId").value(ownerOne.getId()))
            .andReturn();

        JsonNode created = objectMapper.readTree(result.getResponse().getContentAsString());
        long id = created.get("id").asLong();

        mockMvc.perform(get("/api/listings/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.name").value("Stoneware Pitcher"))
            .andExpect(jsonPath("$.ownerId").value(ownerOne.getId()));
    }

    @Test
    void missingProductReturns404() throws Exception {
        mockMvc.perform(get("/api/listings/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void missingOwnerReturns404OnCreateReplacePatchAndByOwner() throws Exception {
        String createMissingOwner = """
            {
              "name": "Clay Vase",
              "description": "Handmade glazed vase.",
              "tags": ["ceramics"],
              "ownerId": 99999
            }
            """;

        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createMissingOwner))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));

        Product saved = productRepository.saveAndFlush(
            new Product("Clay Bowl", "Hand-thrown clay bowl.", List.of("ceramics"), ownerOne)
        );

        mockMvc.perform(put("/api/listings/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(createMissingOwner))
            .andExpect(status().isNotFound());

        mockMvc.perform(patch("/api/listings/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name": "New Name", "ownerId": 99999}
                    """))
            .andExpect(status().isNotFound());

        Product reloaded = productRepository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getName()).isEqualTo("Clay Bowl");
        assertThat(reloaded.getOwner().getId()).isEqualTo(ownerOne.getId());

        mockMvc.perform(get("/api/listings/by-owner/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void replaceAndPatchWorkCorrectlyAndPreserveOmittedFields() throws Exception {
        Product saved = productRepository.saveAndFlush(
            new Product("Glazed Mug", "Speckled glaze mug.", List.of("ceramics", "mug"), ownerOne)
        );

        // Replace including owner change
        mockMvc.perform(put("/api/listings/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Walnut Serving Board",
                      "description": "Oiled black walnut serving board.",
                      "tags": ["woodwork", "serving"],
                      "ownerId": %d
                    }
                    """.formatted(ownerTwo.getId())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Walnut Serving Board"))
            .andExpect(jsonPath("$.ownerId").value(ownerTwo.getId()))
            .andExpect(jsonPath("$.tags", contains("woodwork", "serving")));

        // Empty PATCH is a valid no-op
        mockMvc.perform(patch("/api/listings/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Walnut Serving Board"))
            .andExpect(jsonPath("$.description").value("Oiled black walnut serving board."))
            .andExpect(jsonPath("$.tags", contains("woodwork", "serving")))
            .andExpect(jsonPath("$.ownerId").value(ownerTwo.getId()));

        // Partial PATCH preserves omitted fields and clears tags with []
        mockMvc.perform(patch("/api/listings/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name": "Walnut Charcuterie Board", "tags": []}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Walnut Charcuterie Board"))
            .andExpect(jsonPath("$.description").value("Oiled black walnut serving board."))
            .andExpect(jsonPath("$.tags", hasSize(0)))
            .andExpect(jsonPath("$.ownerId").value(ownerTwo.getId()));

        // PATCH explicit nulls must fail 400 and preserve state
        mockMvc.perform(patch("/api/listings/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name": null, "description": null, "tags": null, "ownerId": null}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.name").exists())
            .andExpect(jsonPath("$.errors.description").exists())
            .andExpect(jsonPath("$.errors.tags").exists())
            .andExpect(jsonPath("$.errors.ownerId").exists());
    }

    @Test
    void createRejectsInvalidNameDescriptionTagsAndOwnerId() throws Exception {
        String body = """
            {
              "name": " X ",
              "description": " ab ",
              "tags": ["  "],
              "ownerId": 0
            }
            """;

        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.name").exists())
            .andExpect(jsonPath("$.errors.description").exists())
            .andExpect(jsonPath("$.errors['tags[0]']").exists())
            .andExpect(jsonPath("$.errors.ownerId").exists());
    }

    @Test
    void searchByTagAndFilterByOwnerWorkAsExpected() throws Exception {
        productRepository.saveAndFlush(
            new Product("Ceramic Teapot", "Porcelain teapot.", List.of("ceramics", "Ceramics"), ownerOne)
        );
        productRepository.saveAndFlush(
            new Product("Ceramic Cup", "Stoneware cup.", List.of("ceramics"), ownerOne)
        );
        productRepository.saveAndFlush(
            new Product("Oak Tray", "Hand-finished oak tray.", List.of("woodwork"), ownerTwo)
        );

        mockMvc.perform(get("/api/listings/search").param("tag", "ceramics"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerOne.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.totalElements").value(2));

        // Valid owner with 0 products returns 200 with empty content
        SellerProfile emptyOwner = sellerProfileRepository.saveAndFlush(
            new SellerProfile("Empty Shop", "empty@example.com", "No products yet.", List.of("new"))
        );
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", emptyOwner.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(0)))
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.totalPages").value(0))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.last").value(true));
    }
}
