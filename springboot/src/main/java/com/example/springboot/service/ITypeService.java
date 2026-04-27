package com.example.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.entity.Type;

import java.util.List;

public interface ITypeService  {
    /**
     * 新增
     * @param type
     */
    void save(Type type);

    /**
     * 修改
     * @param type
     */
    void update(Type type);

    /**
     * 删除
     * @param id
     */
    void remove(Integer id);

    /**
     * 查询全部数据
     */
    List<Type> selectAll();

    /**
     * 根据id查询
     * @param id
     */
    Type selectById(Integer id);

    /**
     * 分页查询
     */
    IPage<Type> selectPage(Integer pageNum,Integer pageSize,String name);
}

