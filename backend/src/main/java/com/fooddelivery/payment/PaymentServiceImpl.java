package com.fooddelivery.payment;

import com.fooddelivery.auth.User;
import com.fooddelivery.order.*;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import java.util.HexFormat;
import com.razorpay.RazorpayClient;
import org.json.JSONObject;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService{
    private final PaymentRepository payments;
    private final OrderRepository orders;
    private final String razorpaySecret;
    private final String razorpayKeyId;

    public PaymentServiceImpl(PaymentRepository payments,OrderRepository orders,
                              @Value("${razorpay.test.key-id:}") String razorpayKeyId,
                              @Value("${razorpay.test.secret:}") String razorpaySecret){
        this.payments=payments;this.orders=orders;
        this.razorpayKeyId=razorpayKeyId;this.razorpaySecret=razorpaySecret;
    }

    @Override
    public PaymentDtos.Response create(User user,PaymentDtos.CreateRequest request){
        FoodOrder order=ownedOrder(user,request.orderId());
        if(payments.findByOrder(order).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Payment already created");
        String provider=request.method().equalsIgnoreCase("COD")?"COD":"RAZORPAY";
        PaymentEntity payment=new PaymentEntity(order,provider,order.getTotal(),provider.equals("COD")?"PENDING":"CREATED");
        String razorpayOrderId=null;
        if(provider.equals("RAZORPAY")){
            if(razorpayKeyId.isBlank()||razorpaySecret.isBlank()){
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Razorpay test credentials are not configured");
            }
            try{
                RazorpayClient client=new RazorpayClient(razorpayKeyId,razorpaySecret);
                JSONObject razorpayRequest=new JSONObject();
                razorpayRequest.put("amount",order.getTotal().movePointRight(2).intValueExact());
                razorpayRequest.put("currency","INR");
                razorpayRequest.put("receipt","order-"+order.getId());
                razorpayRequest.put("payment_capture",1);
                razorpayOrderId=client.orders.create(razorpayRequest).get("id");
            }catch(ResponseStatusException exception){throw exception;}
            catch(Exception exception){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Could not create Razorpay test order");}
        }
        payment=payments.save(payment);
        return response(payment,order,razorpayOrderId);
    }

    @Override
    public PaymentDtos.Response verify(User user,PaymentDtos.VerifyRequest request){
        FoodOrder order=ownedOrder(user,request.orderId());
        PaymentEntity payment=payments.findByOrder(order)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Payment not found"));
        if(payment.getStatus().equals("PAID")) {
            return response(payment,order,null);
        }
        if(razorpaySecret.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Razorpay test secret is not configured");
        }
        String payload=request.razorpayOrderId()+"|"+request.razorpayPaymentId();
        try{
            Mac mac=Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(razorpaySecret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
            String expected=HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
            if(!java.security.MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    request.signature().toLowerCase().getBytes(StandardCharsets.UTF_8))){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid Razorpay signature");
            }
            payment.verify(request.razorpayPaymentId());
            return response(payments.save(payment),order,null);
        }catch(ResponseStatusException exception){throw exception;}
        catch(Exception exception){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not verify payment");}
    }

    private FoodOrder ownedOrder(User user,long orderId){
        return orders.findById(orderId).filter(order->order.getCustomer().getId().equals(user.getId()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
    }
    private PaymentDtos.Response response(PaymentEntity payment,FoodOrder order,String razorpayOrderId){
        return new PaymentDtos.Response(payment.getId(),order.getId(),payment.getProvider(),
            payment.getStatus(),payment.getAmount(),razorpayKeyId,razorpayOrderId);
    }
}
