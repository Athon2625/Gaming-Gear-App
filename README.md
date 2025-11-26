# Gaming Gear E-Commerce Android App 🎮

Complete Android e-commerce application for gaming equipment with Firebase integration.

## ✅ Phase 2 - 100% COMPLETED + Firebase Integration

### Architecture: MVVM (Model-View-ViewModel)
- **Package Structure**: Package-by-feature organization
- **Language**: Java (JDK 21)
- **UI**: Material Design 3 with ViewBinding
- **Backend**: Firebase (Auth, Firestore, Storage, Analytics) - **FULLY INTEGRATED**
- **Data Mode**: Toggle between Mock Data and Firebase

---

## 🔥 Firebase Integration Status

### ✅ Completed Features
- **Authentication**: Full Firebase Auth implementation
- **Firestore**: Products, Orders, Addresses, Reviews
- **Data Seeder**: Import mock data to Firestore
- **Mock/Firebase Toggle**: Easy switch via AppConfig
- **Error Handling**: Comprehensive logging and fallbacks

### Configuration
```java
// utils/AppConfig.java
public static final boolean USE_FIREBASE = true; // Set to false for mock mode
```

**See [FIREBASE_INTEGRATION.md](FIREBASE_INTEGRATION.md) for complete setup guide**

---

## 📁 Project Structure

```
app/src/main/java/com/example/gaminggear/
├── model/              # Data Models (7 classes)
│   ├── User.java
│   ├── Product.java
│   ├── Address.java
│   ├── CartItem.java
│   ├── Order.java
│   ├── Review.java
│   └── Category.java
│
├── repository/         # Data Layer with Firebase (5 repositories)
│   ├── AuthRepository.java
│   ├── ProductRepository.java
│   ├── CartRepository.java
│   ├── AddressRepository.java
│   └── OrderRepository.java
│
├── viewmodel/          # ViewModel Layer with LiveData (5 ViewModels)
│   ├── AuthViewModel.java
│   ├── ProductViewModel.java
│   ├── CartViewModel.java
│   ├── AddressViewModel.java
│   └── OrderViewModel.java
│
├── adapter/            # RecyclerView Adapters (6 adapters)
│   ├── ProductAdapter.java
│   ├── CategoryAdapter.java
│   ├── CartAdapter.java
│   ├── BannerAdapter.java
│   ├── AddressAdapter.java
│   └── ReviewAdapter.java
│
├── features/           # Feature Modules
│   ├── auth/
│   │   ├── LoginActivity.java
│   │   └── RegisterActivity.java
│   ├── home/
│   │   └── HomeFragment.java
│   ├── cart/
│   │   └── CartFragment.java
│   ├── favorites/
│   │   └── FavoritesFragment.java
│   ├── profile/
│   │   └── ProfileFragment.java
│   ├── product/
│   │   └── ProductDetailActivity.java
│   ├── address/
│   │   ├── AddressListActivity.java
│   │   └── AddAddressActivity.java
│   └── checkout/
│       └── CheckoutActivity.java
│
├── utils/              # Utilities
│   ├── Constants.java
│   └── SharedPrefsManager.java
│
└── MainActivity.java   # Bottom Navigation Container
```

---

## 🎨 Color Theme

- **Primary Red**: `#D32F2F` - Buttons, prices, highlights
- **Galaxy Gradient**: `#1A0B2E → #000000` - Headers, backgrounds
- **Pure White**: `#FFFFFF` - Content areas
- **Text Primary**: `#212121`
- **Text Secondary**: `#757575`

---

## 🚀 Features Implemented

### 1. Authentication (Firebase Auth)
- ✅ Login with email/password
- ✅ User registration
- ✅ Session management with SharedPreferences
- ✅ Auto-login on app restart
- ✅ Logout functionality

