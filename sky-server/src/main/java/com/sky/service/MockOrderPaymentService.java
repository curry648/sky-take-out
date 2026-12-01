package com.sky.service;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.entity.Orders;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Profile("dev & mock-payment")
@RequiredArgsConstructor
public class MockOrderPaymentService {
    private final OrderMapper orderMapper;
    private final OrderPaymentCompletionService paymentCompletionService;

    public void pay(String orderNumber) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new OrderBusinessException(MessageConstant.USER_NOT_LOGIN);
        }
        if (!StringUtils.hasText(orderNumber)) {
            throw new OrderBusinessException("请输入订单号");
        }

        Orders order = findOwnedOrder(orderNumber, userId);
        if (Orders.PAID.equals(order.getPayStatus())) {
            return;
        }
        if (paymentCompletionService.markPaid(order)) {
            return;
        }

        // 并发或重试时，其他请求可能已经完成付款。
        if (!Orders.PAID.equals(findOwnedOrder(orderNumber, userId).getPayStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
    }

    private Orders findOwnedOrder(String orderNumber, Long userId) {
        Orders order = orderMapper.getByNumber(orderNumber);
        if (order == null || !userId.equals(order.getUserId())) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        return order;
    }
}
