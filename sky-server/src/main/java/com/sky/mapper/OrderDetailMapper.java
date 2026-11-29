package com.sky.mapper;

import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderDetailMapper {

    /**
     * 批量插入订单明细数据
     * @param orderDetails
     */
    void insertBatch(List<OrderDetail> orderDetails);

    List<OrderDetail> listByOrderIds(@Param("orderIds") List<Long> orderIds);

    @Select("select *from order_detail where order_id=#{id}")
    List<OrderDetail> getByOrderId(Long id);
}
