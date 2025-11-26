package com.example.gaminggear.repository.admin;

import com.example.gaminggear.model.admin.CouponCondition;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AdminCouponRepository {
    private static AdminCouponRepository instance;
    private static final Map<String, CouponCondition> coupons = new HashMap<>();
    private static final Map<String, Map<String, Integer>> couponUsageByUser = new HashMap<>();
    
    public static AdminCouponRepository getInstance() {
        if (instance == null) {
            instance = new AdminCouponRepository();
            initMockData();
        }
        return instance;
    }

    private static void initMockData() {
        if (!coupons.isEmpty()) return;
        
        long now = System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        
        // WELCOME10 - 10% off for new users
        cal.setTimeInMillis(now);
        cal.add(Calendar.DAY_OF_MONTH, -10);
        long start1 = cal.getTimeInMillis();
        cal.add(Calendar.DAY_OF_MONTH, 40);
        long end1 = cal.getTimeInMillis();
        
        CouponCondition coupon1 = new CouponCondition("coup_1", "WELCOME10", "PERCENTAGE", 10, 
            500000, start1, end1, 100, 1, "10% off for new users");
        coupon1.setUserType("NEW");
        coupon1.setMaxDiscountAmount(200000);
        coupon1.setCurrentUsageCount(25);
        coupons.put(coupon1.getCouponId(), coupon1);
        
        // FREESHIP - Free shipping
        CouponCondition coupon2 = new CouponCondition("coup_2", "FREESHIP", "FREE_SHIPPING", 0, 
            1000000, start1, end1, 200, 3, "Free shipping for orders above 1M");
        coupon2.setCurrentUsageCount(78);
        coupons.put(coupon2.getCouponId(), coupon2);
        
        // VIP50 - 50k off for VIP members
        CouponCondition coupon3 = new CouponCondition("coup_3", "VIP50", "FIXED_AMOUNT", 50000, 
            2000000, start1, end1, 50, 5, "50k off for VIP members");
        coupon3.setUserType("VIP");
        coupon3.setCurrentUsageCount(12);
        coupons.put(coupon3.getCouponId(), coupon3);
    }

    public List<CouponCondition> getAllCoupons() {
        return new ArrayList<>(coupons.values());
    }

    public List<CouponCondition> getActiveCoupons() {
        List<CouponCondition> active = new ArrayList<>();
        for (CouponCondition coupon : coupons.values()) {
            if (coupon.isValid()) {
                active.add(coupon);
            }
        }
        return active;
    }

    public CouponCondition getCouponById(String couponId) {
        return coupons.get(couponId);
    }

    public CouponCondition getCouponByCode(String code) {
        for (CouponCondition coupon : coupons.values()) {
            if (coupon.getCode().equalsIgnoreCase(code)) {
                return coupon;
            }
        }
        return null;
    }

    public String createCoupon(CouponCondition coupon) {
        // Check if code already exists
        if (getCouponByCode(coupon.getCode()) != null) {
            return null; // Code already exists
        }
        
        String couponId = "coup_" + UUID.randomUUID().toString().substring(0, 8);
        coupon.setCouponId(couponId);
        coupon.setCurrentUsageCount(0);
        coupons.put(couponId, coupon);
        couponUsageByUser.put(couponId, new HashMap<>());
        return couponId;
    }

    public boolean updateCoupon(CouponCondition coupon) {
        if (coupons.containsKey(coupon.getCouponId())) {
            coupons.put(coupon.getCouponId(), coupon);
            return true;
        }
        return false;
    }

    public boolean deleteCoupon(String couponId) {
        if (coupons.containsKey(couponId)) {
            coupons.remove(couponId);
            couponUsageByUser.remove(couponId);
            return true;
        }
        return false;
    }

    public boolean toggleCouponStatus(String couponId) {
        CouponCondition coupon = coupons.get(couponId);
        if (coupon != null) {
            coupon.setActive(!coupon.isActive());
            return true;
        }
        return false;
    }

    public boolean canUserUseCoupon(String couponId, String userId) {
        CouponCondition coupon = coupons.get(couponId);
        if (coupon == null || !coupon.isValid()) {
            return false;
        }
        
        Map<String, Integer> usage = couponUsageByUser.get(couponId);
        if (usage != null) {
            int userUsageCount = usage.getOrDefault(userId, 0);
            if (coupon.getUsagePerUser() != -1 && userUsageCount >= coupon.getUsagePerUser()) {
                return false;
            }
        }
        
        return true;
    }

    public boolean useCoupon(String couponId, String userId) {
        CouponCondition coupon = coupons.get(couponId);
        if (coupon != null && canUserUseCoupon(couponId, userId)) {
            coupon.setCurrentUsageCount(coupon.getCurrentUsageCount() + 1);
            
            Map<String, Integer> usage = couponUsageByUser.getOrDefault(couponId, new HashMap<>());
            usage.put(userId, usage.getOrDefault(userId, 0) + 1);
            couponUsageByUser.put(couponId, usage);
            return true;
        }
        return false;
    }

    public Map<String, Object> getCouponUsageReport(String couponId) {
        CouponCondition coupon = coupons.get(couponId);
        Map<String, Object> report = new HashMap<>();
        
        if (coupon != null) {
            report.put("totalUsage", coupon.getCurrentUsageCount());
            report.put("usageLimit", coupon.getUsageLimit());
            report.put("remainingUsage", coupon.getUsageLimit() == -1 ? 
                "Unlimited" : (coupon.getUsageLimit() - coupon.getCurrentUsageCount()));
            report.put("uniqueUsers", couponUsageByUser.getOrDefault(couponId, new HashMap<>()).size());
            report.put("isActive", coupon.isActive());
            report.put("isValid", coupon.isValid());
        }
        
        return report;
    }

    public List<CouponCondition> searchCoupons(String query) {
        List<CouponCondition> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (CouponCondition coupon : coupons.values()) {
            if (coupon.getCode().toLowerCase().contains(lowerQuery) || 
                coupon.getDescription().toLowerCase().contains(lowerQuery)) {
                results.add(coupon);
            }
        }
        return results;
    }
}
