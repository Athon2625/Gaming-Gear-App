# 🚀 Quick Start Guide - GamingGear App

## 🎯 Choose Your Mode

### Option A: Mock Data Mode (No Firebase Setup)
**Perfect for:** Testing UI, offline development, quick demo

```java
// 1. Open: app/src/main/java/com/example/gaminggear/utils/AppConfig.java
// 2. Set:
public static final boolean USE_FIREBASE = false;

// 3. Build and run
./gradlew installDebug

// 4. Login by LONG-PRESSING the Login button
// 5. Browse 12 mock products
```

**✅ Pros:**
- No setup required
- Works offline
- Instant start
- 12 sample products included

**❌ Cons:**
- Data not persisted (except cart in local storage)
- No real authentication
- Orders not saved

---

### Option B: Firebase Mode (Full Backend)
**Perfect for:** Production, real data, multi-device sync

#### Step 1: Firebase Project Setup (5 minutes)

```bash
1. Go to: https://console.firebase.google.com
2. Click "Add project"
3. Project name: "GamingGear"
4. Enable Google Analytics: Optional
5. Click "Create project"
```

#### Step 2: Add Android App (3 minutes)

```bash
1. Click Android icon
2. Package name: com.example.gaminggear
3. App nickname: GamingGear Android
4. Download google-services.json
5. Move file to: app/google-services.json
```

#### Step 3: Enable Firebase Services (2 minutes)

**Authentication:**
```
Firebase Console → Authentication → Get Started
→ Sign-in method → Email/Password → Enable → Save
```

**Firestore Database:**
```
Firebase Console → Firestore Database → Create database
→ Start in TEST MODE
→ Location: asia-southeast1 (or closest)
→ Enable
```

#### Step 4: Configure App

```java
// Open: app/src/main/java/com/example/gaminggear/utils/AppConfig.java
public static final boolean USE_FIREBASE = true;
```

#### Step 5: Sync & Build

```bash
# In Android Studio:
File → Sync Project with Gradle Files

# OR in terminal:
./gradlew clean build
./gradlew installDebug
```

#### Step 6: Seed Sample Data (Optional)

**Method 1: Via App**
```
1. Run app
2. Long-press Login button to bypass auth
3. Navigate to SetupActivity (if available)
4. Click "Seed Products to Firebase"
```

**Method 2: Manual in Firebase Console**
```
1. Go to Firestore Console
2. Create collection: products
3. Add documents with this structure:
{
  "id": "logitech-g502",
  "name": "Logitech G502 HERO",
  "price": 1299000,
  "category": "Mouse",
  "brand": "Logitech",
  "mainImageUrl": "https://...",
  "stock": 50,
  "rating": 4.8,
  "reviewCount": 1245,
  "featured": true
}
```

**Method 3: Copy from MockDataSource**
- See: `app/src/main/java/com/example/gaminggear/data/MockDataSource.java`
- Copy product data to Firestore Console

#### Step 7: Test

```
✅ Register new account (email + password)
✅ Login
✅ Browse products (loaded from Firestore)
✅ Add to cart
✅ Checkout (order saved to Firestore)
```

---

## 🔍 Verify Setup

### Check Firebase Integration

```bash
# Open Logcat in Android Studio
# Filter: Tag = "AuthRepository" or "ProductRepository"

# You should see:
✅ "Firestore initialized"
✅ "Firebase initialized successfully"
✅ "Loaded X products from Firestore"
```

### Check Mock Mode

```bash
# Logcat should show:
✅ "Using mock data"
✅ App shows: "🧪 Mock Data Mode" toast
```

---

## 🎮 Features Available

| Feature | Mock Mode | Firebase Mode |
|---------|-----------|---------------|
| 👤 User Registration | ❌ Bypass only | ✅ Real accounts |
| 🔐 Login | ✅ Long-press | ✅ Email/Password |
| 🛍️ Browse Products | ✅ 12 local | ✅ Firestore |
| 🔍 Search | ✅ Local filter | ✅ Firestore query |
| 🛒 Shopping Cart | ✅ Local storage | ✅ Local storage |
| 📦 Checkout | ⚠️ Not saved | ✅ Saved to Firestore |
| 📍 Addresses | ⚠️ Not saved | ✅ Saved to Firestore |
| ⭐ Reviews | ✅ Mock data | ✅ Firestore |
| 📱 Multi-device | ❌ | ✅ Real-time sync |

---

## 🐛 Common Issues

