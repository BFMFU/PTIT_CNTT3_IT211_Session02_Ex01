# Phân Tích Vấn Đề: Web Service "Kiểm Tra Hot Products"


**Tại sao các ứng dụng client không thể phân tích cú pháp (parse) dữ liệu nhận được từ Web Service?**

---

## 1. Nguyên Nhân Gốc Rễ Của Vấn Đề

### Lỗi Logic Chính
Phương thức `getHotProducts()` trong `ProductController` đang **trả về kiểu `String`** thay vì trả về danh sách các đối tượng `Product`:

```java
@GetMapping("/hot-products")
public String getHotProducts() {
    List<Product> products = new ArrayList<>();
    products.add(new Product("HP001", "Áo thun 'Code is Life'", 199.000));
    products.add(new Product("HP002", "Móc khóa 'Bug Free'", 99.000));
    return products.toString(); //  LỖI: Trả về String thay vì List
}
```

### Cụ Thể: Phương Thức `toString()` Là Vấn Đề

Khi gọi `products.toString()`, Java sẽ:**

1. **Trả về chuỗi ký tự không phải JSON hợp lệ**, ví dụ:
   ```
   [app.product.session02.ProductController$Product@1f96302c, app.product.session02.ProductController$Product@2b193f8d]
   ```
   Hoặc nếu lớp `Product` có `toString()` tùy chỉnh, nó sẽ giống như:
   ```
   [Product{id='HP001', name='Áo thun 'Code is Life'', price=199.0}, Product{id='HP002', name='Móc khóa 'Bug Free'', price=99.0}]
   ```

2. **Không tuân theo tiêu chuẩn JSON**, các client (frontend, mobile, v.v) không thể parse dữ liệu này vì:
   - Dấu ngoặc `[]` không tuân theo chuẩn JSON
   - Các thuộc tính không được bao quanh bằng dấu ngoặc kép `""`
   - Không có cấu trúc key-value nghiêm ngặt

---

## 2. Tại Sao Client Không Thể Phân Tích?

### JSON Hợp Lệ Mà Client Mong Đợi:
```json
[
  {
    "id": "HP001",
    "name": "Áo thun 'Code is Life'",
    "price": 199.0
  },
  {
    "id": "HP002",
    "name": "Móc khóa 'Bug Free'",
    "price": 99.0
  }
]
```

### Dữ Liệu Thực Tế Nhận Được (từ toString()):
```
[app.product.session02.ProductController$Product@1f96302c, app.product.session02.ProductController$Product@2b193f8d]
```

Các thư viện JSON parser (như Jackson, Gson, v.v) sẽ ném ra lỗi `JsonParseException` hoặc `JsonMappingException` khi cố gắng giải mã chuỗi này.

---

## 3. Vấn Đề Về Kiểu Dữ Liệu Return

### Hiện Tại (Sai):
```java
public String getHotProducts() { ... } 
```

**Hậu quả**: Spring Boot sẽ coi giá trị trả về là một chuỗi văn bản thông thường, không thực hiện serialization JSON tự động (`marshalling`).

### Đúng Cách:
```java
public List<Product> getHotProducts() { ... } // Kiểu return: List<Product>
```

**Lợi ích**:
- Spring Boot sẽ tự động nhận diện kiểu dữ liệu trả về
- Framework sẽ sử dụng `Jackson` (mặc định) để chuyển đổi `List<Product>` thành JSON
- Client nhận được dữ liệu JSON hợp lệ, dễ dàng parse

---

## 4. Cách Hoạt Động Của Spring Boot JSON Serialization

Khi bạn sử dụng `@RestController`:

1. **Request đến**: `GET /api/v1/products`
2. **Spring Boot gọi method**: `getHotProducts()` trả về `List<Product>`
3. **Content Negotiation**: Spring Boot kiểm tra header `Accept` từ client
4. **Serialization**: Jackson chuyển đổi `List<Product>` → JSON
5. **Response**: Client nhận được JSON hợp lệ với `Content-Type: application/json`

```
Spring Boot @RestController
       ↓
Gọi getHotProducts() → trả về List<Product>
       ↓
Jackson Serialization (tự động)
       ↓
JSON Response: [{"id":"HP001", "name":"...", "price":199.0}, ...]
       ↓
Client parse JSON thành công ✓
```

---
