# Implementation Guide

## 1. Domain Model & Database Constraints

- **`SellerProfile` (`seller_profiles` table)**
  - `id`: Auto-generated primary key (`GenerationType.IDENTITY`).
  - `shopName`: Non-null `VARCHAR(100)`.
  - `email`: Non-null `VARCHAR(254)`, preserves trimmed casing.
  - `normalizedEmail`: Non-null `VARCHAR(254)` populated via `@PrePersist` / `@PreUpdate` and `setEmail(...)` with `email.trim().toLowerCase(Locale.ROOT)`. Enforced unique via `uk_seller_profiles_normalized_email` so case-insensitive email uniqueness holds at both service and database levels.
  - `shopDescription`: Non-null `VARCHAR(1000)`.
  - `tags`: `@ElementCollection` stored in `seller_profile_tags` with `@OrderColumn(name = "tag_order")` and `@BatchSize(size = 50)`.

- **`Product` (`products` table)**
  - `id`: Auto-generated primary key (`GenerationType.IDENTITY`).
  - `name`: Non-null `VARCHAR(100)`.
  - `description`: Non-null `VARCHAR(1000)`.
  - `tags`: `@ElementCollection` stored in `product_tags` with `@OrderColumn(name = "tag_order")` and `@BatchSize(size = 50)`.
  - `owner`: `@ManyToOne(fetch = FetchType.LAZY, optional = false)` joined on `owner_id` (`nullable = false`, foreign key `fk_products_owner`). Prevents orphaned or nonexistent owner persistence.

## 2. DTOs & Validation Strategy

- **Trimmed Length Validation (`@TrimmedSize`):**
  - Custom Jakarta Bean Validation annotation verifying `value.trim().length()` falls within `[min, max]` while letting `@NotNull` / `@NotBlank` handle null and blank strings cleanly.
- **PATCH Presence Tracking (`SellerProfilePatchRequest`, `ProductPatchRequest`):**
  - Each setter marks a `@JsonIgnore` boolean (`*Provided = true`) whenever Jackson deserializes that property from the JSON payload.
  - Custom class-level validators (`@ValidSellerProfilePatch`, `@ValidProductPatch`) inspect only provided fields:
    - Omitted fields (`*Provided == false`) pass validation and remain untouched in the service.
    - Explicitly supplied `null` (`*Provided == true && value == null`) is rejected with a property-node violation on the exact field name (`400 Bad Request`).
    - Empty JSON `{}` is accepted as a valid no-op.
    - Explicit `tags: []` is accepted and clears the existing tag list.
- **Strict JSON Numeric Deserialization (`MarketplaceConfig`):**
  - Disables `DeserializationFeature.ACCEPT_FLOAT_AS_INT` so decimal values such as `"ownerId": 1.5` are rejected with `400 Bad Request` instead of silently truncating.

## 3. Database-Level Pagination

- All five collection routes (`GET /api/profiles`, `GET /api/profiles/search`, `GET /api/listings`, `GET /api/listings/search`, `GET /api/listings/by-owner/{ownerId}`) create `PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"))` and pass it directly to `SellerProfileRepository` / `ProductRepository`.
- Tag queries (`findDistinctByTag`) use JPQL `SELECT DISTINCT ... JOIN ...tags t WHERE LOWER(t) = LOWER(:tag)` with `COUNT(DISTINCT e.id)` so filtering and deduplication happen in SQL before pagination and produce accurate totals.
- Service mapping sets `first` and `last` both to `true` whenever `totalElements == 0` (including out-of-range pages on empty result sets), and sets `totalPages = 0` when no records match.

## 4. Transactional Integrity & Global Exception Handling

- Services use `@Transactional` for writes (`saveAndFlush` inside duplicate-email protection blocks) and `@Transactional(readOnly = true)` for reads, preventing partial updates on failed requests.
- `GlobalExceptionHandler` (`@RestControllerAdvice`) returns `ErrorResponse` (`status`, `message`, `path`, `errors`) with:
  - `404` for `SellerProfileNotFoundException`, `ProductNotFoundException`, and framework not-found errors.
  - `409` for `DuplicateSellerProfileEmailException`.
  - `400` for `InvalidRequestException`, `MethodArgumentNotValidException` (field errors), `ConstraintViolationException` / `HandlerMethodValidationException` (parameter errors), and malformed/type-mismatched/missing-parameter requests.
  - `405` and `415` preserved via dedicated handlers.
  - `500` in `catchAll(Exception, HttpServletRequest)` logging full details server-side and returning `"Internal server error"` with `{}` to the client.
