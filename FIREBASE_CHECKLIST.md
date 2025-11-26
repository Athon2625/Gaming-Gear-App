# ✅ Firebase Migration Checklist

## Trước Khi Chạy App

### 1. Firebase Console Setup

- [ ] **Firestore Database đã tạo**  
  Link: https://console.firebase.google.com/project/YOUR_PROJECT/firestore
  - Chọn "Create database"
  - Mode: "Test mode" (cho development)
  - Location: asia-southeast1

- [ ] **Authentication đã enable**  
  Link: https://console.firebase.google.com/project/YOUR_PROJECT/authentication
  - Go to "Sign-in method"
  - Enable "Email/Password"
  - Save

- [ ] **google-services.json đã download**  
  - Có file `app/google-services.json` ✅ (đã có sẵn)
  - Package name: `com.example.gaminggear`

### 2. Code Configuration

- [ ] **AppConfig.USE_FIREBASE = true**  
  File: `app/src/main/java/com/example/gaminggear/utils/AppConfig.java`
  ```java
  public static final boolean USE_FIREBASE = true; // ✅ Currently TRUE
  ```

- [ ] **All repositories updated** ✅ (Đã hoàn tất)
  - ProductRepository
  - AuthRepository
  - OrderRepository
  - AddressRepository
  - PromoCodeRepository
  - CommentRepository

### 3. Build & Sync

- [ ] **Gradle Sync thành công**
  - File → Sync Project with Gradle Files
  - Không có errors

- [ ] **Build thành công** ✅ (Đã test - BUILD SUCCESSFUL)
  ```powershell
  .\gradlew assembleDebug
  ```

---

## Khi Chạy App Lần Đầu

### 4. Data Seeding (Chỉ 1 lần)

- [ ] **Mở SetupActivity**
  - App sẽ tự mở SetupActivity
  - Hoặc manually launch: `com.example.gaminggear.SetupActivity`

- [ ] **Click "Add Products to Firebase"**
  - Đợi toast messages xuất hiện
  - "✓ Đã thêm: Logitech G Pro X Superlight (1/24)"
  - "✓ Đã thêm: Razer DeathAdder V3 (2/24)"
  - ...
  - "Hoàn tất! Thành công: 24, Thất bại: 0"

- [ ] **Verify Firestore Console**
  - Go to Firestore → Data tab
  - Collection "products" có 24 documents
  - Collection "reviews" có review data
  - Collection "comments" có comment data
  - Collection "promocodes" có 5 codes

- [ ] **Click "Go to Main App"**
  - App chuyển sang MainActivity
  - Bottom navigation: Home, Search, Cart, Profile

---

## Testing Features

### 5. Test Authentication

- [ ] **Register New Account**
  - Click "Đăng ký" button
  - Email: your-email@example.com
  - Password: test123456 (min 6 chars)
  - Click "Đăng ký"
  
- [ ] **Verify Firebase Console**
  - Authentication → Users tab
  - User mới xuất hiện trong list
  - UID được generate

- [ ] **Logout & Login**
  - Profile tab → Đăng xuất
  - Login lại với cùng email/password
  - Success → Vào Home screen

### 6. Test Products

- [ ] **Browse Products**
  - Home tab → Scroll product list
  - Categories: Mouse, Keyboard, Headset, Monitor, etc.
  - Products có images (Unsplash URLs)

- [ ] **Search Products**
  - Search tab → Nhập "Logitech"
  - Kết quả: Logitech products
  - Search "Razer" → Razer products

- [ ] **Product Details**
  - Click vào 1 product
  - Xem description, price, specs
  - Scroll xuống → Reviews & Comments
  - Rating stars hiển thị

### 7. Test Cart & Checkout

- [ ] **Add to Cart**
  - Product detail → Click "Thêm vào giỏ hàng"
  - Toast: "Đã thêm vào giỏ hàng"
  - Cart tab → Badge số lượng tăng

- [ ] **View Cart**
  - Cart tab → Xem items
  - Tăng/giảm quantity
  - Xóa item
  - Tổng tiền tự động update

- [ ] **Apply Promo Code**
  - Checkout screen
  - Nhập code: "WELCOME2025"
  - Click "Áp dụng"
  - Discount 10% (max 100k)

- [ ] **Place Order**
  - Nhập shipping address
  - Chọn payment method
  - Click "Đặt hàng"
  - Toast: "Đặt hàng thành công"

- [ ] **Verify Order in Firestore**
  - Firestore Console → orders collection
  - Document mới với:
    - userId
    - items[]
    - totalAmount
    - status: "pending"
    - createdAt

### 8. Test Reviews & Comments

- [ ] **Write Review**
  - Product detail → "Viết đánh giá"
  - Chọn rating (1-5 stars)
  - Nhập comment
  - Submit
  - Firestore → reviews collection updated

