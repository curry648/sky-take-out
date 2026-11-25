package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SetmealMapper {

    /** 根据分类 ID 查询套餐数量 */
    Integer countByCategoryId(Long id);

    @AutoFill(OperationType.UPDATE)
    void stopByDishId(@Param("setmeal") Setmeal setmeal, @Param("dishId") Long dishId);

    @AutoFill(OperationType.INSERT)
    void save(Setmeal setmeal);
}
