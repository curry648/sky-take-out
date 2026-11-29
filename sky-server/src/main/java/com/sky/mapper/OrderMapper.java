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

    @Update("update orders set status = 2, pay_status = 1, checkout_time = #{checkoutTime} "
            + "where id = #{id} and user_id = #{userId} and status = 1 and pay_status = 0")
    int markMockPaid(@Param("id") Long id,
                     @Param("userId") Long userId,
                     @Param("checkoutTime") LocalDateTime checkoutTime);

    Page<Orders> pageHistoryOrders(@Param("userId") Long userId, @Param("status") Integer status);

    @Select("select * from orders where id=#{id}")
    Orders getbyId(Long id);
}
