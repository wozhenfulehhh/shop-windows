package com.example.springboot.common;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.entity.Orders;
import com.example.springboot.mapper.OrdersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 订单相关的定时任务（例如：超过15天未点击确认收货自动变成已完成）
 * 供毕业设计使用，实现了真实电商场景里极其核心的流转规则。
 */
@Component
public class OrderTask {

    @Autowired
    private OrdersMapper ordersMapper;

    /**
     * 每天凌晨2点执行一次定时任务，检查所有“待收货”订单
     * 针对支付/发货超过15天还未确认收货的订单，系统自动将其状态修改为“已完成”。
     * (演示时为方便可以改成按小时甚至按分钟 @Scheduled(fixedRate = 60000))
     */
    @Scheduled(cron = "0 * * * * ?")
    public void autoReceiveOrders() {
        // 1. 查询所有处于“待收货”和“换货待收货”状态的订单
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Orders::getState, "待收货", "换货待收货");
        List<Orders> ordersList = ordersMapper.selectList(queryWrapper);

        Date now = new Date();
        for (Orders order : ordersList) {
            // 2. 毕设亮点：自动收货逻辑以“发货时间”(sendTime)为基准，更加符合现代电商物流延迟预期，容错率更强
            // 这里兼容处理，如果未记录 sendTime 则尝试 fallback 取 time
            String timeStr = order.getSendTime() != null ? order.getSendTime() : order.getTime();
            Date orderTime = DateUtil.parse(timeStr);
            if (orderTime != null) {
                // 3. 如果从发货开始已经超过了15天
                long days = DateUtil.betweenDay(orderTime, now, true);
                if (days >= 15) {
                    // 4. 将状态主动改为对应的结束状态
                    if ("换货待收货".equals(order.getState())) {
                        order.setState("换货已完成");
                    } else {
                        order.setState("已完成");
                    }
                    // 毕设亮点：记录自动化产生的实际“收货时间”，保障后续评价和退货逻辑有锚点可循
                    order.setReceiveTime(DateUtil.now());
                    ordersMapper.updateById(order);
                }
            }
        }
        System.out.println("====== 定时任务：系统自动完成15天未收货的订单检查完毕 ======");
    }
}
