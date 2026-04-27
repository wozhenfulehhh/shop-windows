package com.example.springboot.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.Orders;
import com.example.springboot.entity.Type;
import com.example.springboot.entity.User;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.OrdersMapper;
import com.example.springboot.mapper.TypeMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.IOrdersService;
import com.example.springboot.service.ITypeService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class OrdersServiceImpl implements IOrdersService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void save(Orders orders) {
        // 1、判断商品库存是否充足，如果不充足，给提示
        Goods goods = goodsMapper.selectById(orders.getGoodsId());
        // 2、如果商品库存充足，就下单（数据库新增一条订单）
        if (goods.getStore() < orders.getNums()){
            throw new ServiceException("201", goods.getName() + "商品库存不足");
        }

        // 3、新增订单
        // 修复之前同秒并发产生相同订单号的Bug，加入4位随机数
        String orderNo = DateUtil.format(new Date(), "yyyyMMddHHmmss") + (int) (Math.random() * 9000 + 1000);
        orders.setOrderNo(orderNo);
        orders.setTime(DateUtil.now());
        ordersMapper.insert(orders);
    }

    @Override
    public void update(Orders orders) {
        ordersMapper.updateById(orders);
    }

    @Override
    public void remove(Integer id) {
        ordersMapper.deleteById(id);
    }

    @Override
    public List<Orders> selectAll() {
        return ordersMapper.selectList(null);
    }

    @Override
    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    @Override
    public IPage<Orders> selectPage(Integer pageNum, Integer pageSize, String name, String orderNo, String state) {
        Page<Orders> page = new Page<>(pageNum, pageSize);

        // select * from orders where name like %name% or order_no = xx
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Orders::getName,name);
        queryWrapper.like(Orders::getOrderNo,orderNo);
        
        // 如果传入了具体状态则增加精准匹配
        if (state != null && !"".equals(state)) {
            // 如果是"退款/售后"，需要把各种退款状态都查出来
            if ("退款/售后".equals(state)) {
                queryWrapper.in(Orders::getState, java.util.Arrays.asList("申请退款中", "已退款"));
            } else if ("全部".equals(state)) {
                // 查询全部订单，不加状态限制
            } else {
                queryWrapper.eq(Orders::getState, state);
            }
        }

        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser.getRole().equals("USER")){
            queryWrapper.eq(Orders::getUserId, currentUser.getId());
        }

        Page<Orders> ordersPage = ordersMapper.selectPage(page, queryWrapper);
        ordersPage.getRecords().stream().forEach(orders -> {
            orders.setGoods(goodsMapper.selectById(orders.getGoodsId()));
            orders.setUser(userMapper.selectById(orders.getUserId()));
        });
        return ordersPage;
    }
    @Override
    public void pay(Orders orders) {
        // 1、查询登录用户的余额是否充足
        User user = userMapper.selectById(orders.getUserId());
        // 2、如果充足，改变订单状态并且余额减去对应的值
        if (user.getAccount() >= orders.getPrice()){
            // 先判断商品库存是否充足
            Goods goods = goodsMapper.selectById(orders.getGoodsId());
            if (goods.getStore() < orders.getNums()){
                throw new ServiceException("201", goods.getName() + "商品库存不足");
            }

            orders.setState("待发货"); // 支付成功后订单状态改为待发货
            // 记录支付时间（复用 time 字段，或者如果需要展示购买时间可以在前端单独处理，这里更新一下状态变化时间）
            orders.setTime(DateUtil.now());
            ordersMapper.updateById(orders);

            // 更新余额
            user.setAccount(user.getAccount() - orders.getPrice());
            userMapper.updateById(user);

            // 商品库存减去对应的数量
            goods.setStore(goods.getStore() - orders.getNums());
            // 销量累加对应的数量
            goods.setSales(goods.getSales() + orders.getNums());
            // 更新一下商品
            goodsMapper.updateById(goods);
        } else{
            // 3、如果余额不足，就给前台提示 ’余额不足，请充值‘
            throw new ServiceException("201", "余额不足，请充值~");
        }
    }

    @Override
    public void refund(Orders orders) {
        Orders dbOrder = ordersMapper.selectById(orders.getId());
        if (dbOrder == null) {
            throw new ServiceException("201", "订单不存在");
        }

        // 毕设亮点：基于真实场景的时间状态流转
        // 1. 未发货/待收货直接退款 ("待发货"、"待收货" 状态下用户点击，无需审核直接退款)
        if ("待发货".equals(dbOrder.getState()) || "待收货".equals(dbOrder.getState()) || "换货待收货".equals(dbOrder.getState())) {
            dbOrder.setState("已退款");
            ordersMapper.updateById(dbOrder);
            // 退还用户的余额
            User user = userMapper.selectById(dbOrder.getUserId());
            user.setAccount(user.getAccount() + dbOrder.getPrice());
            userMapper.updateById(user);
            // 恢复商品库存和销量
            Goods goods = goodsMapper.selectById(dbOrder.getGoodsId());
            goods.setStore(goods.getStore() + dbOrder.getNums());
            goods.setSales(goods.getSales() - dbOrder.getNums());
            goodsMapper.updateById(goods);
        }
        // 2. 已收货（已完成、换货已完成）状态下，前端根据不同时间段发送了对应的退款请求
        else if ("已完成".equals(dbOrder.getState()) || "换货已完成".equals(dbOrder.getState())) {
            if (dbOrder.getReceiveTime() != null) {
                cn.hutool.core.date.DateTime recTime = cn.hutool.core.date.DateUtil.parse(dbOrder.getReceiveTime());
                long days = cn.hutool.core.date.DateUtil.betweenDay(recTime, cn.hutool.core.date.DateUtil.date(), true);
                
                if (days <= 7) {
                    // 收货后7天内，免审核，直接退款
                    dbOrder.setState("已退款");
                    ordersMapper.updateById(dbOrder);
                    // 退款扣减逻辑
                    User user = userMapper.selectById(dbOrder.getUserId());
                    user.setAccount(user.getAccount() + dbOrder.getPrice());
                    userMapper.updateById(user);
                    // 恢复库存
                    Goods goods = goodsMapper.selectById(dbOrder.getGoodsId());
                    goods.setStore(goods.getStore() + dbOrder.getNums());
                    goods.setSales(goods.getSales() - dbOrder.getNums());
                    goodsMapper.updateById(goods);
                } else if (days <= 15) {
                    // 7天以上，15天以内，需要审核（状态变为：申请退款中）
                    dbOrder.setState("申请退款中");
                    ordersMapper.updateById(dbOrder);
                } else {
                    throw new ServiceException("201", "订单收货已超过15天，无法申请退款");
                }
            } else {
                 dbOrder.setState("申请退款中");
                 ordersMapper.updateById(dbOrder);
            }
        } 
        // 3. (废弃) 已发货或待收货状态下申请退款 (已被合并至上方无需审核)
        // 4. 管理员审批退款 ("申请退款中" 状态下管理员点击)
        else if ("申请退款中".equals(dbOrder.getState())) {
            dbOrder.setState("已退款");
            ordersMapper.updateById(dbOrder);
            // 退还用户的余额
            User user = userMapper.selectById(dbOrder.getUserId());
            user.setAccount(user.getAccount() + dbOrder.getPrice());
            userMapper.updateById(user);
            // 恢复商品库存和销量
            Goods goods = goodsMapper.selectById(dbOrder.getGoodsId());
            goods.setStore(goods.getStore() + dbOrder.getNums());
            goods.setSales(goods.getSales() - dbOrder.getNums());
            goodsMapper.updateById(goods);
        } else {
            throw new ServiceException("201", "当前状态不支持退款/取消订单，当前状态为: " + dbOrder.getState());
        }
    }

