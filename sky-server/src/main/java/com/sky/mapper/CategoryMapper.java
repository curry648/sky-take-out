package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    /** 插入分类 */
    @AutoFill(OperationType.INSERT)
    @Insert("insert into category (type, name, sort, status, create_time, update_time, create_user, update_user) " +
            "values (#{type}, #{name}, #{sort}, #{status}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser})")
    void insert(Category category);

    /** 分页查询 */
    Page<Category> pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

    /** 根据 ID 删除分类 */
    @Delete("delete from category where id=#{id} ")
    void deleteById(Long id);

    /** 修改分类 */
    @AutoFill(OperationType.UPDATE)
    void update(Category category);

    /** 根据类型查询分类 */
    @Select("select * from  category where type=#{type}")
    List<Category> list(Integer type);

    /** 查询已启用的分类，可按类型筛选 */
    List<Category> listEnabled(@Param("type") Integer type);
}
