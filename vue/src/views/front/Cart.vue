<template>
  <div class="main-content">
    <el-card>
      <div slot="header" class="clearfix" style="display: flex; justify-content: space-between; align-items: center;">
        <span style="font-size: 16px; font-weight: bold;">我的购物车</span>
        <el-input size="small" placeholder="搜索购物车内的商品名称..." v-model="searchName" clearable style="width: 250px;">
          <i slot="prefix" class="el-input__icon el-icon-search"></i>
        </el-input>
      </div>
      <el-table :data="filteredCartData" stripe style="width: 100%" height="300" v-if="cartData.length > 0">
        <el-table-column label="商品图" width="120">
          <template v-slot="scope">
            <!-- 毕设：挂载商品表里保存的图片地址 -->
            <img v-if="scope.row.goods && scope.row.goods.cover" :src="scope.row.goods.cover" alt="" style="width: 80px; height: 80px; border-radius: 5px;">
          </template>
        </el-table-column>
        <el-table-column prop="goods.name" label="商品名称" show-overflow-tooltip></el-table-column>
        <el-table-column prop="goods.price" label="商品单价(元)">
          <template v-slot="scope">
            <span style="color: red; font-weight: bold;">￥{{ scope.row.goods.price }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="数量" width="160">
          <template v-slot="scope">
            <!-- 调用改变数量的接口 -->
            <el-input-number v-model="scope.row.num" :min="1" @change="handleChange(scope.row)" size="small"></el-input-number>
          </template>
        </el-table-column>

        <el-table-column label="总价(元)">
           <template v-slot="scope">
            <span style="color: red;">￥{{ (scope.row.num * scope.row.goods.price).toFixed(2) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="100">
          <template v-slot="scope">
            <el-button type="danger" size="mini" @click="del(scope.row.id)" icon="el-icon-delete">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-else style="text-align: center; padding: 5px 0px;">
        <el-empty description="您的购物车空空如也，快去挑选商品吧~" :image-size="200">
          <el-button type="primary" round plain @click="$router.push('/front/home')">去首页逛逛</el-button>
        </el-empty>
      </div>
      
      <!-- 结算底部 -->
      <div style="margin-top: 20px; text-align: right;" v-if="cartData.length > 0">
        <span style="margin-right: 20px; font-size: 16px;">合计金额：<span style="color: red; font-size: 20px; font-weight: bold;">￥{{ totalPrice }}</span></span>
        <!-- 实际项目中点击结算转到订单确认页面，这里保留入口 -->
        <el-button type="primary" size="medium" @click="checkout">去结算中心</el-button>
      </div>
    </el-card>

    <!-- 毕设新增：商品推荐模块 -->
    <div style="margin-top: 30px;">
      <div style="font-size: 20px; font-weight: bold; margin-bottom: 20px; border-left: 5px solid #ff6700; padding-left: 10px;">
        猜你喜欢 
        <span style="font-size: 12px; font-weight: normal; color: #999; margin-left: 10px;">为您精选推荐的优质商品</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in recommendGoods.slice(0, 4)" :key="item.id" style="margin-bottom: 20px;">
          <!-- 给卡片加上 hover 阴影提升体验，点击图片或标题跳转详情页 -->
          <el-card shadow="hover" style="cursor: pointer; padding: 0" :body-style="{ padding: '15px' }" @click.native="$router.push('/front/goodsDetail?id=' + item.id)">
            <!-- 如果没有图片显示默认占位图 -->
            <el-image 
              :src="item.cover" 
              style="width: 100%; height: 220px; display: block; border-radius: 4px;" 
              fit="cover">
              <div slot="error" class="image-slot" style="height: 100%; display: flex; justify-content: center; align-items: center; background: #f5f7fa; color: #909399;">
                <i class="el-icon-picture-outline" style="font-size: 40px;"></i>
              </div>
            </el-image>
            <div style="margin-top: 15px;">
              <div style="font-size: 16px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">{{ item.name }}</div>
              <div style="margin-top: 10px; display: flex; justify-content: space-between; align-items: center;">
                <span style="color: red; font-size: 18px; font-weight: bold;">￥{{ item.price }}</span>
                <span style="color: #999; font-size: 13px;">已售 {{ item.sales || 0 }}件</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
export default {
  name: "Cart",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('user') || '{}'),
      cartData: [],
      recommendGoods: [], // 存放后端推过来的推荐数据
      searchName: '' // 购物车搜索关键字
    }
  },
  computed: {
    // 根据搜索关键字过滤购物车数据
    filteredCartData() {
      if (!this.searchName) {
        return this.cartData;
      }
      return this.cartData.filter(item => 
        item.goods && item.goods.name && item.goods.name.toLowerCase().includes(this.searchName.toLowerCase())
      );
    },
    // 毕设重要：利用Vue的计算属性动态计算购物车总金额 (根据过滤后的商品计算，或者也可以根据全量，通常结算看个人设计，这里改由计算全量或过滤量。我们修改为计算 filter 后的可见商品)
    totalPrice() {
      let total = 0;
      this.filteredCartData.forEach(item => {
        if(item.goods && item.goods.price) {
          total += item.num * item.goods.price;
        }
      })
      return total.toFixed(2);
    }
  },
  created() {
    this.loadCart();
    this.loadRecommend(); // 加载商品推荐数据
  },
  methods: {
    // 拉取专门封装过的推荐算法接口（2 个前十 + 2 个普通）
    loadRecommend() {
      this.$request.get('/goods/recommend').then(res => {
        if (res.code === '200') {
          this.recommendGoods = res.data || [];
        }
      });
    },
    loadCart() {
      if (!this.user.id) {
        this.$message.warning("请先登录查看您的购物车");
        return;
      }
      this.$request.get('/cart/selectByUser/' + this.user.id).then(res => {
        if (res.code === '200') {
          this.cartData = res.data;
        } else {
          this.$message.error(res.msg);
        }
      })
    },
    handleChange(row) {
      this.$request.put('/cart/update', row).then(res => {
        if (res.code === '200') {
          // 修改成功不需要刷新全部，体验更好
        } else {
          this.$message.error(res.msg);
        }
      })
    },
    del(id) {
      this.$confirm('确定要把该商品移出购物车吗?', '提示', { type: 'warning' }).then(() => {
        this.$request.delete('/cart/delete/' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('移除成功');
            this.loadCart(); // 重新加载数据
          } else {
            this.$message.error(res.msg);
          }
        })
      }).catch(() => {});
    },
    checkout() {
      // [毕设新增：实现购物车结算并跳转订单模块的功能]
      if (this.cartData.length === 0) {
        this.$message.warning('您的购物车为空，无法结算');
        return;
      }
      
      // 检查用户是否填写了收货信息
      if (!this.user.address || !this.user.phone) {
        this.$message.warning('请先到个人中心完善联系电话和收货地址');
        return;
      }

      // 将显示出的购物车里的每一个商品转换为一个独立的订单请求
      let promises = this.filteredCartData.map(item => {
        let orderData = {
          name: item.goods.name,
          goodsId: item.goodsId,
          price: item.goods.price * item.num,  // 计算该商品的总价
          nums: item.num,
          userName: this.user.username,
          userPhone: this.user.phone,
          userAddress: this.user.address,
          userId: this.user.id,
          state: '待付款' // 毕设注释：给生成的订单初始化待付款状态，接入支付模块
        };
        // 核心：依次调用后端直接下单的接口
        return this.$request.post('/orders/add', orderData).then(res => {
          if (res.code === '200') {
            // 如果下单成功，那么将这个商品从购物车中移出
            return this.$request.delete('/cart/delete/' + item.id);
          } else {
            // 如果因为库存不足等原因失败，则抛出异常阻止
            return Promise.reject(res.msg || '商品 ' + item.goods.name + ' 下单失败');
          }
        });
      });

      // 监听所有订单是否全部成功发布
      Promise.all(promises).then(() => {
        this.$message.success('购物车结算成功，已生成订单，请尽快去支付！');
        // 跳转到订单页面进行支付
        this.$router.push('/front/orders');
      }).catch(err => {
        this.$message.error(err);
        this.loadCart(); // 有失败的时候局部刷新下购物车看剩下的
      });
    }
  }
}
</script>

<style scoped>
.main-content {
  width: 75%;
  margin: 20px auto;
  min-height: 30vh;
}
.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}
</style>
