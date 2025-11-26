# Firebase Setup Guide for Gaming Gear App 🔥

## Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Click "Add project"
3. Enter project name: **Gaming Gear**
4. Accept Firebase terms
5. Enable Google Analytics (optional)
6. Click "Create project"

---

## Step 2: Add Android App to Firebase

1. In Firebase Console, click "Android" icon
2. Enter Android package name: `com.example.gaminggear`
3. Enter app nickname: **Gaming Gear Android**
4. Enter SHA-1 (optional, for future Google Sign-In)
5. Click "Register app"

---

## Step 3: Download google-services.json

1. Download the `google-services.json` file
2. Place it in: `app/google-services.json`
3. **Important**: This file is already in the project, replace it with your own!

---

## Step 4: Enable Firebase Authentication

1. In Firebase Console, go to **Authentication**
2. Click "Get started"
3. Go to "Sign-in method" tab
4. Click "Email/Password"
5. Enable **Email/Password** provider
6. Click "Save"

---

## Step 5: Create Firestore Database

1. In Firebase Console, go to **Firestore Database**
2. Click "Create database"
3. Select "Start in **test mode**" (for development)
4. Choose location: **asia-southeast1** (or closest to you)
5. Click "Enable"

---

## Step 6: Configure Firestore Security Rules

Replace default rules with these for development:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Allow read/write for authenticated users
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
    
    match /products/{productId} {
      allow read: if true; // Public read
      allow write: if request.auth != null; // Authenticated write
    }
    
    match /addresses/{addressId} {
      allow read, write: if request.auth != null && 
        resource.data.userId == request.auth.uid;
    }
    
    match /cart/{cartId} {
      allow read, write: if request.auth != null && 
        resource.data.userId == request.auth.uid;
    }
    
    match /orders/{orderId} {
      allow read, write: if request.auth != null && 
        resource.data.userId == request.auth.uid;
    }
    
    match /reviews/{reviewId} {
      allow read: if true; // Public read
      allow write: if request.auth != null;
    }
    
    match /categories/{categoryId} {
      allow read: if true; // Public read
      allow write: if request.auth != null;
    }
  }
}
```

---

## Step 7: Add Sample Products (Optional)

Go to Firestore Console and create `products` collection with sample data:

### Product 1: Gaming Mouse
```json
{
  "id": "mouse_001",
  "name": "Logitech G Pro X Superlight",
  "description": "Ultra-lightweight wireless gaming mouse with HERO 25K sensor",
  "price": 149.99,
  "category": "Mouse",
  "brand": "Logitech",
  "imageUrls": [
    "https://via.placeholder.com/400x400/1A0B2E/FFFFFF?text=Logitech+Mouse"
  ],
  "stock": 50,
  "rating": 4.8,
  "reviewCount": 1250,
  "techSpecs": {
    "DPI": "25,000",
    "Weight": "63g",
    "Connectivity": "Wireless",
    "Battery Life": "70 hours"
  },
  "featured": true
}
```

### Product 2: Gaming Keyboard
```json
{
  "id": "keyboard_001",
  "name": "Razer BlackWidow V3 Pro",
  "description": "Mechanical wireless gaming keyboard with Razer Green switches",
  "price": 229.99,
  "category": "Keyboard",
  "brand": "Razer",
  "imageUrls": [
    "https://via.placeholder.com/400x400/D32F2F/FFFFFF?text=Razer+Keyboard"
  ],
  "stock": 35,
  "rating": 4.6,
  "reviewCount": 890,
  "techSpecs": {
    "Switch Type": "Razer Green Mechanical",
    "Connectivity": "Wireless + Wired",
    "Battery Life": "200 hours",
    "RGB": "Chroma RGB"
  },
  "featured": true
}
```

### Product 3: Gaming Headset
```json
{
  "id": "headset_001",
  "name": "SteelSeries Arctis 7+",
  "description": "Lossless 2.4GHz wireless gaming headset with 30-hour battery",
  "price": 169.99,
  "category": "Headset",
  "brand": "SteelSeries",
  "imageUrls": [
    "https://via.placeholder.com/400x400/1A0B2E/FFFFFF?text=SteelSeries+Headset"
  ],
  "stock": 42,
  "rating": 4.7,
  "reviewCount": 1100,
  "techSpecs": {
    "Driver": "40mm Neodymium",
    "Connectivity": "2.4GHz Wireless",
    "Battery Life": "30+ hours",
    "Microphone": "Retractable ClearCast"
  },
  "featured": true
}
```

### Product 4: Gaming Monitor
```json
{
  "id": "screen_001",
  "name": "ASUS ROG Swift PG279QM",
  "description": "27-inch 1440p 240Hz Fast IPS Gaming Monitor with G-SYNC",
  "price": 699.99,
  "category": "Screen",
  "brand": "ASUS",
  "imageUrls": [
    "https://via.placeholder.com/400x400/D32F2F/FFFFFF?text=ASUS+Monitor"
  ],
  "stock": 18,
  "rating": 4.9,
  "reviewCount": 650,
  "techSpecs": {
    "Size": "27 inches",
    "Resolution": "2560x1440 (QHD)",
    "Refresh Rate": "240Hz",
    "Panel Type": "Fast IPS",
    "Response Time": "1ms GTG"
  },
  "featured": true
}
```

---

## Step 8: Enable Firebase Storage (Required cho upload ảnh)

### 8.1. Tạo Firebase Storage

1. Vào Firebase Console: https://console.firebase.google.com/project/gaminggear-4c521/storage
2. Click **"Get started"**
3. Chọn **"Start in test mode"** (cho development)
4. Click **"Next"**
5. Chọn location: **asia-southeast1** (hoặc gần bạn nhất)
6. Click **"Done"**

### 8.2. Cấu hình Storage Security Rules (Development)

Trong Firebase Console > Storage > Rules tab, thay thế rules mặc định bằng:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Allow authenticated users to upload images
    match /product_images/{imageId} {
      allow read: if true; // Public read
      allow write: if request.auth != null && 
                   request.resource.size < 5 * 1024 * 1024 && // Max 5MB
                   request.resource.contentType.matches('image/.*'); // Only images
    }
    
    match /review_images/{userId}/{imageId} {
      allow read: if true;
      allow write: if request.auth != null && 
                   request.auth.uid == userId &&
                   request.resource.size < 5 * 1024 * 1024 &&
                   request.resource.contentType.matches('image/.*');
    }
    
    match /user_avatars/{userId} {
      allow read: if true;
      allow write: if request.auth != null && 
                   request.auth.uid == userId &&
                   request.resource.size < 2 * 1024 * 1024 &&
                   request.resource.contentType.matches('image/.*');
    }
  }
}
```

