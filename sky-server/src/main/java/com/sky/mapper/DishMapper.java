package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DishMapper {

    /** 根据分类 ID 查询菜品数量 */
    Integer countByCategoryId(Long categoryId);
}
