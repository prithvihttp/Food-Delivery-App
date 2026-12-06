package com.fooddelivery.delivery;

import com.fooddelivery.auth.User;
import java.util.List;

public interface DeliveryService {
    DeliveryDtos.Response assign(long orderId,long partnerId);
    DeliveryDtos.Response accept(User partner,long assignmentId);
    DeliveryDtos.Response reject(User partner,long assignmentId);
    DeliveryDtos.Response updateStatus(User partner,long assignmentId,DeliveryStatus status);
    List<DeliveryDtos.Response> available();
    List<DeliveryDtos.Response> mine(User partner);
}
