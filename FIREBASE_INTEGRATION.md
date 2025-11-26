# 🔥 Firebase Integration - Complete Guide

## ✅ Cải tiến đã thực hiện

### 1. **Firebase Dependencies - ENABLED**
```gradle
// app/build.gradle.kts
implementation("com.google.firebase:firebase-auth")
implementation("com.google.firebase:firebase-firestore")
implementation("com.google.firebase:firebase-storage")
```

### 2. **Full Repository Implementation**

#### ✅ AuthRepository
- **Firebase Authentication** cho login/register
- **Firestore** lưu user profile
- Error handling đầy đủ
- Logging chi tiết

#### ✅ ProductRepository
- Load products từ Firestore
- Query by category
- Search functionality (client-side)
- Featured products filter
- Reviews management

#### ✅ OrderRepository
- Create orders trong Firestore
- Load user order history
- Query by orderId
- Timestamp tự động

#### ✅ AddressRepository
- CRUD operations cho addresses
- Default address management
- User-specific queries

### 3. **AppConfig - Centralized Configuration**

```java
// utils/AppConfig.java
public static final boolean USE_FIREBASE = true;
```

**Toggle giữa 2 modes:**
- `USE_FIREBASE = true` → Firebase mode (thực tế)
- `USE_FIREBASE = false` → Mock mode (testing)

### 4. **FirebaseDataSeeder - Re-enabled**

Import mock data vào Firestore:
```java
FirebaseDataSeeder seeder = new FirebaseDataSeeder(activity, callback);
seeder.seedProducts(); // Upload 12 products
```

---

## 🚀 Hướng dẫn Setup Firebase

### Bước 1: Tạo Firebase Project

1. Truy cập [Firebase Console](https://console.firebase.google.com)
2. Tạo project mới: **GamingGear**
3. Enable Google Analytics (optional)

### Bước 2: Thêm Android App

1. Click icon Android
2. Package name: `com.example.gaminggear`
3. Download `google-services.json`
4. **ĐẶT FILE VÀO**: `app/google-services.json`

### Bước 3: Enable Firebase Authentication

```
Firebase Console → Authentication → Get Started
→ Sign-in method → Email/Password → Enable
```

### Bước 4: Create Firestore Database

```
Firebase Console → Firestore Database → Create database
→ Start in TEST MODE (cho development)
→ Location: asia-southeast1
```

### Bước 5: Firestore Security Rules

**Development Rules** (tạm thời):
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.time < timestamp.date(2026, 1, 1);
    }
  }
}
```

**Production Rules** (bảo mật):
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function isSignedIn() {
      return request.auth != null;
    }
    
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    
    // Users collection
    match /users/{userId} {
      allow read: if isSignedIn();
      allow create: if isSignedIn();
      allow update, delete: if isOwner(userId);
    }
    
    // Products collection (public read)
    match /products/{productId} {
      allow read: if true;
      allow write: if false; // Admin only via Console
    }
    
    // Addresses collection
    match /addresses/{addressId} {
      allow read, write: if isSignedIn() && 
        resource.data.userId == request.auth.uid;
    }
    
    // Cart collection (local storage used instead)
    match /cart/{cartId} {
      allow read, write: if isSignedIn() && 
        resource.data.userId == request.auth.uid;
    }
    
    // Orders collection
    match /orders/{orderId} {
      allow read: if isSignedIn() && 
        resource.data.userId == request.auth.uid;
      allow create: if isSignedIn();
      allow update, delete: if false; // Orders are immutable
    }
    
    // Reviews collection
    match /reviews/{reviewId} {
      allow read: if true; // Public
      allow create: if isSignedIn();
      allow update, delete: if isSignedIn() && 
        resource.data.userId == request.auth.uid;
    }
  }
}
```

### Bước 6: Seed Sample Data

**Cách 1: Chạy từ SetupActivity**
```java
// Uncomment trong SetupActivity.java
// Run app → Navigate to SetupActivity → Click "Seed Data"
```

