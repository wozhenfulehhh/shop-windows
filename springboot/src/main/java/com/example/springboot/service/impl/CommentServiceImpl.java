package com.example.springboot.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Comment;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.User;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.mapper.CommentMapper;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.ICommentService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商品评价业务接口实现类
 * 封装并实现了关于商品评价的各种基础操作逻辑（新增、删除、按商品查询关联用户信息等）
 */
@Service
public class CommentServiceImpl implements ICommentService {

    // 引入 MyBatis Plus 映射器对象以进行数据库 CRUD
    @Autowired
    private CommentMapper commentMapper;

    // 引入用户映射器，用来查询发表评论用户的昵称和头像等附加信息
    @Autowired
    private UserMapper userMapper;

    // 引入商品映射器，主要用于后台评价关联展示商品标题以及根据商品标题模糊搜索
    @Autowired
    private GoodsMapper goodsMapper;

    /**
     * 实现新增评价接口
     * 安全处理与数据补齐均在此层完成
     */
    @Override
    public void save(Comment comment) {
        // 从当前请求上下文中提取通过 Token 验证的当前系统登录用户信息
        User user = TokenUtils.getCurrentUser();
        
        // 健壮性校验，避免非授权用户调用该业务逻辑接口产生空指针异常
        if (ObjectUtil.isNull(user)) {
             throw new ServiceException("401", "请先登录");
        }
        
        // 绑定该条评价的用户 ID 到实体
        comment.setUserId(user.getId());
        
        // 记录系统当前的时间作为评价发表的时间
        comment.setTime(DateUtil.now());
        
        // 初始设置评价属于正常展示的状态 0表示展示
        comment.setHidden(0);

        // 为星级默认为空的情况进行赋初始值为 5 （5 星好评默认值）
        if (comment.getRate() == null) {
            comment.setRate(5);
        }
        
        // 将包装好的完善数据对象持久化到 comment 表
        commentMapper.insert(comment);
    }

    /**
     * 根据主键直接删除数据库中的某条商品评价记录
     * 实际应用中可以采用逻辑删除，此系统为了快速实验采用物理删除方式
     * @param id 需要删除的评价 ID
     */
    @Override
    public void remove(Integer id) {
        commentMapper.deleteById(id);
    }

    /**
     * 更新某一条评价的部分信息，如回复评价 `reply` 字段，或者是修改 `hidden` 属性（用来隐藏评论）
     * 适用于管理平台修改逻辑
     * @param comment 需要更新的属性，ID 必填
     */
    @Override
    public void update(Comment comment) {
        commentMapper.updateById(comment);
    }

