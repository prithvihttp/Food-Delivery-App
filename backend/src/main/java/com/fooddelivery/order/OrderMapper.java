package com.fooddelivery.order;

import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class OrderMapper {
    public OrderDtos.Response toResponse(FoodOrder order) {
        List<OrderDtos.ItemResponse> items=order.getItems().stream()
            .map(item->new OrderDtos.ItemResponse(item.getItemName(),item.getUnitPrice(),
                item.getQuantity(),item.getLineTotal())).toList();
        return new OrderDtos.Response(order.getId(),order.getOrderNumber(),
            order.getStatus().name(),order.getPaymentStatus().name(),
            order.getSubtotal(),order.getDiscount(),order.getDeliveryCharge(),
            order.getTax(),order.getTotal(),order.getCreatedAt(),items);
    }
}
