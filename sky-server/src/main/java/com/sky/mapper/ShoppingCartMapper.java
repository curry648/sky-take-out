package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {
    @Select("select id from shopping_cart where user_id = #{userId} "
            + "and ((dish_id = #{dishId} and setmeal_id is null "
            + "and coalesce(dish_flavor, '') = coalesce(#{dishFlavor}, '')) "
            + "or (setmeal_id = #{setmealId} and dish_id is null)) "
            + "order by id limit 1")
    Long findMatchingId(ShoppingCart item);

    @Update("update shopping_cart set number = number + 1 where id = #{id}")
    void incrementNumber(@Param("id") Long id);

    @Insert("insert into shopping_cart "
            + "(user_id, dish_id, setmeal_id, dish_flavor, name, image, number, amount, create_time) "
            + "values (#{userId}, #{dishId}, #{setmealId}, #{dishFlavor}, #{name}, #{image}, "
            + "#{number}, #{amount}, #{createTime})")
    void insert(ShoppingCart item);

    @Select("select id, user_id, dish_id, setmeal_id, coalesce(dish_flavor, '') as dish_flavor, "
            + "coalesce(name, '') as name, coalesce(image, '') as image, number, amount, create_time "
            + "from shopping_cart where user_id = #{userId} order by create_time desc, id desc")
    List<ShoppingCart> listByUserId(@Param("userId") Long userId);
}
