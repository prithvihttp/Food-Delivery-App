package com.fooddelivery.delivery;

import com.fooddelivery.auth.*;
import com.fooddelivery.customer.Address;
import com.fooddelivery.order.*;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class DeliveryServiceImpl implements DeliveryService {
    private final DeliveryAssignmentRepository assignments;
    private final OrderRepository orders;
    private final UserRepository users;

    public DeliveryServiceImpl(DeliveryAssignmentRepository assignments,OrderRepository orders,UserRepository users){
        this.assignments=assignments;this.orders=orders;this.users=users;
    }

    @Override
    public DeliveryDtos.Response assign(long orderId,long partnerId){
        FoodOrder order=orders.findById(orderId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
        User partner=users.findById(partnerId).filter(user ->
            user.getRole()==UserRole.DELIVERY_BOY&&user.isActive())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid delivery partner"));
        if(assignments.findByOrder(order).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Order already assigned");
        if(order.getStatus()!=OrderStatus.CONFIRMED) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Order must be confirmed before assignment");
        try{order.transition(OrderStatus.ASSIGNED);}catch(IllegalStateException exception){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,exception.getMessage());
        }
        DeliveryAssignment assignment=assignments.save(new DeliveryAssignment(order,partner));
        orders.save(order);
        return response(assignment);
    }

    @Override
    public DeliveryDtos.Response accept(User partner,long assignmentId){
        DeliveryAssignment assignment=owned(partner,assignmentId);
        try{assignment.accept();}catch(IllegalStateException exception){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,exception.getMessage());
        }
        return response(assignments.save(assignment));
    }

    @Override
    public DeliveryDtos.Response reject(User partner,long assignmentId){
        DeliveryAssignment assignment=owned(partner,assignmentId);
        try{assignment.reject();}catch(IllegalStateException exception){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,exception.getMessage());
        }
        return response(assignments.save(assignment));
    }

    @Override
    public DeliveryDtos.Response updateStatus(User partner,long assignmentId,DeliveryStatus status){
        DeliveryAssignment assignment=owned(partner,assignmentId);
        try{assignment.updateStatus(status);}catch(IllegalStateException exception){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,exception.getMessage());
        }
        return response(assignments.save(assignment));
    }

    @Override
    public List<DeliveryDtos.Response> available(){
        return assignments.findByStatus(DeliveryStatus.ASSIGNED).stream().map(this::response).toList();
    }

    @Override
    public List<DeliveryDtos.Response> mine(User partner){
        return assignments.findByPartnerOrderByAssignedAtDesc(partner).stream().map(this::response).toList();
    }

    private DeliveryAssignment owned(User partner,long assignmentId){
        return assignments.findById(assignmentId).filter(assignment ->
            assignment.getPartner()!=null&&assignment.getPartner().getId().equals(partner.getId()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Assignment not found"));
    }
    private DeliveryDtos.Response response(DeliveryAssignment assignment){
        FoodOrder order=assignment.getOrder();
        Address address=order.getAddress();
        String addressText=address==null?"":address.getLine1()+", "+address.getCity()+" "+address.getPostalCode();
        return new DeliveryDtos.Response(assignment.getId(),order.getId(),order.getOrderNumber(),
            assignment.getStatus().name(),order.getCustomer().getEmail(),addressText);
    }
}
