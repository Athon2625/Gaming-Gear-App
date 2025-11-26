package com.example.gaminggear.data;

import com.example.gaminggear.model.Category;
import com.example.gaminggear.model.Comment;
import com.example.gaminggear.model.Product;
import com.example.gaminggear.model.Review;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Mock data source for testing without Firebase
 */
public class MockDataSource {
    
    private static MockDataSource instance;
    
    public static MockDataSource getInstance() {
        if (instance == null) {
            instance = new MockDataSource();
        }
        return instance;
    }
    
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        
        // Gaming Mice
        products.add(createProduct(
            "logitech-g502",
            "Logitech G502 HERO",
            "High-performance gaming mouse with HERO 25K sensor",
            1299000,
            "Mouse",
            "Logitech",
            "logitech_g502_hero",
            Arrays.asList(
                "logitech_g502_hero",
                "logitech_g502_hero_1"
            ),
            50,
            4.8,
            1245,
            Arrays.asList("HERO 25K Sensor", "11 Programmable Buttons", "RGB Lighting", "Adjustable Weight", "Wired Connection"),
            true
        ));
        
        products.add(createProduct(
            "razer-viper-ultimate",
            "Razer Viper Ultimate",
            "Wireless gaming mouse with Focus+ 20K optical sensor",
            2999000,
            "Mouse",
            "Razer",
            "razer_viper_ultimate",
            Arrays.asList(
                "razer_viper_ultimate",
                "razer_viper_ultimate_1"
            ),
            35,
            4.7,
            892,
            Arrays.asList("Focus+ 20K Optical Sensor", "8 Programmable Buttons", "74g Ultra-lightweight", "Wireless Charging Dock", "70 Hour Battery Life"),
            true
        ));
        
        products.add(createProduct(
            "steelseries-rival-3",
            "SteelSeries Rival 3",
            "Budget-friendly gaming mouse with TrueMove Core sensor",
            590000,
            "Mouse",
            "SteelSeries",
            "steelseries_rival_3_1",
            Arrays.asList(
                "steelseries_rival_3_1",
                "steelseries_rival_3"
            ),
            80,
            4.5,
            2156,
            Arrays.asList("TrueMove Core 8500 CPI", "6 Programmable Buttons", "Split-Trigger Buttons", "RGB Lighting", "Lightweight Design"),
            false
        ));
        
        // Gaming Keyboards
        products.add(createProduct(
            "corsair-k70-rgb",
            "Corsair K70 RGB MK.2",
            "Mechanical gaming keyboard with Cherry MX switches",
            2799000,
            "Keyboard",
            "Corsair",
            "corsair_k70_rgb",
            Arrays.asList(
                "corsair_k70_rgb",
                "corsair_k70_rgb_1"
            ),
            45,
            4.7,
            1678,
            Arrays.asList("Cherry MX Red Switches", "Aircraft-Grade Aluminum Frame", "Per-Key RGB Backlighting", "Dedicated Media Keys", "Detachable Wrist Rest"),
            true
        ));
        
        products.add(createProduct(
            "razer-huntsman-elite",
            "Razer Huntsman Elite",
            "Opto-mechanical gaming keyboard with fastest switches",
            3999000,
            "Keyboard",
            "Razer",
            "razer_huntsman_elite",
            Arrays.asList(
                "razer_huntsman_elite",
                "razer_huntsman_elite_1"
            ),
            30,
            4.6,
            945,
            Arrays.asList("Razer Opto-Mechanical Switches", "Chroma RGB Lighting", "Multi-Function Digital Dial", "Magnetic Plush Wrist Rest", "Hybrid On-Board/Cloud Storage"),
            true
        ));
        
        products.add(createProduct(
            "logitech-g213",
            "Logitech G213 Prodigy",
            "RGB gaming keyboard with mech-dome keys",
            899000,
            "Keyboard",
            "Logitech",
            "logitech_g213",
            Arrays.asList(
                "logitech_g213",
                "logitech_g213_1"
            ),
            100,
            4.4,
            3421,
            Arrays.asList("Mech-Dome Keys", "RGB Lighting (5 zones)", "Integrated Palm Rest", "Media Controls", "Spill-Resistant Design"),
            false
        ));
        
