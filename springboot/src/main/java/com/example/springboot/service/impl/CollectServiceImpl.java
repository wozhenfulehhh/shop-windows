package com.example.springboot.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Collect;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.User;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.mapper.CollectMapper;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.ICollectService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CollectServiceImpl implements ICollectService {

    @Autowired
    private CollectMapper collectMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void save(Collect collect) {
        Integer userId = TokenUtils.getCurrentUser().getId();
        // 1、判断该用户是否之前收藏过该商品
        LambdaQueryWrapper<Collect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collect::getUserId, userId);
        queryWrapper.eq(Collect::getGoodsId,collect.getGoodsId());
        Collect one = collectMapper.selectOne(queryWrapper);
        // 2、如果收藏过就给之前的记录删掉，提示已收藏
        if (Objects.nonNull(one)){
            collectMapper.delete(queryWrapper);
            throw new ServiceException("201","已取消收藏");
        }
        // 3、如果没收藏，我们就把这条记录插入到数据库
        collect.setUserId(userId);
        collect.setTime(DateUtil.now());
        collectMapper.insert(collect);
    }

    @Override
    public void update(Collect collect) {
        collectMapper.updateById(collect);
    }

    @Override
    public void remove(Integer id) {
        collectMapper.deleteById(id);
    }

    @Override
    public List<Collect> selectAll() {
        return collectMapper.selectList(null);
    }

    @Override
    public Collect selectById(Integer id) {
        return collectMapper.selectById(id);
    }

    @Override
    public IPage<Collect> selectPage(Integer pageNum, Integer pageSize, String name) {
        Page<Collect> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Collect> queryWrapper = new LambdaQueryWrapper<>();

        // 1. 如果搜索条件 name 不为空，先去 user 表里模糊查询对应的用户
        if (StrUtil.isNotBlank(name)) {
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.like(User::getName, name); // 根据用户名模糊搜索
            List<User> users = userMapper.selectList(userWrapper); // 查出所有名字包含该关键字的用户

            // 2. 如果没查到匹配的用户，说明没有任何符合名字的用户，直接返回空的分页数据
            if (CollUtil.isEmpty(users)) {
                return new Page<>(pageNum, pageSize);
            }

            // 3. 提取所有匹配用户的 ID 集合
            List<Integer> userIds = users.stream().map(User::getId).collect(Collectors.toList());

            // 4. 在收藏表里加上查询条件：WHERE user_id IN (这些查出来的ID集合)
            queryWrapper.in(Collect::getUserId, userIds);
        }

        // 把构造好的 queryWrapper 替代原来的 null 传入
        Page<Collect> collectPage = collectMapper.selectPage(page, queryWrapper);

        // 遍历并组装用户名和商品名（原来的逻辑保持不变）
        collectPage.getRecords().stream().forEach(collect -> {
            User user = userMapper.selectById(collect.getUserId());
            collect.setUserName(Objects.nonNull(user) ? user.getName() : "未知用户");

            Goods goods = goodsMapper.selectById(collect.getGoodsId());
            collect.setGoodsName(Objects.nonNull(goods) ? goods.getName() : "未知商品");
        });

        return collectPage;
    }

    @Override
    public List<Collect> myCollect() {
        LambdaQueryWrapper<Collect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collect::getUserId, TokenUtils.getCurrentUser().getId());
        List<Collect> collects = collectMapper.selectList(queryWrapper);
        collects.stream().forEach(collect -> {
            collect.setGoods(goodsMapper.selectById(collect.getGoodsId()));
        });
        return collects;
    }

}
