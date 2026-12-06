package com.fooddelivery.admin;

public final class AdminDtos {
    private AdminDtos() {}
    public record Summary(long revenueCents,long totalOrders,long totalCustomers,
                          long totalFoods,long activeDeliveryPartners,
                          long pendingOrders,long completedOrders,long cancelledOrders){}
}