    /**
     * 查询指定商品 ID 的所有未被隐藏的历史评价记录并且逆序加载，封装前端需要的非库字段数据
     * @param goodsId 所在商品的 id
     * @return 列表，包含关联后的用户昵称及头像数据
     */
    @Override
    public List<Comment> selectByGoodsId(Integer goodsId) {
        // 创建 MyBatis 的 Lambda 查询包装器 拼装查询子句对象
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        
        // 增加等值查询条件：当前记录 goods_id 与入参需要保持一致，并且该评论必须不被隐藏
        queryWrapper.eq(Comment::getGoodsId, goodsId);
        queryWrapper.eq(Comment::getHidden, 0); 
        
        // 按 time 时间字段进行降序排序：使得列表中始终展示最新记录
        queryWrapper.orderByDesc(Comment::getTime);
        
        // 调用 mapper 生成实际执行的 select * 结果
        List<Comment> list = commentMapper.selectList(queryWrapper);
        
        // 遍历所有当前查询到的评价记录，单独查找评价用户的详细信息来做回显
        for (Comment comment : list) {
            User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                // 如果用户有设置显示名，就使用显示名，否则使用登录的唯一 username，并向实体进行塞值
                comment.setUserName(user.getName() != null ? user.getName() : user.getUsername());
                
                // 将用户的头像资源路径链接补充入评价实体并用于前端的 <img /> 加载
                comment.setUserAvatar(user.getAvatar());
            }
        }
        return list;
    }

    /**
     * 实现管理端分页以及复杂条件查询的操作，支持联合搜索用户与商品名
     * @param pageNum 当前前端分页页码
     * @param pageSize 每页可承载最大的数据数
     * @param userName 用户名称模糊查询词
     * @param goodsName 商品名字模糊查询词
     * @param userId 指定查询某用户的评价（如果有值）
     * @return IPage<Comment> 分页数据包（包含记录和总数字段）提供给前端分页控件组
     */
    @Override
    public IPage<Comment> selectPage(Integer pageNum, Integer pageSize, String userName, String goodsName, Integer userId) {
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        
        // 如果传入了userId，则说明是前台用户在查询自己的评价列表
        if (userId != null) {
            queryWrapper.eq(Comment::getUserId, userId);
        }

        // 步骤 1：处理由客户传过来的 userName 模糊条件
        // 因为用户名称并不是评论表(comment) 的实体列，我们先根据该名称查 user 表，找到符合该用户的 userId 然后进行 in 查询过滤
        if (StrUtil.isNotBlank(userName)) {
            LambdaQueryWrapper<User> userQueryWrapper = new LambdaQueryWrapper<>();
            userQueryWrapper.like(User::getName, userName).or().like(User::getUsername, userName);
            // 将符合条件的用户 id 转为一个列表
            List<Integer> userIds = userMapper.selectList(userQueryWrapper).stream().map(User::getId).collect(Collectors.toList());
            if (userIds.isEmpty()) {
                // 若找不到任何有关该昵称或名字的用户，则直接表明查不到评价。通过强加 1=2 类似不可能成功的等式或者在 userId 给假区间进行返回
                queryWrapper.eq(Comment::getUserId, -1);
            } else {
                // 根据收集的符合名称的用户 id in 当下评价内条件
                queryWrapper.in(Comment::getUserId, userIds);
            }
        }
        
        // 步骤 2：处理由前端传来 goodsName 模糊条件
        // 同样的如果需要借助商品表名称查询，进行子匹配查询，获取并构建符合条件商品列表，收集目标商品的ID的列表
        if (StrUtil.isNotBlank(goodsName)) {
            LambdaQueryWrapper<Goods> goodsQueryWrapper = new LambdaQueryWrapper<>();
            goodsQueryWrapper.like(Goods::getName, goodsName);
            List<Integer> goodsIds = goodsMapper.selectList(goodsQueryWrapper).stream().map(Goods::getId).collect(Collectors.toList());
            if (goodsIds.isEmpty()) {
                // 若找不到有关该名称的商品，也就没有关于它的评论
                queryWrapper.eq(Comment::getGoodsId, -1);
            } else {
                 queryWrapper.in(Comment::getGoodsId, goodsIds);
            }
        }

        // 后台管理员查看全部评价，使用降序排列进行展示以便查看最新的活动状态
        queryWrapper.orderByDesc(Comment::getId);
        
        // 使用 Page 插件构建分页请求主体并发起最后执行 selectPage
        Page<Comment> page = commentMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);
        
        // 数据渲染回显，遍历分页得到的数据以渲染虚拟字段 (userName / goodsName 等) 到 JSON 将要输出的给前端的结果上
        List<Comment> records = page.getRecords();
        for (Comment comment : records) {
            // 给当前表记录填上发评用户的各种用户名进行绑定回显在列表上
            User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                comment.setUserName(user.getName() != null ? user.getName() : user.getUsername());
            }
            
            // 通过评论所属 goods_id 查询具体的源表获取并塞入当前 comment 中的显示名进行列表回显
            Goods goods = goodsMapper.selectById(comment.getGoodsId());
            if (goods != null) {
                comment.setGoodsName(goods.getName());
            }
        }
        return page;
    }
}