### 2. Home Screen
- ✅ Auto-scrolling banner (ViewPager2, 3s interval)
- ✅ Categories horizontal list (Mouse, Keyboard, Headset, Screen)
- ✅ Product grid with 2 columns
- ✅ Real-time search functionality
- ✅ Category filtering
- ✅ Filter button (ready for BottomSheet)

### 3. Product Detail
- ✅ Product image display (Glide)
- ✅ Product name, price, brand, stock
- ✅ Rating bar and review count
- ✅ Technical specifications
- ✅ Customer reviews list
- ✅ Add to cart FloatingActionButton
- ✅ Favorite toggle button

### 4. Shopping Cart
- ✅ Cart items list with images
- ✅ Quantity controls (+/- buttons)
- ✅ Remove item functionality
- ✅ Cart total calculation
- ✅ Empty cart state
- ✅ Navigate to checkout

### 5. Address Book
- ✅ Address list with default selection
- ✅ Add new address form
- ✅ Edit existing address
- ✅ Delete address with confirmation
- ✅ Set default address
- ✅ Full address format (Ward, District, City)

### 6. Checkout Flow
- ✅ Display selected shipping address
- ✅ Change address option
- ✅ Payment method selection (COD/Banking)
- ✅ Order summary (Subtotal + Shipping Fee)
- ✅ Place order with Firebase
- ✅ Clear cart after order
- ✅ Order confirmation

### 7. Profile
- ✅ User avatar display
- ✅ User name and email
- ✅ My Addresses navigation
- ✅ Order history button (placeholder)
- ✅ Settings button (placeholder)
- ✅ Logout with session clear

---

## 📦 Dependencies

```gradle
// Firebase BOM 34.6.0 - ENABLED
- firebase-auth (Full implementation)
- firebase-firestore (Full implementation)
- firebase-storage (Enabled)
- firebase-analytics (Enabled)

// Lifecycle Components 2.8.7
- lifecycle-viewmodel
- lifecycle-livedata
- lifecycle-runtime

// UI Libraries
- Material Design 3
- ViewBinding
- ConstraintLayout
- RecyclerView 1.3.2
- ViewPager2 1.1.0
- CoordinatorLayout 1.2.0
- Fragment 1.8.5

// Image Loading
- Glide 4.16.0

// JSON Parsing
- Gson 2.11.0
```

---

## 🔥 Firebase Collections Structure

### `users`
```json
{
  "uid": "string",
  "name": "string",
  "email": "string",
  "phone": "string",
  "avatarUrl": "string",
  "createdAt": "timestamp"
}
```

### `products`
```json
{
  "id": "string",
  "name": "string",
  "description": "string",
  "price": "double",
  "category": "string",
  "brand": "string",
  "imageUrls": ["string"],
  "stock": "int",
  "rating": "float",
  "reviewCount": "int",
  "techSpecs": { "key": "value" },
  "featured": "boolean"
}
```

### `addresses`
```json
{
  "id": "string",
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

### `cart`
```json
{
  "id": "string",
  "userId": "string",
  "productId": "string",
  "productName": "string",
  "productImage": "string",
  "productPrice": "double",
  "quantity": "int"
}
```

### `orders`
```json
{
  "id": "string",
  "userId": "string",
  "items": [CartItem],
  "subtotal": "double",
  "shippingFee": "double",
  "total": "double",
  "status": "string",
  "paymentMethod": "string",
  "shippingAddress": Address,
  "createdAt": "timestamp"
}
```

### `reviews`
```json
{
  "id": "string",
  "productId": "string",
  "userId": "string",
  "userName": "string",
  "userAvatar": "string",
  "rating": "float",
  "comment": "string",
  "createdAt": "timestamp"
}
```

---

## 🏃 How to Run

### Option 1: With Firebase (Production)

1. **Setup Firebase**:
   - Follow complete guide: [FIREBASE_INTEGRATION.md](FIREBASE_INTEGRATION.md)
   - Create Firebase project at https://console.firebase.google.com
   - Add Android app: `com.example.gaminggear`
   - Download `google-services.json` → place in `app/` directory
   - Enable Firebase Authentication (Email/Password)
   - Create Firestore database

2. **Configure App**:
   ```java
   // utils/AppConfig.java
   public static final boolean USE_FIREBASE = true;
   ```

3. **Build & Run**:
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```