@Override
    public void exchange(Orders orders) {
        Orders dbOrder = ordersMapper.selectById(orders.getId());
        if (dbOrder == null) {
            throw new ServiceException("201", "订单不存在");
        }

        // 若处于已收货状态（已完成），校验是否超过15天无理由换货期
        if ("已完成".equals(dbOrder.getState())) {
            if (dbOrder.getReceiveTime() != null) {
                cn.hutool.core.date.DateTime recTime = cn.hutool.core.date.DateUtil.parse(dbOrder.getReceiveTime());
                if (cn.hutool.core.date.DateUtil.betweenDay(recTime, cn.hutool.core.date.DateUtil.date(), true) > 15) {
                    throw new ServiceException("201", "订单收货已超过15天，无法申请换货");
                }
            }
            // 毕设亮点：换货一律需要审核
            dbOrder.setState("申请换货中");
            ordersMapper.updateById(dbOrder);
        } else if ("申请换货中".equals(dbOrder.getState())) {
            // 这部分逻辑配合后台管理人员操作，同意换货并重发货物，需重置发货时间
            dbOrder.setState("换货待收货");
            dbOrder.setSendTime(cn.hutool.core.date.DateUtil.now());
            ordersMapper.updateById(dbOrder);
        } else {
            throw new ServiceException("201", "当前状态不支持换货处理，当前状态为: " + dbOrder.getState());
        }
    }
}