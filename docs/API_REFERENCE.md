# API Reference — Independent Makers Marketplace

Base URL: `http://localhost:8080`

## Common Response Formats

### `ErrorResponse`
```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": {
    "shopName": "Shop name must be between 2 and 100 characters after trimming"
  }
}
```
For non-field errors (`404`, `409`, `405`, `415`, `500`, malformed JSON, missing parameter, type mismatch), `errors` is `{}`.

### Page Metadata (`SellerProfilePageResponse` / `ProductPageResponse`)
```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```
Query parameters for all collection routes:
- `page`: integer, default `0`, minimum `0`
- `size`: integer, default `10`, range `1` to `100`

---

## Seller Profile Endpoints

### 1. Create Seller Profile
- **POST** `/api/profiles`
- **Status:** `201 Created` | `400 Bad Request` | `409 Conflict`
- **Body:**
  ```json
  {
    "shopName": "Clay & Kiln Studio",
    "email": "clay@example.com",
    "shopDescription": "Handmade stoneware mugs and bowls.",
    "tags": ["ceramics", "pottery"]
  }
  ```

### 2. List Seller Profiles
- **GET** `/api/profiles?page=0&size=10`
- **Status:** `200 OK` | `400 Bad Request`

### 3. Get Seller Profile by ID
- **GET** `/api/profiles/{id}`
- **Status:** `200 OK` | `400 Bad Request` (non-positive or non-numeric ID) | `404 Not Found`

### 4. Replace Seller Profile
- **PUT** `/api/profiles/{id}`
- **Status:** `200 OK` | `400 Bad Request` | `404 Not Found` | `409 Conflict`

### 5. Partially Update Seller Profile
- **PATCH** `/api/profiles/{id}`
- **Status:** `200 OK` | `400 Bad Request` | `404 Not Found` | `409 Conflict`
- **Notes:** Omitted fields are preserved; explicit `null` is rejected (`400`); `tags: []` clears tags; `{}` is a valid no-op.

### 6. Search Seller Profiles by Tag
- **GET** `/api/profiles/search?tag=ceramics&page=0&size=10`
- **Status:** `200 OK` | `400 Bad Request` (`tag` missing, blank, > 40 chars trimmed, or invalid paging)

---

## Product Listing Endpoints

### 1. Create Product Listing
- **POST** `/api/listings`
- **Status:** `201 Created` | `400 Bad Request` | `404 Not Found` (missing `ownerId`)
- **Body:**
  ```json
  {
    "name": "Stoneware Pitcher",
    "description": "Wheel-thrown speckled stoneware pitcher.",
    "tags": ["ceramics", "tableware"],
    "ownerId": 1
  }
  ```

### 2. List Product Listings
- **GET** `/api/listings?page=0&size=10`
- **Status:** `200 OK` | `400 Bad Request`

### 3. Get Product Listing by ID
- **GET** `/api/listings/{id}`
- **Status:** `200 OK` | `400 Bad Request` | `404 Not Found`

### 4. Replace Product Listing
- **PUT** `/api/listings/{id}`
- **Status:** `200 OK` | `400 Bad Request` | `404 Not Found` (missing product or missing `ownerId`)

### 5. Partially Update Product Listing
- **PATCH** `/api/listings/{id}`
- **Status:** `200 OK` | `400 Bad Request` | `404 Not Found` (missing product or missing `ownerId`)

### 6. Search Product Listings by Tag
- **GET** `/api/listings/search?tag=ceramics&page=0&size=10`
- **Status:** `200 OK` | `400 Bad Request`

### 7. List Product Listings by Owner
- **GET** `/api/listings/by-owner/{ownerId}?page=0&size=10`
- **Status:** `200 OK` | `400 Bad Request` | `404 Not Found` (syntactically valid `ownerId` that does not exist)
