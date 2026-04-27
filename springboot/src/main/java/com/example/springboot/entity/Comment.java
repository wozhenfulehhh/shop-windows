package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 商品评价实体类
 * 用于映射数据库中的 comment 表
 */
@Data
@TableName("comment")
public class Comment {
    /** 评价主键ID，自增 */
    @TableId(type= IdType.AUTO)
    private Integer id;
    
    /** 评价用户的ID，关联user表 */
    private Integer userId;
    
    /** 评价商品的ID，关联goods表 */
    private Integer goodsId;
    
    /** 评价的具体文本内容 */
    private String content;
    
    /** 评价发布的时间，格式通常为 yyyy-MM-dd HH:mm:ss */
    private String time;
    
    /** 评分，通常为 1-5 之间的整数 */
    private Integer rate;

    /** 商家的回复内容 */
    private String reply;

    /** 控制该评价是否隐藏：0正常显示 1隐藏 */
    private Integer hidden;

    /** 
     * 评价用户的名称，数据库表中不存在此字段
     * 仅作为关联查询后返回给前端展示使用
     */
    @TableField(exist = false)
    private String userName;

    /** 
     * 评价用户的头像链接，数据库表中不存在此字段
     * 仅作为关联查询后返回给前端展示使用
     */
    @TableField(exist = false)
    private String userAvatar;

    /** 
     * 商品名称，数据库表中不存在此字段
     * 用于后台管理页面的关联展示与搜索
     */
    @TableField(exist = false)
    private String goodsName;
}