**Cách 2: Manual via Firebase Console**
- Collection: `products`
- Add documents với cấu trúc từ MockDataSource

**Cách 3: Import JSON**
```bash
# Sử dụng Firebase CLI
firebase firestore:import ./data.json
```

---

## 📊 Firestore Collections Structure

### `users`
```json
{
  "uid": "string (auto)",
  "name": "string",
  "email": "string",
  "phone": "string | null",
  "avatarUrl": "string | null",
  "createdAt": "timestamp"
}
```

### `products`
```json
{
  "id": "string (document ID)",
  "name": "string",
  "description": "string",
  "price": "number (double)",
  "category": "string (Mouse|Keyboard|Headset|Screen)",
  "brand": "string",
  "mainImageUrl": "string",
  "imageUrls": ["string"],
  "stock": "number (int)",
  "rating": "number (float)",
  "reviewCount": "number (int)",
  "techSpecs": ["string"],
  "featured": "boolean",
  "createdAt": "timestamp"
}
```

### `addresses`
```json
{
  "id": "string (auto)",
  "userId": "string",
  "fullName": "string",
  "phone": "string",
  "addressLine": "string",
  "city": "string",
  "district": "string",
  "ward": "string",
  "isDefault": "boolean"
}
```

### `orders`
```json
{
  "id": "string (auto)",
  "userId": "string",
  "items": [
    {
      "productId": "string",
      "productName": "string",
      "productImage": "string",
      "productPrice": "number",
      "quantity": "number"
    }
  ],
  "subtotal": "number",
  "shippingFee": "number",
  "total": "number",
  "status": "string (PENDING|CONFIRMED|SHIPPING|DELIVERED|CANCELLED)",
  "paymentMethod": "string (COD|BANKING)",
  "shippingAddress": {
    "fullName": "string",
    "phone": "string",
    "addressLine": "string",
    "city": "string",
    "district": "string",
    "ward": "string"
  },
  "createdAt": "timestamp"
}
```

### `reviews`
```json
{
  "id": "string (auto)",
  "productId": "string",
  "userId": "string",
  "userName": "string",
  "userAvatar": "string | null",
  "rating": "number (float 0-5)",
  "comment": "string",
  "createdAt": "timestamp"
}
```

---

## 🔄 Toggle Between Mock & Firebase

### Option 1: AppConfig (Recommended)
```java
// utils/AppConfig.java
public static final boolean USE_FIREBASE = true; // or false
```

### Option 2: Per Repository
Mỗi repository có flag riêng:
```java
// AuthRepository.java
private static final boolean USE_MOCK_DATA = false;

// ProductRepository.java
private static final boolean USE_MOCK_DATA = false;

// OrderRepository.java
private static final boolean USE_MOCK_DATA = false;

// AddressRepository.java
private static final boolean USE_MOCK_DATA = false;
```

**Mock Mode Benefits:**
- ✅ No Firebase setup needed
- ✅ Offline testing
- ✅ Fast development
- ✅ No costs

**Firebase Mode Benefits:**
- ✅ Real-time sync
- ✅ Multi-device support
- ✅ Production-ready
- ✅ Scalable

---

## 🧪 Testing Flow

### 1. Test với Mock Data (Local)
```java
USE_FIREBASE = false
```
- Chạy app offline
- Không cần google-services.json
- 12 products từ MockDataSource
- Cart lưu trong SharedPreferences

### 2. Test với Firebase (Online)
```java
USE_FIREBASE = true
```
- Cần google-services.json
- Cần internet connection
- Products từ Firestore
- Auth qua Firebase Auth

### 3. Hybrid Testing
- Auth: Firebase
- Products: Firestore
- Cart: Local (SharedPreferences)
- Orders: Firestore

---

## 📱 App Flow với Firebase

