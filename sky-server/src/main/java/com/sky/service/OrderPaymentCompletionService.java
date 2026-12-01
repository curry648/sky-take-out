package com.sky.service;

import com.sky.entity.Orders;
import com.sky.event.OrderPaidEvent;
import com.sky.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderPaymentCompletionService {
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher events;

    @Transactional
    public boolean markPaid(Orders order) {
        int updated = orderMapper.markPaid(order.getId(), order.getUserId(), LocalDateTime.now());
        if (updated != 1) {
            return false;
        }

        events.publishEvent(new OrderPaidEvent(order.getId()));
        return true;
    }
}
