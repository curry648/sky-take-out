package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DishMapper {

    /** 根据分类 ID 查询菜品数量 */
    Integer countByCategoryId(Long categoryId);

    @AutoFill(OperationType.INSERT)
    void insert(Dish dish);

    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    DishVO getById(Long id);

    List<Integer> getStatusesForUpdate(@Param("ids") List<Long> ids);

    void deleteByIds(@Param("ids") List<Long> ids);

    @AutoFill(OperationType.UPDATE)
    int update(Dish dish);

    List<Dish> list(Dish dish);
}