```
1. App Starts
   ↓
2. GamingGearApp.onCreate()
   → Initialize AppContextProvider
   ↓
3. MainActivity.onCreate()
   → Check SharedPrefsManager.isLoggedIn()
   ↓
4a. NOT Logged In                    4b. Logged In
    → LoginActivity                      → Load HomeFragment
    → Firebase Auth Login                → ProductRepository.getAllProducts()
    → Save userId to SharedPrefs         → Firestore query
    → Navigate to MainActivity           → Display products
   ↓
5. User Actions
   → Add to Cart (Local)
   → View Product Details (Firestore)
   → Checkout
   → Create Order (Firestore)
   → Save Address (Firestore)
```

---

## 🐛 Troubleshooting

### Error: "Default FirebaseApp is not initialized"
**Solution:**
```java
// Check google-services.json exists in app/
// Sync Gradle
// Rebuild project
```

### Error: "Permission denied" in Firestore
**Solution:**
```javascript
// Update Firestore rules to allow test mode
match /{document=**} {
  allow read, write: if request.time < timestamp.date(2026, 1, 1);
}
```

### Products not loading
**Solution:**
```java
// Check Logcat for errors
// Verify internet connection
// Check Firestore has products collection
// Verify USE_MOCK_DATA = false
```

### Login fails
**Solution:**
```
1. Check Email/Password is enabled in Firebase Console
2. Verify internet connection
3. Check Logcat for error messages
4. Try creating user via Firebase Console first
```

---

## 📈 Performance Optimization

### 1. Firestore Indexes
Tạo composite indexes cho queries phức tạp:
```
Firebase Console → Firestore → Indexes
```

Ví dụ index cho products:
```
Collection: products
Fields: category (Ascending), featured (Descending)
```

### 2. Image Caching
Glide đã tự động cache:
```java
Glide.with(context)
    .load(imageUrl)
    .diskCacheStrategy(DiskCacheStrategy.ALL)
    .into(imageView);
```

### 3. Pagination (TODO)
```java
// Load products in batches
Query query = db.collection("products")
    .orderBy("createdAt")
    .limit(20);
```

---

## 🔐 Security Best Practices

### 1. Never commit google-services.json
```gitignore
# .gitignore
google-services.json
```

### 2. Use Environment Variables
```gradle
// Store sensitive data in local.properties
def localProperties = new Properties()
localProperties.load(new FileInputStream(rootProject.file("local.properties")))
```

### 3. Implement Rate Limiting
```javascript
// Firestore rules with rate limiting
allow write: if request.time > resource.data.lastUpdated + duration.value(1, 's');
```

---

## 🚀 Production Checklist

- [ ] Enable Firebase Authentication
- [ ] Set up Firestore security rules (production mode)
- [ ] Configure Firebase Analytics
- [ ] Enable Firebase Crashlytics
- [ ] Set up Cloud Functions for backend logic
- [ ] Configure Firebase Storage rules
- [ ] Add proper error handling
- [ ] Implement retry logic for network failures
- [ ] Add loading states
- [ ] Test offline scenarios
- [ ] Monitor Firebase usage and costs

---

## 📞 Support Resources

- [Firebase Documentation](https://firebase.google.com/docs)
- [Firestore Best Practices](https://firebase.google.com/docs/firestore/best-practices)
- [Firebase Authentication](https://firebase.google.com/docs/auth)
- [Android Firestore Guide](https://firebase.google.com/docs/firestore/quickstart)

---

**Status:** ✅ Firebase Integration Complete

**Features:**
- ✅ Firebase Auth (Login/Register)
- ✅ Firestore (Products, Orders, Addresses, Reviews)
- ✅ Mock/Firebase Toggle
- ✅ Data Seeder
- ✅ Error Handling
- ✅ Logging

**Next Steps:**
1. Setup Firebase project
2. Add google-services.json
3. Seed sample data
4. Test authentication
5. Verify Firestore operations
