package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ShoppingCartService;
import com.sky.vo.DishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private final ShoppingCartMapper shoppingCartMapper;
    private final DishMapper dishMapper;
    private final SetmealMapper setmealMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart item = buildCartItem(shoppingCartDTO);
        // 即使购物车为空，也能锁住用户行，让同一用户的加购依次执行。
        if (userMapper.lockById(item.getUserId()) == null) {
            throw new ShoppingCartBusinessException(MessageConstant.USER_NOT_LOGIN);
        }

        ShoppingCart matchingItem = shoppingCartMapper.findMatchingItem(item);
        if (matchingItem != null) {
            shoppingCartMapper.incrementNumber(matchingItem.getId());
            return;
        }

        if (item.getDishId() != null) {
            DishVO dish = dishMapper.getById(item.getDishId());
            if (dish == null) {
                throw new ShoppingCartBusinessException(MessageConstant.DISH_NOT_FOUND);
            }
            item.setName(dish.getName());
            item.setImage(dish.getImage());
            item.setAmount(dish.getPrice());
        } else {
            Setmeal setmeal = setmealMapper.getById(item.getSetmealId());
            if (setmeal == null) {
                throw new ShoppingCartBusinessException("套餐不存在");
            }
            item.setName(setmeal.getName());
            item.setImage(setmeal.getImage());
            item.setAmount(setmeal.getPrice());
        }

        item.setNumber(1);
        item.setCreateTime(LocalDateTime.now());
        shoppingCartMapper.insert(item);
    }

    @Override
    public List<ShoppingCart> list() {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new ShoppingCartBusinessException(MessageConstant.USER_NOT_LOGIN);
        }

        return shoppingCartMapper.listByUserId(userId);
    }

    @Override
    public void cleanShoppingCart() {
        shoppingCartMapper.deletebyuserId(BaseContext.getCurrentId());
    }

    @Override
    public void sub(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart item = shoppingCartMapper.findMatchingItem(buildCartItem(shoppingCartDTO));
        if (item == null) {
            return;
        }

        if (item.getNumber() > 1) {
            shoppingCartMapper.decrementNumber(item.getId());
        } else {
            shoppingCartMapper.deleteById(item.getId());
        }
    }

    private ShoppingCart buildCartItem(ShoppingCartDTO shoppingCartDTO) {
        Long dishId = shoppingCartDTO.getDishId();
        Long setmealId = shoppingCartDTO.getSetmealId();
        if ((dishId == null) == (setmealId == null)) {
            throw new ShoppingCartBusinessException("请选择一个菜品或套餐");
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new ShoppingCartBusinessException(MessageConstant.USER_NOT_LOGIN);
        }

        String dishFlavor = shoppingCartDTO.getDishFlavor();
        return ShoppingCart.builder()
                .userId(userId)
                .dishId(dishId)
                .setmealId(setmealId)
                .dishFlavor(dishId != null && StringUtils.hasText(dishFlavor) ? dishFlavor : null)
                .build();
    }
}
