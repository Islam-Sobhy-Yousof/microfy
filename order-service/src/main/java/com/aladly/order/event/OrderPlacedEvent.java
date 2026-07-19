package com.aladly.order.event;


import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class OrderPlacedEvent {
    private String orderNumber;
    private String email;
}
