package com.aladly.order.service;


import com.aladly.order.client.InventoryClient;
import com.aladly.order.dto.OrderRequest;
import com.aladly.order.dto.OrderResponse;
import com.aladly.order.event.OrderPlacedEvent;
import com.aladly.order.model.Order;
import com.aladly.order.repository.OrderRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;


    private final String kafkaTopic = "order-placed";
    public OrderResponse createOrder(OrderRequest request){

        boolean isProductInStock = inventoryClient.isInStock(request.skuCode(),request.quantity());
        if(!isProductInStock){
            throw new RuntimeException(String.format("Product with skuCode %s is out of stock",request.skuCode()));
        }
        log.info("current order number is {}",request.orderNumber());
        Order order = Order.builder()
                .orderNumber(request.orderNumber())
                .skuCode(request.skuCode())
                .price(request.price())
                .quantity(request.quantity())
                .build();
        Order savedOrder =  orderRepository.save(order);

        OrderPlacedEvent orderPlacedEvent = OrderPlacedEvent.builder()
                .email(request.userDetails().email())
                .orderNumber(savedOrder.getOrderNumber())
                .build();
        log.info("Sending message {} to topic order-topic", orderPlacedEvent);
        kafkaTemplate.send(kafkaTopic, orderPlacedEvent);
        log.info("End sending message {} to topic order-topic", orderPlacedEvent);

        return new OrderResponse(
                savedOrder.getId(),
                order.getOrderNumber(),
                order.getSkuCode(),
                order.getPrice(),
                order.getQuantity()
        );
    }
}