        // Gaming Headsets
        products.add(createProduct(
            "hyperx-cloud-ii",
            "HyperX Cloud II",
            "Gaming headset with 7.1 virtual surround sound",
            1499000,
            "Headset",
            "HyperX",
            "https://images.unsplash.com/photo-1599669454699-248893623440?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1599669454699-248893623440?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=800&auto=format&fit=crop"
            ),
            60,
            4.8,
            5678,
            Arrays.asList("7.1 Virtual Surround Sound", "53mm Drivers", "Noise-Cancelling Microphone", "Memory Foam Ear Cushions", "USB Sound Card"),
            true
        ));
        
        products.add(createProduct(
            "steelseries-arctis-7",
            "SteelSeries Arctis 7",
            "Wireless gaming headset with lossless audio",
            2799000,
            "Headset",
            "SteelSeries",
            "https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1484704849700-f032a568e944?w=800&auto=format&fit=crop"
            ),
            40,
            4.6,
            2134,
            Arrays.asList("Lossless 2.4GHz Wireless", "24 Hour Battery Life", "DTS Headphone:X v2.0", "ClearCast Microphone", "Ski Goggle Suspension Headband"),
            true
        ));
        
        products.add(createProduct(
            "razer-kraken-x",
            "Razer Kraken X",
            "Ultra-light gaming headset with 7.1 surround sound",
            899000,
            "Headset",
            "Razer",
            "https://images.unsplash.com/photo-1612837017391-4b6b7e5f6b44?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1612837017391-4b6b7e5f6b44?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1545127398-14699f92334b?w=800&auto=format&fit=crop"
            ),
            90,
            4.3,
            4523,
            Arrays.asList("7.1 Surround Sound", "250g Ultra-Light", "Custom-Tuned 40mm Drivers", "Bendable Cardioid Microphone", "Memory Foam Cushions"),
            false
        ));
        
        // Gaming Monitors
        products.add(createProduct(
            "asus-rog-swift-pg279q",
            "ASUS ROG Swift PG279Q",
            "27\" WQHD IPS gaming monitor with 165Hz",
            8999000,
            "Screen",
            "ASUS",
            "https://images.unsplash.com/photo-1593640495253-23196b27a87f?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1593640495253-23196b27a87f?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=800&auto=format&fit=crop"
            ),
            15,
            4.7,
            567,
            Arrays.asList("27\" WQHD (2560x1440)", "165Hz Refresh Rate", "IPS Panel", "G-SYNC Technology", "4ms Response Time"),
            true
        ));
        
        products.add(createProduct(
            "acer-predator-xb273k",
            "Acer Predator XB273K",
            "27\" 4K UHD gaming monitor with HDR400",
            12999000,
            "Screen",
            "Acer",
            "https://images.unsplash.com/photo-1616588589676-62b3bd4ff6d2?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1616588589676-62b3bd4ff6d2?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1585792180666-f7347c490ee2?w=800&auto=format&fit=crop"
            ),
            10,
            4.6,
            234,
            Arrays.asList("27\" 4K UHD (3840x2160)", "144Hz Refresh Rate", "IPS Panel", "G-SYNC Compatible", "HDR400"),
            true
        ));
        
        products.add(createProduct(
            "benq-zowie-xl2546k",
            "BenQ ZOWIE XL2546K",
            "24.5\" esports gaming monitor with 240Hz",
            7999000,
            "Screen",
            "BenQ",
            "https://images.unsplash.com/photo-1593640408182-31c70c8268f5?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1593640408182-31c70c8268f5?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1551503766-ac63dfa6513c?w=800&auto=format&fit=crop"
            ),
            20,
            4.8,
            789,
            Arrays.asList("24.5\" Full HD (1920x1080)", "240Hz Refresh Rate", "TN Panel", "0.5ms Response Time", "DyAc+ Technology"),
            true
        ));
        
        // Gaming Controllers
        products.add(createProduct(
            "xbox-elite-series-2",
            "Xbox Elite Wireless Controller Series 2",
            "Premium wireless controller with customizable components",
            4299000,
            "Controller",
            "Microsoft",
            "https://images.unsplash.com/photo-1612287230202-1ff1d85d1bdf?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1612287230202-1ff1d85d1bdf?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1585504198199-20277593b94f?w=800&auto=format&fit=crop"
            ),
            25,
            4.9,
            1523,
            Arrays.asList("Interchangeable Components", "Adjustable Tension Thumbsticks", "40 Hour Battery Life", "Wireless/Bluetooth", "Charging Dock Included"),
            true
        ));
        
        products.add(createProduct(
            "ps5-dualsense",
            "PlayStation 5 DualSense Controller",
            "Next-gen controller with haptic feedback and adaptive triggers",
            1690000,
            "Controller",
            "Sony",
            "https://images.unsplash.com/photo-1606144042614-b2417e99c4e3?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1606144042614-b2417e99c4e3?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1622297845775-5ff3fef71d13?w=800&auto=format&fit=crop"
            ),
            45,
            4.8,
            3421,
            Arrays.asList("Haptic Feedback", "Adaptive Triggers", "Built-in Microphone", "USB-C Charging", "Motion Sensor"),
            true
        ));
        
        products.add(createProduct(
            "8bitdo-pro-2",
            "8BitDo Pro 2 Bluetooth Controller",
            "Multi-platform wireless controller for Switch, PC, Android",
            1190000,
            "Controller",
            "8BitDo",
            "https://images.unsplash.com/photo-1592840062661-eb5d4fd8b32b?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1592840062661-eb5d4fd8b32b?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1575936123452-b67c3203c357?w=800&auto=format&fit=crop"
            ),
            60,
            4.6,
            987,
            Arrays.asList("Multi-Platform Support", "Customizable Buttons", "20 Hour Battery", "Bluetooth/USB-C", "Vibration"),
            false
        ));
        
        // Gaming Chairs
        products.add(createProduct(
            "secretlab-titan-evo",
            "Secretlab TITAN Evo 2022",
            "Premium ergonomic gaming chair with NEO Hybrid Leatherette",
            9990000,
            "Gaming Chair",
            "Secretlab",
            "https://images.unsplash.com/photo-1598550476439-6847785fcea6?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1598550476439-6847785fcea6?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1580480055273-228ff5388ef8?w=800&auto=format&fit=crop"
            ),
            12,
            4.9,
            2341,
            Arrays.asList("NEO Hybrid Leatherette", "4-Way L-ADAPT Lumbar Support", "Full-Metal 4D Armrests", "Multi-Tilt Mechanism", "5-Year Warranty"),
            true
        ));
        
        products.add(createProduct(
            "dxracer-formula-series",
            "DXRacer Formula Series",
            "Professional gaming chair with adjustable features",
            5990000,
            "Gaming Chair",
            "DXRacer",
            "https://images.unsplash.com/photo-1589437489413-2415dda7c5c5?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1589437489413-2415dda7c5c5?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1618220179428-22790b461013?w=800&auto=format&fit=crop"
            ),
            20,
            4.5,
            1654,
            Arrays.asList("PU Leather", "Adjustable Lumbar Support", "3D Armrests", "Tilt Lock", "Max Load 100kg"),
            false
        ));
        
        // Gaming Mousepads
        products.add(createProduct(
            "steelseries-qck-xxl",
            "SteelSeries QcK XXL Gaming Mousepad",
            "Extra large cloth mousepad for maximum coverage",
            890000,
            "Mousepad",
            "SteelSeries",
            "https://images.unsplash.com/photo-1625842268584-8f3296236761?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1625842268584-8f3296236761?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1625748317891-f7a85db33a65?w=800&auto=format&fit=crop"
            ),
            100,
            4.7,
            5234,
            Arrays.asList("900mm x 400mm x 2mm", "Micro-Woven Cloth", "Non-Slip Rubber Base", "Optimized for All Sensors", "Machine Washable"),
            true
        ));
        
        products.add(createProduct(
            "razer-goliathus-extended",
            "Razer Goliathus Extended Chroma",
            "RGB gaming mousepad with micro-textured surface",
            1290000,
            "Mousepad",
            "Razer",
            "https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1625842268584-8f3296236761?w=800&auto=format&fit=crop"
            ),
            75,
            4.6,
            3421,
            Arrays.asList("920mm x 294mm x 3mm", "RGB Chroma Lighting", "Micro-Textured Cloth", "Anti-Slip Base", "Optimized Surface"),
            true
        ));
        
        products.add(createProduct(
            "corsair-mm300-extended",
            "Corsair MM300 Extended",
            "Anti-fray cloth gaming mousepad - extended size",
            590000,
            "Mousepad",
            "Corsair",
            "https://images.unsplash.com/photo-1625748311338-f93eb47b211d?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1625748311338-f93eb47b211d?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1625842268584-8f3296236761?w=800&auto=format&fit=crop"
            ),
            120,
            4.5,
            6543,
            Arrays.asList("930mm x 300mm x 3mm", "Anti-Fray Stitched Edges", "Textile-Weave Surface", "Non-Skid Rubber Base", "Superior Control"),
            false
        ));
        
        // Gaming Webcams
        products.add(createProduct(
            "logitech-streamcam",
            "Logitech StreamCam",
            "Full HD 1080p webcam for streaming and content creation",
            3290000,
            "Webcam",
            "Logitech",
            "https://images.unsplash.com/photo-1614624532983-4ce03382d63d?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1614624532983-4ce03382d63d?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=800&auto=format&fit=crop"
            ),
            30,
            4.7,
            1234,
            Arrays.asList("1080p 60fps", "AI-Powered Face Tracking", "Auto-Focus", "Dual Omnidirectional Mics", "USB-C Connection"),
            true
        ));
        
        products.add(createProduct(
            "razer-kiyo-pro",
            "Razer Kiyo Pro",
            "High-performance webcam with adaptive light sensor",
            4990000,
            "Webcam",
            "Razer",
            "https://images.unsplash.com/photo-1623949038910-b0582933c0bb?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1623949038910-b0582933c0bb?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1614624532983-4ce03382d63d?w=800&auto=format&fit=crop"
            ),
            20,
            4.8,
            876,
            Arrays.asList("1080p 60fps", "Adaptive Light Sensor", "Wide-Angle Lens", "Advanced Auto-Focus", "HDR-Enabled"),
            true
        ));
        
        // Gaming Speakers
        products.add(createProduct(
            "logitech-g560-lightsync",
            "Logitech G560 LIGHTSYNC",
            "RGB gaming speakers with 240W peak power",
            4490000,
            "Speaker",
            "Logitech",
            "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=800&auto=format&fit=crop"
            ),
            25,
            4.6,
            1432,
            Arrays.asList("240W Peak Power", "RGB LIGHTSYNC", "DTS:X Ultra Surround Sound", "Bluetooth Connectivity", "Programmable RGB Zones"),
            true
        ));
        
        products.add(createProduct(
            "razer-nommo-chroma",
            "Razer Nommo Chroma",
            "Full-range 2.0 gaming speakers with RGB",
            2990000,
            "Speaker",
            "Razer",
            "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=800&auto=format&fit=crop",
            Arrays.asList(
                "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=800&auto=format&fit=crop",
                "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=800&auto=format&fit=crop"
            ),
            35,
            4.5,
            987,
            Arrays.asList("Custom Woven Glass Fiber Drivers", "Rear-Facing Bass Ports", "Razer Chroma RGB", "Automatic Gain Control", "Bass Knob"),
            false
        ));
        
        return products;
    }
    
    private Product createProduct(String id, String name, String description, double price,
                                  String category, String brand, String mainImageUrl,
                                  List<String> imageUrls, int stock, double rating, int reviewCount,
                                  List<String> techSpecs, boolean featured) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setBrand(brand);
        product.setMainImageUrl(mainImageUrl);
        product.setImageUrls(imageUrls);
        product.setStock(stock);
        product.setRating(rating);
        product.setReviewCount(reviewCount);
        product.setTechSpecs(techSpecs);
        product.setFeatured(featured);
        product.setCreatedAt(System.currentTimeMillis());
        return product;
    }
    
    public List<Product> getFeaturedProducts() {
        List<Product> allProducts = getAllProducts();
        List<Product> featured = new ArrayList<>();
        for (Product product : allProducts) {
            if (product.isFeatured()) {
                featured.add(product);
            }
        }
        return featured;
    }
    
    public List<Product> getProductsByCategory(String category) {
        List<Product> allProducts = getAllProducts();
        List<Product> filtered = new ArrayList<>();
        for (Product product : allProducts) {
            if (product.getCategory().equals(category)) {
                filtered.add(product);
            }
        }
        return filtered;
    }
    
    public Product getProductById(String productId) {
        List<Product> allProducts = getAllProducts();
        for (Product product : allProducts) {
            if (product.getId().equals(productId)) {
                return product;
            }
        }
        return null;
    }
    
    public List<Category> getCategories() {
        List<Category> categories = new ArrayList<>();
        categories.add(new Category("Mouse", "Gaming Mice", "https://cdn-icons-png.flaticon.com/512/1041/1041889.png"));
        categories.add(new Category("Keyboard", "Gaming Keyboards", "https://cdn-icons-png.flaticon.com/512/1041/1041887.png"));
        categories.add(new Category("Headset", "Gaming Headsets", "https://cdn-icons-png.flaticon.com/512/1041/1041890.png"));
        categories.add(new Category("Screen", "Gaming Monitors", "https://cdn-icons-png.flaticon.com/512/1041/1041888.png"));
        return categories;
    }
    
    public List<Review> getReviewsForProduct(String productId) {
        List<Review> reviews = new ArrayList<>();
        
        // Mock reviews
        Review review1 = new Review();
        review1.setId("review1");
        review1.setProductId(productId);
        review1.setUserId("user1");
        review1.setUserName("Nguyễn Văn A");
        review1.setRating(5.0);
        review1.setComment("Sản phẩm rất tốt, chất lượng cao. Đáng tiền!");
        review1.setCreatedAt(System.currentTimeMillis() - 86400000);
        reviews.add(review1);
        
        Review review2 = new Review();
        review2.setId("review2");
        review2.setProductId(productId);
        review2.setUserId("user2");
        review2.setUserName("Trần Thị B");
        review2.setRating(4.5);
        review2.setComment("Tốt, giao hàng nhanh. Giá hơi cao một chút.");
        review2.setCreatedAt(System.currentTimeMillis() - 172800000);
        reviews.add(review2);
        
        Review review3 = new Review();
        review3.setId("review3");
        review3.setProductId(productId);
        review3.setUserId("user3");
        review3.setUserName("Lê Văn C");
        review3.setRating(5.0);
        review3.setComment("Xuất sắc! Chơi game mượt mà hơn rất nhiều.");
        review3.setCreatedAt(System.currentTimeMillis() - 259200000);
        reviews.add(review3);
        
        return reviews;
    }
    
    public List<Comment> getCommentsForProduct(String productId) {
        List<Comment> comments = new ArrayList<>();
        
        // Mock parent comments
        Comment comment1 = new Comment();
        comment1.setId("comment1");
        comment1.setProductId(productId);
        comment1.setUserId("user1");
        comment1.setUserName("Nguyễn Văn A");
        comment1.setText("Sản phẩm này có tương thích với Mac không?");
        comment1.setCreatedAt(System.currentTimeMillis() - 86400000);
        comment1.setReplyCount(2);
        comments.add(comment1);
        
        // Replies to comment1
        Comment reply1 = new Comment();
        reply1.setId("reply1");
        reply1.setProductId(productId);
        reply1.setUserId("user2");
        reply1.setUserName("Admin");
        reply1.setText("Có bạn nhé, hoàn toàn tương thích với macOS!");
        reply1.setCreatedAt(System.currentTimeMillis() - 82800000);
        reply1.setParentCommentId("comment1");
        comments.add(reply1);
        
        Comment reply2 = new Comment();
        reply2.setId("reply2");
        reply2.setProductId(productId);
        reply2.setUserId("user3");
        reply2.setUserName("Trần Văn B");
        reply2.setText("Mình đang dùng với MacBook Pro, work tốt lắm!");
        reply2.setCreatedAt(System.currentTimeMillis() - 79200000);
        reply2.setParentCommentId("comment1");
        comments.add(reply2);
        
        // Another parent comment
        Comment comment2 = new Comment();
        comment2.setId("comment2");
        comment2.setProductId(productId);
        comment2.setUserId("user4");
        comment2.setUserName("Lê Thị C");
        comment2.setText("Bên shop có bảo hành bao lâu vậy?");
        comment2.setCreatedAt(System.currentTimeMillis() - 172800000);
        comment2.setReplyCount(1);
        comments.add(comment2);
        
        // Reply to comment2
        Comment reply3 = new Comment();
        reply3.setId("reply3");
        reply3.setProductId(productId);
        reply3.setUserId("user2");
        reply3.setUserName("Admin");
        reply3.setText("Bảo hành chính hãng 24 tháng bạn nhé!");
        reply3.setCreatedAt(System.currentTimeMillis() - 169200000);
        reply3.setParentCommentId("comment2");
        comments.add(reply3);
        
        // Standalone parent comment
        Comment comment3 = new Comment();
        comment3.setId("comment3");
        comment3.setProductId(productId);
        comment3.setUserId("user5");
        comment3.setUserName("Phạm Văn D");
        comment3.setText("Đã đặt hàng, chờ ship nóng ruột quá! 🔥");
        comment3.setCreatedAt(System.currentTimeMillis() - 259200000);
        comment3.setReplyCount(0);
        comments.add(comment3);
        
        return comments;
    }
}
