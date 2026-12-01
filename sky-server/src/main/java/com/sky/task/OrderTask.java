package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderTask {

    private final OrderMapper orderMapper;

    /**
     * 处理支付超时订单
     */
    @Scheduled(cron = "0 * * * * ?")
    public void processTimeoutOrder() {
        LocalDateTime now = LocalDateTime.now();
         orderMapper.cancelTimedOutOrders(
                Orders.PENDING_PAYMENT, Orders.UN_PAID, Orders.CANCELLED, now.minusMinutes(15), now);

    }
    /**
     * 处理“派送中”状态的订单
     */
    @Scheduled(cron = "0 0 22 * * ?")
    public void processDeliveryOrder(){
        orderMapper.completeDeliveringOrders(
                Orders.DELIVERY_IN_PROGRESS,
                Orders.COMPLETED,
                LocalDateTime.now()
        );
    }
}
