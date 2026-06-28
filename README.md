# 🛍️ Aunty Shop — Spring Boot Backend

Backend API for showcasing cakes and bags. Upload a product image, set a name and price — done.

---

## ✅ Requirements

- Java 21+
- Maven 3.8+

---

## 🚀 Running the App

```bash
# 1. Clone / copy this project
cd aunty-shop

# 2. Build and run
mvn spring-boot:run

# App starts at: http://localhost:8080
# Database:       auntyshop.db  (auto-created in project root)
# Images folder:  uploads/      (auto-created in project root)
```

---

## 📡 API Endpoints

### Add a Product
```
POST /api/products
Content-Type: multipart/form-data

Fields:
  name        (required)  "Chocolate Cake"
  price       (required)  500.00
  category    (required)  CAKE  or  BAG
  description (optional)  "Rich and moist chocolate cake"
  image       (optional)  <image file — jpg/png/webp, max 5MB>
```

**Example (curl):**
```bash
curl -X POST http://localhost:8080/api/products \
  -F "name=Chocolate Cake" \
  -F "price=500.00" \
  -F "category=CAKE" \
  -F "description=Rich and moist" \
  -F "image=@/path/to/cake.jpg"
```

**Response:**
```json
{
  "id": 1,
  "name": "Chocolate Cake",
  "description": "Rich and moist",
  "price": 500.00,
  "category": "CAKE",
  "imageUrl": "http://localhost:8080/api/products/image/abc123.jpg",
  "createdAt": "2026-06-28T10:00:00"
}
```

---

### Get All Products
```
GET /api/products
GET /api/products?category=CAKE
GET /api/products?category=BAG
```

---

### Get Single Product
```
GET /api/products/{id}
```

---

### Update a Product
```
PUT /api/products/{id}
Content-Type: multipart/form-data

Send only the fields you want to change.
```

---

### Delete a Product
```
DELETE /api/products/{id}
```
Also deletes the image from disk.

---

### Get Product Image
```
GET /api/products/image/{fileName}
```
This URL is returned in every product response as `imageUrl`. The frontend just uses it directly in an `<img>` tag.

---

## 📁 Project Structure

```
aunty-shop/
├── pom.xml
├── src/main/java/com/auntyshop/
│   ├── AuntyShopApplication.java       ← Entry point
│   ├── model/
│   │   ├── Product.java                ← Database entity
│   │   └── ProductResponse.java        ← API response shape
│   ├── repository/
│   │   └── ProductRepository.java      ← Database queries
│   ├── service/
│   │   └── ProductService.java         ← Business logic
│   ├── controller/
│   │   └── ProductController.java      ← REST endpoints
│   └── config/
│       └── GlobalExceptionHandler.java ← Error handling
└── src/main/resources/
    └── application.properties          ← Config
```

---

## 💡 Notes

- **Database**: SQLite — no installation needed, everything in one file (`auntyshop.db`)
- **Images**: Stored in the `uploads/` folder, served directly via the API
- **CORS**: Open (any frontend can call this API)
- **Categories**: Use `CAKE` or `BAG` — case insensitive when filtering
