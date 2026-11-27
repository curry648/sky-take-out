package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.Setmeal;
import com.sky.exception.BaseException;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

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
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<DishVO> dishVOS = dishMapper.pageQuery(dishPageQueryDTO);
        long total = dishVOS.getTotal();
        List<DishVO> result = dishVOS.getResult();
        return new PageResult(total,result);
    }

    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new DeletionNotAllowedException("请选择要删除的菜品");
        }
        List<Long> dishIds = new ArrayList<>(new LinkedHashSet<>(ids));
        List<Integer> statuses = dishMapper.getStatusesForUpdate(dishIds);
        if (statuses.size() != dishIds.size()) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_NOT_FOUND);
        }
        if (statuses.contains(StatusConstant.ENABLE)) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
        }
        if (!setmealDishMapper.getSetmealIdsByDishIds(dishIds).isEmpty()) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        dishFlavorMapper.deleteByDishIds(dishIds);
        dishMapper.deleteByIds(dishIds);
    }

    @Override
    public DishVO getByIdWithFlavor(Long id) {
        DishVO dishVO = dishMapper.getById(id);
        if (dishVO == null) {
            throw new BaseException(MessageConstant.DISH_NOT_FOUND);
        }
        dishVO.setFlavors(dishFlavorMapper.getByDishId(id));
        return dishVO;
    }

    @Override
    @Transactional
    public void updateWithFlavor(DishDTO dishDTO) {
        Long dishId = dishDTO.getId();
        if (dishId == null) {
            throw new BaseException("菜品 ID 不能为空");
        }

        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        if (dishMapper.update(dish) == 0 && dishMapper.getById(dishId) == null) {
            throw new BaseException(MessageConstant.DISH_NOT_FOUND);
        }

        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null) {
            dishFlavorMapper.deleteByDishId(dishId);
            if (!flavors.isEmpty()) {
                flavors.forEach(flavor -> flavor.setDishId(dishId));
                dishFlavorMapper.insertBatch(flavors);
            }
        }
    }

    @Override
    @Transactional
    public void startOrStop(Integer status, Long id) {
        if (!StatusConstant.ENABLE.equals(status) && !StatusConstant.DISABLE.equals(status)) {
            throw new BaseException("菜品状态只能是 0（停售）或 1（起售）");
        }

        Dish dish = Dish.builder().id(id).status(status).build();
        if (dishMapper.update(dish) == 0 && dishMapper.getById(id) == null) {
            throw new BaseException(MessageConstant.DISH_NOT_FOUND);
        }

        if (StatusConstant.DISABLE.equals(status)) {
            Setmeal setmeal = Setmeal.builder().status(StatusConstant.DISABLE).build();
            setmealMapper.stopByDishId(setmeal, id);
        }
    }

    @Override
    public List<Dish> listByCategoryId(Long categoryId) {
        Dish dish=new Dish();
        dish.setCategoryId(categoryId);
        List<Dish> dishes = dishMapper.list(dish);
        return dishes;
    }

    @Override
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishes = dishMapper.list(dish);
        List<DishVO> volist=new ArrayList<>();
        for (Dish dish1 : dishes) {
            DishVO dishVO = new DishVO();
            List<DishFlavor> byDishId = dishFlavorMapper.getByDishId(dish1.getId());
            BeanUtils.copyProperties(dish1,dishVO);
            dishVO.setFlavors(byDishId);
            volist.add(dishVO);
        }


        return volist;
    }
}
