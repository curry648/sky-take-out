package com.sky.controller.user;

import com.sky.dto.OrdersPaymentDTO;
import com.sky.result.Result;
import com.sky.service.MockOrderPaymentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("dev & mock-payment")
@RequestMapping("/user/order")
@RequiredArgsConstructor
@Api(tags = "C端-本地模拟支付")
public class MockOrderPaymentController {
    private final MockOrderPaymentService mockOrderPaymentService;

    @PutMapping("/mock-payment")
    @ApiOperation("模拟订单支付")
    public Result<Void> mockPayment(@RequestBody OrdersPaymentDTO request) {
        mockOrderPaymentService.pay(request.getOrderNumber());
        return Result.success();
    }
}
