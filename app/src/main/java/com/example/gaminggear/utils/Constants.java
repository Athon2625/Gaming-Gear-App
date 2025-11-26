package com.example.gaminggear.utils;

public class Constants {
    // Firebase Collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_PRODUCTS = "products";
    public static final String COLLECTION_ADDRESSES = "addresses";
    public static final String COLLECTION_CART = "cart";
    public static final String COLLECTION_ORDERS = "orders";
    public static final String COLLECTION_REVIEWS = "reviews";
    public static final String COLLECTION_CATEGORIES = "categories";
    public static final String COLLECTION_FAVORITES = "favorites";
    public static final String COLLECTION_PROMO_CODES = "promo_codes";
    public static final String COLLECTION_COMMENTS = "comments";

    // Product Categories
    public static final String CATEGORY_MOUSE = "Mouse";
    public static final String CATEGORY_KEYBOARD = "Keyboard";
    public static final String CATEGORY_HEADSET = "Headset";
    public static final String CATEGORY_SCREEN = "Screen";
    public static final String CATEGORY_CONTROLLER = "Controller";
    public static final String CATEGORY_CHAIR = "Gaming Chair";
    public static final String CATEGORY_MOUSEPAD = "Mousepad";
    public static final String CATEGORY_WEBCAM = "Webcam";
    public static final String CATEGORY_SPEAKER = "Speaker";
    
    // Category Image URLs
    public static final String CATEGORY_IMG_ALL = "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=200&h=200&fit=crop&q=80";
    public static final String CATEGORY_IMG_MOUSE = "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=200&h=200&fit=crop&q=80";
    public static final String CATEGORY_IMG_KEYBOARD = "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=200&h=200&fit=crop&q=80";
    public static final String CATEGORY_IMG_HEADSET = "https://images.unsplash.com/photo-1599669454699-248893623440?w=200&h=200&fit=crop&q=80";
    public static final String CATEGORY_IMG_SCREEN = "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=200&h=200&fit=crop&q=80";
    public static final String CATEGORY_IMG_CONTROLLER = "https://images.unsplash.com/photo-1592840062661-eb5d4fd8b32b?w=200&h=200&fit=crop&q=80";
    public static final String CATEGORY_IMG_CHAIR = "https://images.unsplash.com/photo-1598550476439-6847785fcea6?w=200&h=200&fit=crop&q=80";
    public static final String CATEGORY_IMG_MOUSEPAD = "https://images.unsplash.com/photo-1625842268584-8f3296236761?w=200&h=200&fit=crop&q=80";
    public static final String CATEGORY_IMG_WEBCAM = "https://images.unsplash.com/photo-1614624532983-4ce03382d63d?w=200&h=200&fit=crop&q=80";
    public static final String CATEGORY_IMG_SPEAKER = "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=200&h=200&fit=crop&q=80";

    // Order Status
    public static final String ORDER_STATUS_PENDING = "PENDING";
    public static final String ORDER_STATUS_CONFIRMED = "CONFIRMED";
    public static final String ORDER_STATUS_SHIPPING = "SHIPPING";
    public static final String ORDER_STATUS_DELIVERED = "DELIVERED";
    public static final String ORDER_STATUS_CANCELLED = "CANCELLED";

    // Payment Methods
    public static final String PAYMENT_COD = "COD";
    public static final String PAYMENT_BANKING = "BANKING";

    // Shipping Fee
    public static final double SHIPPING_FEE = 30000; // 30,000 VND or $30

    // SharedPreferences Keys
    public static final String PREF_NAME = "GamingGearPrefs";
    public static final String KEY_USER_ID = "userId";
    public static final String KEY_USER_NAME = "userName";
    public static final String KEY_USER_EMAIL = "userEmail";
    public static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    // Intent Extra Keys
    public static final String EXTRA_PRODUCT_ID = "productId";
    public static final String EXTRA_ADDRESS_ID = "addressId";
    public static final String EXTRA_ORDER_ID = "orderId";
    public static final String EXTRA_CATEGORY = "category";

    // Request Codes
    public static final int REQUEST_CODE_ADDRESS = 1001;
    public static final int REQUEST_CODE_CHECKOUT = 1002;

    // ViewPager Auto-Scroll Delay
    public static final long BANNER_AUTO_SCROLL_DELAY = 3000; // 3 seconds

    // Guest user id for local carts when user is not logged in
    public static final String GUEST_USER_ID = "guest_user";
}
