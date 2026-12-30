package edu.sst.independentmakersmarketplace.exception;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.sst.independentmakersmarketplace.controller.ProductController;
import edu.sst.independentmakersmarketplace.controller.SellerProfileController;
import edu.sst.independentmakersmarketplace.service.ProductService;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {SellerProfileController.class, ProductController.class})
class GlobalExceptionHandlerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SellerProfileService sellerProfileService;

    @MockitoBean
    private ProductService productService;

    @Test
    void malformedJsonReturns400WithEmptyErrorsObject() throws Exception {
        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{bad json"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Malformed JSON request body"))
            .andExpect(jsonPath("$.path").value("/api/profiles"))
            .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void floatOwnerIdReturns400InsteadOfTruncating() throws Exception {
        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Bowl",
                      "description": "Handmade ceramic bowl.",
                      "tags": ["ceramics"],
                      "ownerId": 1.5
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void wrongParameterTypeAndInvalidPathVariablesReturn400() throws Exception {
        mockMvc.perform(get("/api/profiles/abc"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.path").value("/api/profiles/abc"))
            .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/profiles").param("page", "notANumber"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/profiles/0"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors.id").exists());

        mockMvc.perform(get("/api/listings/by-owner/-5"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors.ownerId").exists());
    }

    @Test
    void missingOrBlankSearchTagReturns400() throws Exception {
        mockMvc.perform(get("/api/profiles/search"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/listings/search").param("tag", "   "))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors.tag").exists());
    }

    @Test
    void frameworkHttpErrorsPreserve405And415Statuses() throws Exception {
        mockMvc.perform(delete("/api/profiles/1"))
            .andExpect(status().isMethodNotAllowed())
            .andExpect(jsonPath("$.status").value(405))
            .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.TEXT_PLAIN)
                .content("plain text"))
            .andExpect(status().isUnsupportedMediaType())
            .andExpect(jsonPath("$.status").value(415))
            .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void invalidRequestExceptionFromServiceReturns400() throws Exception {
        when(sellerProfileService.findAll(anyInt(), anyInt()))
            .thenThrow(new InvalidRequestException("Invalid paging combination"));

        mockMvc.perform(get("/api/profiles"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Invalid paging combination"))
            .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void catchAllReturnsSafe500WithoutLeakingInternalDetails() throws Exception {
        when(sellerProfileService.findAll(anyInt(), anyInt()))
            .thenThrow(new RuntimeException("Simulated sensitive DB connection failure: jdbc://secret"));

        mockMvc.perform(get("/api/profiles"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.status").value(500))
            .andExpect(jsonPath("$.message").value("Internal server error"))
            .andExpect(jsonPath("$.path").value("/api/profiles"))
            .andExpect(jsonPath("$.errors").isEmpty())
            .andExpect(content().string(not(containsString("jdbc://secret"))))
            .andExpect(content().string(not(containsString("Simulated sensitive"))));
    }
}