### Option 2: With Mock Data (Testing/Development)

1. **No Firebase setup needed**

2. **Configure App**:
   ```java
   // utils/AppConfig.java
   public static final boolean USE_FIREBASE = false;
   ```
   OR set `USE_MOCK_DATA = true` in each repository

3. **Build & Run**:
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```

4. **Login**:
   - Long-press Login button to bypass authentication
   - Uses local data from MockDataSource (12 products)

---

## 🎯 User Flow

```
LoginActivity
    ↓ (Login/Register)
MainActivity (Bottom Navigation)
    ├── HomeFragment
    │   ├── Search products
    │   ├── Filter by category
    │   └── Click product → ProductDetailActivity
    │       └── Add to cart
    ├── CartFragment
    │   ├── Update quantities
    │   ├── Remove items
    │   └── Checkout → CheckoutActivity
    │       ├── Select address → AddressListActivity
    │       │   └── Add/Edit → AddAddressActivity
    │       ├── Choose payment method
    │       └── Place order
    ├── FavoritesFragment (placeholder)
    └── ProfileFragment
        ├── My Addresses → AddressListActivity
        ├── Order History (placeholder)
        ├── Settings (placeholder)
        └── Logout → LoginActivity
```

---

## 📱 Screenshots Guide

Expected app screens:
1. **Login Screen**: Galaxy gradient background, Material TextInputLayouts
2. **Register Screen**: Name, email, password, confirm password fields
3. **Home Screen**: Banner carousel, categories, product grid
4. **Product Detail**: Large image, price in red, specs, reviews
5. **Cart Screen**: Items with quantity controls, total, checkout button
6. **Address List**: All addresses with default selection
7. **Add Address**: Form with full address fields
8. **Checkout**: Address, payment method, order summary
9. **Profile**: Avatar, user info, navigation buttons

---

## 🔧 Configuration

### Constants.java
- Firebase collection names
- Product categories (4 types)
- Order statuses (5 states)
- Payment methods (COD, Banking)
- Shipping fee: $30
- SharedPreferences keys
- Intent extra keys
- Banner auto-scroll delay: 3 seconds

### SharedPrefsManager.java
- Singleton pattern
- User session management
- Auto-save user ID, name, email
- Login state tracking

---

## 🎨 Custom Drawables

- `bg_galaxy_gradient.xml`: Linear gradient (135°)
- `bg_button_primary.xml`: Red rounded button (8dp)
- `bg_card_white.xml`: White card with rounded corners (12dp)
- `bg_button_outlined.xml`: Transparent with galaxy stroke
- `ic_home.xml`, `ic_cart.xml`, `ic_favorite.xml`, `ic_profile.xml`: Material Design icons

---

## ✨ Key Features Highlights

1. **MVVM Architecture**: Clean separation of concerns
2. **LiveData Observers**: Reactive UI updates
3. **Firebase Integration**: Real-time data sync
4. **ViewBinding**: Type-safe view access
5. **Glide Image Loading**: Efficient image caching
6. **Material Design 3**: Modern UI components
7. **Session Management**: Persistent login
8. **Error Handling**: User-friendly error messages
9. **Auto-scroll Banner**: Enhanced UX
10. **Category Filtering**: Quick product discovery

---

## 🚀 Ready for Production

All Phase 2 features are **100% complete** and ready for:
- ✅ Firebase backend setup
- ✅ User testing
- ✅ Product data population
- ✅ Google Play deployment

---

## 📞 Support

For issues or questions:
- Check Firebase Console for backend errors
- Verify `google-services.json` is in `app/` directory
- Ensure Firebase Authentication is enabled
- Check Firestore security rules

---

**Built with ❤️ for Gaming Gear enthusiasts**
