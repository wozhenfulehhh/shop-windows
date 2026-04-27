package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.entity.Collect;
import com.example.springboot.entity.Orders;
import com.example.springboot.service.ICollectService;
import com.example.springboot.service.IOrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/orders")
public class OrdersController {

    @Autowired
    private IOrdersService ordersService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Orders orders){
        ordersService.save(orders);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody Orders orders){
        ordersService.update(orders);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete")
    public Result delete(@RequestParam Integer id){
        ordersService.remove(id);
        return Result.success();
    }

    /**
     * 查询全部数据
     */
    @GetMapping("/selectAll")
    public Result selectAll(){
        return Result.success(ordersService.selectAll());
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById")
    public Result selectById(@RequestParam Integer id){
        return Result.success(ordersService.selectById(id));
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "") String name,
                             @RequestParam(defaultValue = "") String orderNo,
                             @RequestParam(defaultValue = "") String state,
                             @RequestParam Integer pageNum,
                             @RequestParam Integer pageSize){
        return Result.success(ordersService.selectPage(pageNum,pageSize,name,orderNo,state));
    }
    /**
     * 支付接口
     */
    @PostMapping("/pay")
    public Result pay(@RequestBody Orders orders){
        ordersService.pay(orders);
        return Result.success();
    }

    /**
     * 退款/取消订单接口
     * （待发货、待收货都可以调用，视作取消订单；已完成的则视作申请退货退款）
     */
    @PostMapping("/refund")
    public Result refund(@RequestBody Orders orders){
        ordersService.refund(orders);
        return Result.success();
    }

    /**
     * 换货接口
     * （用户在确认收货且满足7天无理由的情况下，可申请换货）
     */
    @PostMapping("/exchange")
    public Result exchange(@RequestBody Orders orders) {
        ordersService.exchange(orders);
        return Result.success();
    }
}