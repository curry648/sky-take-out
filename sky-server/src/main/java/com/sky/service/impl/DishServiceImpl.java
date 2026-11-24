package com.sky.service.impl;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.BaseException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Override
    public void saveWithFlavor(DishDTO dishDTO) {
        Dish dish=new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.insert(dish);
        //获取insert语句生成的主键值
        Long dishId = dish.getId();
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if(flavors!=null&&flavors.size()>0){
            flavors.forEach(dishFlavor -> {
                dishFlavor.setDishId(dishId);
            });
            dishFlavorMapper.insertBatch(flavors);
        }

    }

    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        throw new BaseException("菜品分页查询待实现");
    }

    @Override
    public void deleteBatch(List<Long> ids) {
        throw new BaseException("批量删除菜品待实现");
    }

    @Override
    public DishVO getByIdWithFlavor(Long id) {
        throw new BaseException("菜品详情查询待实现");
    }

    @Override
    public void updateWithFlavor(DishDTO dishDTO) {
        throw new BaseException("修改菜品待实现");
    }

    @Override
    public void startOrStop(Integer status, Long id) {
        throw new BaseException("菜品起售或停售待实现");
    }

    @Override
    public List<Dish> listByCategoryId(Long categoryId) {
        throw new BaseException("按分类查询菜品待实现");
    }
}
