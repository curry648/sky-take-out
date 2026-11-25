package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DishFlavorMapper {

    void insertBatch(@Param("flavors") List<DishFlavor> flavors);

    List<DishFlavor> getByDishId(Long dishId);

    void deleteByDishId(Long dishId);

    void deleteByDishIds(@Param("ids") List<Long> ids);
}
