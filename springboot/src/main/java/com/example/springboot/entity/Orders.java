package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("orders")
public class Orders {

    @TableId(type=IdType.AUTO)
    private Integer id;
    private String name;
    private String orderNo;
    private Integer goodsId;
    private Double price;
    private Integer nums;
    private String userName;
    private String userPhone;
    private String userAddress;
    // 购买时间（以前充当了业务各处的基准，现剥离出独立的业务时间）
    private String time;
    // 发货时间（订单变更为待收货状态时生成）
    private String sendTime;
    // 毕设亮点：新增独立收货时间字段，专门用于7天无理由退货、按收货后延时显示“删除评价”的逻辑校验
    private String receiveTime;
    private String state;
    private Integer userId;

    @TableField(exist = false)
    private Goods goods;

    @TableField(exist = false)
    private User user;
}