### 1. App crashes on startup
```
❌ Error: "Default FirebaseApp is not initialized"

✅ Solution:
1. Check google-services.json exists in app/
2. File → Sync Project with Gradle Files
3. Build → Clean Project → Rebuild Project
```

### 2. Products not loading
```
❌ Screen shows empty or "No products"

✅ Solution (Mock Mode):
- Verify USE_FIREBASE = false in AppConfig.java
- Check USE_MOCK_DATA = true in ProductRepository.java

✅ Solution (Firebase Mode):
- Check internet connection
- Verify Firestore has products collection
- Check Logcat for errors
```

### 3. Login fails
```
❌ "Login failed" or crashes

✅ Solution (Mock Mode):
- LONG-PRESS the Login button (don't tap)

✅ Solution (Firebase Mode):
- Check Email/Password is enabled in Firebase Console
- Try registering new account first
- Check Logcat for Firebase Auth errors
```

### 4. Permission denied in Firestore
```
❌ Error: "Missing or insufficient permissions"

✅ Solution:
1. Go to Firebase Console → Firestore → Rules
2. Use test mode rules:

rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.time < timestamp.date(2026, 1, 1);
    }
  }
}

3. Click "Publish"
```

---

## 📱 Test User Flow

### First Time User Journey

```
1. Launch App
   ↓
2. See Login Screen
   ↓
3a. MOCK MODE:                    3b. FIREBASE MODE:
    Long-press Login button           Tap "Register"
    ↓                                 ↓
4. Enter test account              Enter email + password
   test@example.com                Email: your@email.com
   ↓                                Password: ••••••••
5. Bypass to MainActivity          ↓
   ↓                                Real registration
6. Browse Products                 ↓
   ↓                                Login with credentials
7. Add to Cart                     ↓
   ↓                                Browse Products
8. Checkout                        ↓
   ↓                                Add to Cart
9. ⚠️ Order not saved               ↓
                                   Checkout
                                   ↓
                                   ✅ Order saved to Firestore
```

---

## 🔧 Development Tips

### Switch Modes Quickly

```java
// For UI testing:
USE_FIREBASE = false → Fast, offline, no setup

// For backend testing:
USE_FIREBASE = true → Real data, requires Firebase

// For hybrid (Auth only):
// AuthRepository: USE_MOCK_DATA = false
// ProductRepository: USE_MOCK_DATA = true
// OrderRepository: USE_MOCK_DATA = true
```

### Debug Mode

```java
// Enable detailed logging
AppConfig.DEBUG = true

// Then check Logcat:
Tag: AuthRepository
Tag: ProductRepository
Tag: OrderRepository
Tag: AddressRepository
```

### Test Data

```java
// Mock Mode: 12 products auto-loaded
// Firebase Mode: Need to seed data first

// Quick seed (if SetupActivity available):
1. Login (long-press)
2. Open SetupActivity
3. Click "Seed Data"
4. Wait for "12/12 products uploaded"
```

---

## 📚 Next Steps

After successful setup:

1. **Customize Products**
   - Edit MockDataSource.java for mock products
   - Add products via Firebase Console for real products

2. **Customize Theme**
   - Edit `res/values/colors.xml`
   - Modify `res/values/themes.xml`

3. **Add Features**
   - Order history (already structured)
   - Favorites sync (local only for now)
   - Product reviews submission
   - User profile editing

4. **Deploy**
   - Generate signed APK
   - Upload to Google Play Console
   - Monitor Firebase Analytics

---

## 🎯 Quick Command Reference

```bash
# Build Debug APK
./gradlew assembleDebug

# Install to device
./gradlew installDebug

# Clean build
./gradlew clean build

# Check dependencies
./gradlew dependencies

# Lint check
./gradlew lint

# Run tests
./gradlew test
```

---

## 📞 Need Help?

**Documentation:**
- [FIREBASE_INTEGRATION.md](FIREBASE_INTEGRATION.md) - Complete Firebase guide
- [FIREBASE_SETUP.md](FIREBASE_SETUP.md) - Original setup guide
- [FIREBASE_CHANGES.md](FIREBASE_CHANGES.md) - What changed
- [README.md](README.md) - Full project overview

**Firebase Resources:**
- [Firebase Console](https://console.firebase.google.com)
- [Firebase Documentation](https://firebase.google.com/docs)
- [Firebase Support](https://firebase.google.com/support)

**Android Resources:**
- [Android Developer Guide](https://developer.android.com)
- [Material Design](https://material.io/design)

---

**Time to Start:** 
- Mock Mode: **~2 minutes** ⚡
- Firebase Mode: **~15 minutes** (first time)

**Choose your path and start building! 🚀**