### 8.3. Cấu hình Storage Security Rules (Production)

Khi release app, nâng cấp rules để bảo mật hơn:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Helper functions
    function isSignedIn() {
      return request.auth != null;
    }
    
    function isValidImage() {
      return request.resource.contentType.matches('image/.*') &&
             request.resource.contentType.matches('image/(jpeg|png|jpg|webp)');
    }
    
    // Product images - only admin can write
    match /product_images/{imageId} {
      allow read: if true;
      allow write: if false; // Upload via Firebase Console only
    }
    
    // Review images - users can upload their own
    match /review_images/{userId}/{imageId} {
      allow read: if true;
      allow write: if isSignedIn() && 
                   request.auth.uid == userId &&
                   request.resource.size < 5 * 1024 * 1024 &&
                   isValidImage();
      allow delete: if isSignedIn() && request.auth.uid == userId;
    }
    
    // User avatars
    match /user_avatars/{userId} {
      allow read: if true;
      allow write: if isSignedIn() && 
                   request.auth.uid == userId &&
                   request.resource.size < 2 * 1024 * 1024 &&
                   isValidImage();
      allow delete: if isSignedIn() && request.auth.uid == userId;
    }
  }
}
```

### 8.4. Folder Structure trong Storage

App sẽ tạo các folder sau:
- `product_images/` - Ảnh sản phẩm
- `review_images/{userId}/` - Ảnh review của từng user
- `user_avatars/{userId}` - Avatar của user

### 8.5. Lợi ích của Firebase Storage

✅ **Upload ảnh review**: User có thể đính kèm ảnh khi review sản phẩm  
✅ **Upload avatar**: User có thể đổi ảnh đại diện  
✅ **CDN tự động**: Ảnh được cache và phân phối nhanh  
✅ **Resize tự động**: Có thể tích hợp Cloud Functions để resize ảnh  
✅ **Bảo mật**: Chỉ owner mới xóa được ảnh của mình

---

## Step 9: Test the App

1. Build and run the app
2. Create a test account via Register screen
3. Check Firebase Authentication to see the new user
4. Try adding products to cart
5. Test checkout flow

---

## Step 10: Production Security Rules

Before releasing to production, update Firestore rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Helper function
    function isSignedIn() {
      return request.auth != null;
    }
    
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    
    match /users/{userId} {
      allow read: if isSignedIn();
      allow create: if isSignedIn();
      allow update, delete: if isSignedIn() && isOwner(userId);
    }
    
    match /products/{productId} {
      allow read: if true;
      allow write: if false; // Admin only (use Firebase Console)
    }
    
    match /addresses/{addressId} {
      allow read, write: if isSignedIn() && 
        resource.data.userId == request.auth.uid;
    }
    
    match /cart/{cartId} {
      allow read, write: if isSignedIn() && 
        resource.data.userId == request.auth.uid;
    }
    
    match /orders/{orderId} {
      allow read: if isSignedIn() && 
        resource.data.userId == request.auth.uid;
      allow create: if isSignedIn();
      allow update, delete: if false; // Orders cannot be modified
    }
    
    match /reviews/{reviewId} {
      allow read: if true;
      allow create: if isSignedIn();
      allow update, delete: if isSignedIn() && 
        resource.data.userId == request.auth.uid;
    }
  }
}
```

