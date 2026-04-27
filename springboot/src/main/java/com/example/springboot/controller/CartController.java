package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Cart;
import com.example.springboot.entity.Goods;
import com.example.springboot.service.ICartService;
import com.example.springboot.service.IGoodsService;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

/**
 * 购物车前端接口控制器
 * 毕设注释：负责处理前端关于购物车的增删改查请求
 */
@CrossOrigin
@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ICartService cartService;
    @Autowired
    private IGoodsService goodsService; // 用于关联查询商品信息

    // 1. 添加商品到购物车
    @PostMapping("/add")
    public Result add(@RequestBody Cart cart) {
        Integer addNum = cart.getNum() != null ? cart.getNum() : 1;
        // 判断当前用户的购物车里是否已经有这个商品了
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", cart.getUserId());
        queryWrapper.eq("goods_id", cart.getGoodsId());
        Cart dbCart = cartService.getOne(queryWrapper);
        
        if (dbCart != null) {
            // 已存在，数量+入参
            dbCart.setNum(dbCart.getNum() + addNum);
            cartService.updateById(dbCart);
        } else {
            // 不存在，新增一条记录
            cart.setNum(addNum);
            cartService.save(cart);
        }
        return Result.success();
    }

    // 2. 查询当前用户的购物车列表
    @GetMapping("/selectByUser/{userId}")
    public Result selectByUser(@PathVariable Integer userId) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        List<Cart> cartList = cartService.list(queryWrapper);
        // 关联出商品详细信息返回给前端 (例如名字图片价格)
        for (Cart cart : cartList) {
            Goods goods = goodsService.selectById(cart.getGoodsId());
            cart.setGoods(goods);
        }
        return Result.success(cartList);
    }

    // 3. 更新购物车商品数量
    @PutMapping("/update")
    public Result update(@RequestBody Cart cart) {
        cartService.updateById(cart);
        return Result.success();
    }

    // 4. 从购物车中删除
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        cartService.removeById(id);
        return Result.success();
    }
}
