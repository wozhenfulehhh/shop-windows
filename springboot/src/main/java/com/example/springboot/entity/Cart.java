package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 购物车实体类 (毕设注释：此实体映射数据库的cart表)
 */
@Data
@TableName("cart")
public class Cart {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer userId;     // 用户id
    private Integer goodsId;    // 商品id
    private Integer num;        // 商品数量
    private String createTime;
    private String updateTime;
    
    // 非数据库字段，用于前端页面渲染购物车商品详情
    @TableField(exist = false)
    private Goods goods;
}
