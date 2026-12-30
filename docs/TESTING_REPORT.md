# Testing Report — Independent Makers Marketplace (Lab 03)

## Summary

- **Total Automated Tests:** 33
- **Passed:** 33
- **Failed:** 0
- **Errors:** 0
- **Skipped:** 0
- **Build & Test Command:** `mvn clean test`

## Test Suites Executed

| Test Class | Tests | Passed | Failed | Scope Covered |
| --- | --- | --- | --- | --- |
| `SellerProfileControllerIntegrationTest` | 9 | 9 | 0 | Seller profile CRUD, trimming, PUT replacement, PATCH omission/null/`[]`/`{}` semantics, field validation, case-insensitive duplicate email (409) on POST/PUT/PATCH, tag search (`ceramics`), empty search results |
| `ProductControllerIntegrationTest` | 6 | 6 | 0 | Product listing CRUD, missing product (404), missing owner (404) on POST/PUT/PATCH/`by-owner`, PUT/PATCH preservation & `tags: []`, field validation, tag search (`ceramics`), owner filtering |
| `PaginationIntegrationTest` | 3 | 3 | 0 | All 5 paginated routes (`/api/profiles`, `/api/profiles/search`, `/api/listings`, `/api/listings/search`, `/api/listings/by-owner/{ownerId}`), default/explicit `page`/`size`, multi-page traversal, out-of-range pages, empty DB (`totalPages=0`, `first=true`, `last=true`), ID ascending sort, invalid `page=-1`, `size=0`, `size=101` |
| `GlobalExceptionHandlerWebMvcTest` | 7 | 7 | 0 | Malformed JSON (400), float-to-int rejection (`ownerId: 1.5` -> 400), wrong parameter types (400), invalid path IDs (400), missing/blank search `tag` (400), framework 405/415 preservation, `InvalidRequestException` (400), `catchAll` safe 500 without leaking internal messages/stack traces |
| `RepositoryPaginationAndIntegrityTest` | 3 | 3 | 0 | Database unique constraint on `normalized_email` (case-insensitive), FK constraint disallowing null owner on `Product`, repository `Pageable` queries (`findDistinctByTag`, `findByOwner_Id`) with distinct counts |
| `ServiceUnitTest` | 5 | 5 | 0 | Mockito verification of repository-level `Pageable` delegation (`id` ASC sort), `DataIntegrityViolationException` -> `DuplicateSellerProfileEmailException` translation, missing owner 404, defensive service paging/tag validation |

## Live Runtime Verification

In addition to automated JUnit/MockMvc/JPA tests, the packaged Spring Boot JAR (`target/independent-makers-marketplace-0.0.1-SNAPSHOT.jar`) was started against H2 and verified over live HTTP requests on port `18080` for:
- Profile creation (`201 Created`)
- Case-insensitive duplicate email conflict (`409 Conflict`)
- Profile partial update (`200 OK`, preserving omitted fields)
- Profile tag search (`GET /api/profiles/search?tag=ceramics&page=0&size=5` -> `200 OK`)
- Product creation (`201 Created`) and owner filtering (`GET /api/listings/by-owner/1` -> `200 OK`)
- Nonexistent owner filtering (`GET /api/listings/by-owner/999` -> `404 Not Found`)
- DTO validation error payload (`400 Bad Request` with `errors` map)
- Malformed JSON payload (`400 Bad Request` with `errors: {}`)
