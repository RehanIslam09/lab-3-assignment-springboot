# Independent Makers Marketplace — Spring Boot Lab 03

RESTful backend service for an independent makers marketplace built with Spring Boot 3, Spring Data JPA, Jakarta Bean Validation, and H2. The application manages **Seller Profiles** and **Product Listings** with strict request validation, PATCH field-presence semantics, database-level pagination, and centralized exception handling.

## Technology Stack

- **Java:** 21 (bytecode target `--release 21`)
- **Framework:** Spring Boot 3.5.3 (Spring Web, Spring Data JPA, Spring Boot Validation)
- **Validation:** Jakarta Bean Validation (`jakarta.validation`) + Hibernate Validator
- **Database:** H2 in-memory relational database (`jdbc:h2:mem:makersdb`)
- **Build Tool:** Apache Maven
- **Testing:** JUnit 5, Mockito, Spring Boot Test, MockMvc

## Architecture

```text
src/main/java/edu/sst/independentmakersmarketplace/
├── IndependentMakersMarketplaceApplication.java
├── config/
│   └── MarketplaceConfig.java
├── controller/
│   ├── ProductController.java
│   └── SellerProfileController.java
├── dto/
│   ├── ErrorResponse.java
│   ├── PatchValidationSupport.java
│   ├── ProductCreateRequest.java
│   ├── ProductPageResponse.java
│   ├── ProductPatchRequest.java
│   ├── ProductReplaceRequest.java
│   ├── ProductResponse.java
│   ├── SellerProfileCreateRequest.java
│   ├── SellerProfilePageResponse.java
│   ├── SellerProfilePatchRequest.java
│   ├── SellerProfileReplaceRequest.java
│   ├── SellerProfileResponse.java
│   ├── TrimmedSize.java
│   ├── TrimmedSizeValidator.java
│   ├── ValidProductPatch.java
│   ├── ValidProductPatchValidator.java
│   ├── ValidSellerProfilePatch.java
│   └── ValidSellerProfilePatchValidator.java
├── entity/
│   ├── Product.java
│   └── SellerProfile.java
├── exception/
│   ├── DuplicateSellerProfileEmailException.java
│   ├── GlobalExceptionHandler.java
│   ├── InvalidRequestException.java
│   ├── ProductNotFoundException.java
│   └── SellerProfileNotFoundException.java
├── repository/
│   ├── ProductRepository.java
│   └── SellerProfileRepository.java
└── service/
    ├── ProductService.java
    ├── SellerProfileService.java
    └── ServiceSupport.java
```

## Requirements

- JDK 21 or newer
- Apache Maven 3.9+

## Installation & Running Instructions

1. **Clone or navigate to the project directory:**
   ```bash
   cd lab-3-assignment
   ```

2. **Compile the project:**
   ```bash
   mvn compile
   ```

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

   Or package and run the executable JAR:
   ```bash
   mvn clean package
   java -jar target/independent-makers-marketplace-0.0.1-SNAPSHOT.jar
   ```

4. **Verify locally:**
   - Base URL: `http://localhost:8080`
   - H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:makersdb`, Username: `sa`, empty password)

## API Endpoints

### Seller Profiles (`/api/profiles`)

| Method | Endpoint | Controller Method | Description |
| --- | --- | --- | --- |
| `POST` | `/api/profiles` | `create` | Create a new seller profile (`201 Created`) |
| `GET` | `/api/profiles` | `findAll` | List seller profiles with pagination (`200 OK`) |
| `GET` | `/api/profiles/{id}` | `findById` | Fetch a seller profile by positive ID (`200 OK`) |
| `PUT` | `/api/profiles/{id}` | `replace` | Fully replace a seller profile (`200 OK`) |
| `PATCH` | `/api/profiles/{id}` | `patch` | Partially update a seller profile (`200 OK`) |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | Paginated distinct search by category tag (`200 OK`) |

### Product Listings (`/api/listings`)

| Method | Endpoint | Controller Method | Description |
| --- | --- | --- | --- |
| `POST` | `/api/listings` | `create` | Create a new product listing (`201 Created`) |
| `GET` | `/api/listings` | `findAll` | List product listings with pagination (`200 OK`) |
| `GET` | `/api/listings/{id}` | `findById` | Fetch a product listing by positive ID (`200 OK`) |
| `PUT` | `/api/listings/{id}` | `replace` | Fully replace a product listing (`200 OK`) |
| `PATCH` | `/api/listings/{id}` | `patch` | Partially update a product listing (`200 OK`) |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | Paginated distinct search by category tag (`200 OK`) |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | Paginated listings for an existing owner (`200 OK`, `404` if owner missing) |

## Pagination Examples

All five collection routes accept `page` (default `0`, minimum `0`) and `size` (default `10`, range `1` to `100`), sorted by `id` ascending at the database level via Spring Data `Pageable`.

```bash
curl "http://localhost:8080/api/profiles?page=0&size=5"
curl "http://localhost:8080/api/listings/search?tag=ceramics&page=0&size=10"
curl "http://localhost:8080/api/listings/by-owner/1?page=0&size=10"
```

Example page response:
```json
{
  "content": [
    {
      "id": 1,
      "shopName": "Clay & Kiln Studio",
      "email": "clay@example.com",
      "shopDescription": "Handmade stoneware mugs and bowls.",
      "tags": ["ceramics", "pottery"]
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

## Validation Examples

- **Create Seller Profile (`POST /api/profiles`) — Valid:**
  ```json
  {
    "shopName": "Clay & Kiln Studio",
    "email": "clay@example.com",
    "shopDescription": "Handmade stoneware mugs and bowls.",
    "tags": ["ceramics", "pottery"]
  }
  ```

- **PATCH Seller Profile (`PATCH /api/profiles/1`) — Partial update / clearing tags / no-op:**
  - `{}` -> valid no-op, leaves all fields unchanged
  - `{"shopName": "Kiln Studio"}` -> updates `shopName`, preserves `email`, `shopDescription`, `tags`
  - `{"tags": []}` -> clears `tags`
  - `{"shopName": null}` -> `400 Bad Request` with field error on `shopName`

- **Validation Error Response (`400 Bad Request`):**
  ```json
  {
    "status": 400,
    "message": "Validation failed",
    "path": "/api/profiles",
    "errors": {
      "shopName": "Shop name must be between 2 and 100 characters after trimming",
      "email": "Contact email must be a valid email address"
    }
  }
  ```

## Testing Instructions

Run the complete unit and integration test suite:
```bash
mvn test
```

## Lab 03 Submission Details

- **Full Name:** Rehan Islam
- **SST Email:** rehan.25bcs10377@sst.scaler.com
- **SST Roll Number:** 10377
- **GitHub Repository URL:** https://github.com/RehanIslam09/lab-3-assignment-springboot.git
- **Full Pushed Commit Hash:** 2ded3dbf5ff1a9f947af9b91fc7cf1ae45f0189d
