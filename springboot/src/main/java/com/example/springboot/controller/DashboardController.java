package com.example.springboot.controller;

import cn.hutool.core.collection.CollUtil;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.Orders;
import com.example.springboot.entity.Type;
import com.example.springboot.service.IGoodsService;
import com.example.springboot.service.IOrdersService;
import com.example.springboot.service.ITypeService;
import com.example.springboot.service.IUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.beans.factory.annotation.Autowired;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 仪表盘数据统计接口
 * 提供首页统计卡片、趋势折线图、分类占比饼图等真实的数据库数据支持
 */
@RestController
@RequestMapping("/admin/dashboard")
public class DashboardController {

    @Autowired
    private IUserService userService;
    @Autowired
    private IGoodsService goodsService;
    @Autowired
    private IOrdersService ordersService;
    @Autowired
    private ITypeService typeService;

    @GetMapping
    public Result getDashboardData() {
        Map<String, Object> data = new HashMap<>();

        //================================================
        // 1. 真实统计数据 (从数据库中统计各项总数)
        //================================================
        long totalUsers = userService.count();     // 累计用户
        long totalItems = goodsService.selectAll().size();    // 在售商品数量
        List<Orders> allOrders = ordersService.selectAll();
        long totalOrders = allOrders.size();  // 历史订单总量
        
        // 历史累计成交额（计算所有已经付款、发货或完成的订单金额。去掉已退款、已取消、待付款的订单）
        double totalRevenue = allOrders.stream()
                .filter(o -> o.getState() != null 
                          && !o.getState().equals("已取消") 
                          && !o.getState().equals("待付款") 
                          && !o.getState().equals("已退款"))
                .mapToDouble(Orders::getPrice).sum();
        
        // 待处理（发货、退货退款等）的订单数量
        long pendingOrders = allOrders.stream()
                .filter(o -> {
                    String state = o.getState();
                    if (state == null) return false;
                    return state.equals("待发货") || state.contains("申请退款") || state.contains("申请换货");
                }).count();

        data.put("totalUsers", totalUsers);
        data.put("totalItems", totalItems);
        data.put("totalOrders", totalOrders);
        data.put("totalRevenue", String.format("%.2f", totalRevenue));
        data.put("pendingOrders", pendingOrders);

        //================================================
        // 2. 近7日订单趋势数据
        //================================================
        List<Map<String, Object>> orderTrend = new ArrayList<>();
        // 获取近7天日期作为X轴
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
        Calendar cal = Calendar.getInstance();
        List<String> last7Days = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.DATE, -i);
            last7Days.add(sdf.format(cal.getTime()));
        }
        
        // 按照 MM-dd 统计订单数量
        Map<String, Long> dateCountMap = allOrders.stream()
                .filter(o -> o.getTime() != null && o.getTime().length() >= 10)
                .collect(Collectors.groupingBy(
                        o -> o.getTime().substring(5, 10), // 截取 "MM-dd"
                        Collectors.counting()
                ));
                
        for (String dateStr : last7Days) {
            orderTrend.add(createMap("date", dateStr, "count", dateCountMap.getOrDefault(dateStr, 0L)));
        }
        data.put("orderTrend", orderTrend);

        //================================================
        // 3. 分类销售额占比数据 (联合 Goods 和 Type 查询)
        //================================================
        List<Map<String, Object>> categorySales = new ArrayList<>();
        List<Goods> goodsList = goodsService.selectAll();
        List<Type> types = typeService.selectAll();
        Map<Integer, String> typeMap = types.stream().collect(Collectors.toMap(Type::getId, Type::getName));

        // 计算每种分类下的 销量 * 单价
        Map<Integer, Double> salesMap = goodsList.stream()
                .filter(g -> g.getTypeId() != null && g.getSales() != null && g.getPrice() != null)
                .collect(Collectors.groupingBy(
                        Goods::getTypeId,
                        Collectors.summingDouble(g -> g.getSales() * g.getPrice())
                ));
        
        for (Map.Entry<Integer, Double> entry : salesMap.entrySet()) {
            if (entry.getValue() > 0) {
                String typeName = typeMap.getOrDefault(entry.getKey(), "其他");
                categorySales.add(createMap("name", typeName, "value", String.format("%.2f", entry.getValue())));
            }
        }
        if (categorySales.isEmpty()) {
            categorySales.add(createMap("name", "暂无数据", "value", 0));
        }
        data.put("categorySales", categorySales);

        //================================================
        // 4. 订单状态分布数据 (统计各订单状态数量)
        //================================================
        List<Map<String, Object>> orderStatusDistribution = new ArrayList<>();
        Map<String, Long> statusMap = allOrders.stream()
                .filter(o -> o.getState() != null)
                .collect(Collectors.groupingBy(Orders::getState, Collectors.counting()));
                
        for (Map.Entry<String, Long> entry : statusMap.entrySet()) {
            orderStatusDistribution.add(createMap("name", entry.getKey(), "value", entry.getValue()));
        }
        if (orderStatusDistribution.isEmpty()) {
            orderStatusDistribution.add(createMap("name", "暂无数据", "value", 0));
        }
        data.put("orderStatusDistribution", orderStatusDistribution);

        //================================================
        // 5. 最新订单动态数据（取最新的5条数据库真实记录）
        //================================================
        List<Orders> topOrders = allOrders.stream()
                .sorted(Comparator.comparing(Orders::getId).reversed())
                .limit(5)
                .collect(Collectors.toList());
        List<Map<String, Object>> recentOrders = new ArrayList<>();
        for (Orders o : topOrders) {
            recentOrders.add(createOrder(o.getOrderNo(), o.getUserName(), o.getPrice(), o.getState(), o.getTime()));
        }
        data.put("recentOrders", recentOrders);

        return Result.success(data);
    }

    // 辅助创建Map对象，减少代码臃肿
    private Map<String, Object> createMap(String key1, Object val1, String key2, Object val2) {
        Map<String, Object> map = new HashMap<>();
        map.put(key1, val1);
        map.put(key2, val2);
        return map;
    }

    // 辅助创建订单Map对象
    private Map<String, Object> createOrder(String orderNo, String userName, Double totalPrice, String status, String time) {
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", orderNo);
        map.put("userName", userName);
        map.put("totalPrice", totalPrice);
        map.put("status", status); // 对应前端要求的 status 字段
        map.put("time", time);
        return map;
    }
}