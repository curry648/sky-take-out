package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SetmealMapper {

    /** 根据分类 ID 查询套餐数量 */
    Integer countByCategoryId(Long id);
}
