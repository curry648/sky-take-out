package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    /**
     * 插入订单数据
     * @param order
     */
    void insert(Orders order);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    @Update("update orders set status = 3 where id = #{id} and status = 2")
    int confirmOrder(@Param("id") Long id);

    // 仅更新待付款且未支付的订单，避免支付回调覆盖已取消订单的状态。
    @Update("update orders set status = 2, pay_status = 1, checkout_time = #{checkoutTime} "
            + "where id = #{id} and user_id = #{userId} and status = 1 and pay_status = 0")
    int markPaid(@Param("id") Long id,
                 @Param("userId") Long userId,
                 @Param("checkoutTime") LocalDateTime checkoutTime);

    Page<Orders> pageHistoryOrders(@Param("userId") Long userId, @Param("status") Integer status);

    @Select("select * from orders where id=#{id}")
    Orders getbyId(Long id);

    // 查询当前用户的订单，并锁定该行直到取消事务结束。
    @Select("select * from orders where id = #{id} and user_id = #{userId} for update")
    Orders lockByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    Integer countStatus(Integer toBeConfirmed);



    @Update("UPDATE orders "
            + "SET status = #{cancelledStatus}, "
            + "cancel_time = #{cancelTime}, "
            + "cancel_reason = '支付超时自动取消' "
            + "WHERE status = #{pendingStatus} "
            + "AND pay_status = #{unpaidStatus} "
            + "AND order_time < #{deadline}")
    void cancelTimedOutOrders(@Param("pendingStatus") Integer pendingStatus,
                             @Param("unpaidStatus") Integer unpaidStatus,
                             @Param("cancelledStatus") Integer cancelledStatus,
                             @Param("deadline") LocalDateTime deadline,
                             @Param("cancelTime") LocalDateTime cancelTime);

    @Update("UPDATE orders "
            + "SET status = #{completedStatus}, delivery_time = #{deliveryTime} "
            + "WHERE status = #{inProgressStatus}")
    void completeDeliveringOrders(@Param("inProgressStatus") Integer inProgressStatus,
                                 @Param("completedStatus") Integer completedStatus,
                                 @Param("deliveryTime") LocalDateTime deliveryTime);
}