- [ ] **Write Comment (Q&A)**
  - Product detail → Comments section
  - Nhập câu hỏi
  - Submit
  - Firestore → comments collection updated

### 9. Test Profile

- [ ] **View Profile**
  - Profile tab
  - Display name, email
  - Avatar (default or uploaded)

- [ ] **Order History**
  - Profile → "Đơn hàng của tôi"
  - List all orders from Firestore
  - Filter by status: pending, shipping, delivered

- [ ] **Manage Addresses**
  - Profile → "Địa chỉ giao hàng"
  - Add new address
  - Set default address
  - Edit/Delete address

---

## Logcat Verification

### 10. Check Logs

- [ ] **Firebase Connection**
  ```
  D/FirebaseApp: Initialized Firebase
  D/FirebaseAuth: Successfully connected
  D/FirebaseFirestore: Connection to Cloud Firestore backend successful
  ```

- [ ] **Product Loading**
  ```
  D/ProductRepository: Fetched 24 products from Firebase
  D/ProductRepository: Using Firebase mode
  ```

- [ ] **Authentication**
  ```
  D/AuthRepository: User registered: test@example.com
  D/AuthRepository: Login successful: UID=xyz123
  ```

- [ ] **Order Creation**
  ```
  D/OrderRepository: Order created: order_xyz123
  D/OrderRepository: Order saved to Firestore
  ```

### 11. Check for Errors

- [ ] **No Firebase Errors**
  - Không có "FirebaseException"
  - Không có "Permission denied"
  - Không có "Network error"

- [ ] **No Null Pointer Exceptions**
  - Không crash khi load products
  - Không crash khi checkout
  - Không crash khi view orders

---

## Performance Check

### 12. Network & Loading

- [ ] **Products load < 2 seconds**
  - Home screen → Products appear quickly
  - Smooth scrolling

- [ ] **Images load progressively**
  - Placeholder → Thumbnail → Full image
  - No broken images

- [ ] **Search is responsive**
  - Search input → Results update real-time
  - Firebase query optimization works

### 13. Offline Behavior

- [ ] **Turn off WiFi/Data**
  - Products: Show cached data (if available)
  - New actions: Show "No internet" toast

- [ ] **Turn on internet**
  - Sync automatically
  - Pending actions retry

---

## Production Readiness

### 14. Security Rules (IMPORTANT!)

⚠️ **Before release**, update Firestore rules:

- [ ] **Change from Test Mode to Production Rules**
  - See `FIREBASE_MIGRATION_COMPLETE.md` → Production Rules
  - Copy-paste vào Firestore Console → Rules tab
  - Publish rules

- [ ] **Verify rules work**
  - User không thể edit orders của người khác
  - User không thể edit products
  - User chỉ edit được profile của mình

### 15. Analytics (Optional)

- [ ] **Firebase Analytics events**
  - Track: product_view, add_to_cart, purchase
  - Go to Firebase Console → Analytics → Events

- [ ] **Crashlytics (Optional)**
  - Add Firebase Crashlytics dependency
  - Track crash reports

---

## Final Verification

### 16. Complete E2E Test

- [ ] **User Journey 1: New Customer**
  1. Register → Browse → Add to cart → Checkout → Order success
  2. Verify order in Firestore
  3. Logout

- [ ] **User Journey 2: Returning Customer**
  1. Login → View order history
  2. Browse new products → Write review
  3. Search products → Add to cart

- [ ] **User Journey 3: Mobile Data**
  1. Switch to mobile data (not WiFi)
  2. All features work
  3. Firebase queries successful

---

## Summary

### ✅ Migration Completed

- [x] All repositories use Firebase
- [x] AppConfig centralized configuration
- [x] FirebaseDataSeeder ready
- [x] Material Design 3 UI
- [x] Build successful
- [ ] **PENDING: User testing**

### 📱 Quick Start

```powershell
# 1. Build & Install
.\gradlew installDebug

# 2. Open app → SetupActivity
# 3. Click "Add Products to Firebase"
# 4. Wait for "Hoàn tất! Thành công: 24"
# 5. Click "Go to Main App"
# 6. Register account → Test features
```

### 🔧 Toggle Modes

```java
// Production Mode (Firebase)
AppConfig.USE_FIREBASE = true;

// Testing Mode (Mock Data)
AppConfig.USE_FIREBASE = false;
```

### 📞 Support

- **Firestore Console**: https://console.firebase.google.com
- **Documentation**: `FIREBASE_MIGRATION_COMPLETE.md`
- **Setup Guide**: `FIREBASE_SETUP.md`

---

**Status**: ✅ READY FOR TESTING  
**Next Step**: Run app and verify checklist