---

## Troubleshooting

### App crashes on startup
- Check if `google-services.json` is in `app/` directory
- Verify package name matches: `com.example.gaminggear`
- Rebuild project: `Build > Clean Project` then `Build > Rebuild Project`

### "No such module FirebaseAuth" error
- Sync Gradle files: `File > Sync Project with Gradle Files`
- Check internet connection
- Verify `google-services` plugin is in `build.gradle.kts`

### Login fails silently
- Check Firebase Authentication is enabled
- Check Email/Password provider is enabled
- Look at Logcat for error messages
- Verify internet connection

### Products don't load
- Check Firestore database has `products` collection
- Check Firestore rules allow read access
- Check internet connection
- Look at Logcat for Firestore errors

### Can't add to cart
- Check user is logged in
- Check Firestore rules allow write to `cart` collection
- Check internet connection

---

## Firebase Console URLs

- **Project Overview**: https://console.firebase.google.com/project/YOUR_PROJECT_ID
- **Authentication**: https://console.firebase.google.com/project/YOUR_PROJECT_ID/authentication
- **Firestore**: https://console.firebase.google.com/project/YOUR_PROJECT_ID/firestore
- **Storage**: https://console.firebase.google.com/project/YOUR_PROJECT_ID/storage

---

## Next Steps

1. ✅ Complete Firebase setup
2. ✅ Test all features
3. 📱 Add more sample products
4. 🎨 Customize colors and branding
5. 🚀 Deploy to Google Play Store

---

**Important**: Keep your `google-services.json` secure and never commit it to public repositories!
