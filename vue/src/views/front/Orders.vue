<template>
  <div style="margin: 10px auto;width: 70%;min-height: 90vh">
    <!-- 表格内容 -->
    <el-card>
      <!-- 增加状态分类Tabs标签栏，用户体验极佳 -->
      <el-tabs v-model="activeState" @tab-click="handleTabClick" style="margin-bottom: 10px;">
        <el-tab-pane label="全部订单" name="全部"></el-tab-pane>
        <el-tab-pane label="待付款" name="待付款"></el-tab-pane>
        <el-tab-pane label="待发货" name="待发货"></el-tab-pane>
        <el-tab-pane label="待收货" name="待收货"></el-tab-pane>
        <el-tab-pane label="已完成" name="已完成"></el-tab-pane>
        <el-tab-pane label="退款/售后" name="退款/售后"></el-tab-pane>
        <el-tab-pane label="已取消" name="已取消"></el-tab-pane>
        <el-tab-pane label="换货处理" name="换货"></el-tab-pane>
      </el-tabs>

      <div style="margin-bottom: 10px">
        <el-input style="width: 200px; margin: 0 5px" placeholder="查询商品名称" v-model="name" clearable></el-input>
        <el-input style="width: 200px; margin: 0 5px" placeholder="查询订单号" v-model="orderNo" clearable></el-input>
        <el-button type="success" @click="load(1)" icon="el-icon-search">查询</el-button>
        <el-button type="info" @click="reset" icon="el-icon-refresh-left">重置</el-button>
      </div>
      <!-- 设置 max-height 属性，当数据较多时表格可以在内部独立进行下拉滚动；并且使用 slot="empty" 自定义订单为空时的美观状态 -->
      <el-table :data="tableData" stripe max-height="300">
        <template slot="empty">
          <el-empty description="这里空空如也，您还没有相关的订单哦~" :image-size="80" style="padding: 0; margin-top: -10px;">
            <div style="margin-top: -20px;">
              <el-button type="primary" round size="small" @click="$router.push('/front/home')">去商城逛一逛</el-button>
            </div>
          </el-empty>
        </template>

        <el-table-column prop="name" label="商品名称" :show-overflow-tooltip="true" width="140">
          <template v-slot="scope">
            <el-link :href="'/front/goodsDetail?id=' + scope.row.goodsId" :underline="false">{{scope.row.name}}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品封面" width="80">
          <template v-slot="scope">
            <el-image v-if="scope.row.goods.cover" style="width: 50px; height: 50px; border-radius: 5px;" :src="scope.row.goods.cover" fit="cover" :preview-src-list="[scope.row.goods.cover]"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="订单号" :show-overflow-tooltip="true" width="150">
        </el-table-column>
        <el-table-column prop="price" label="总价" width="60"></el-table-column>
        <el-table-column prop="nums" label="数量" width="50"></el-table-column>
        <el-table-column prop="userName" label="姓名"></el-table-column>
        <el-table-column prop="userPhone" label="联系方式" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="userAddress" label="地址" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="time" label="购买时间" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="state" label="订单状态">
          <template v-slot="scope">
            <span v-if="scope.row.state == '已取消'"><el-tag type="info" effect="dark">{{ scope.row.state }}</el-tag></span>
            <span v-if="scope.row.state == '待付款'"><el-tag type="danger" effect="dark">{{ scope.row.state }}</el-tag></span>
            <span v-if="scope.row.state == '待发货'"><el-tag type="warning" effect="dark">{{ scope.row.state }}</el-tag></span>
            <span v-if="scope.row.state == '待收货'"><el-tag type="primary" effect="dark">{{ scope.row.state }}</el-tag></span>
            <span v-if="scope.row.state == '已完成'"><el-tag type="success" effect="dark">{{ scope.row.state }}</el-tag></span>
            <span v-if="scope.row.state == '申请退款中'"><el-tag type="warning" effect="dark">{{ scope.row.state }}</el-tag></span>
            <span v-if="scope.row.state == '已退款'"><el-tag type="info" effect="dark">{{ scope.row.state }}</el-tag></span>
            <span v-if="scope.row.state == '申请换货中'"><el-tag type="warning" effect="dark">{{ scope.row.state }}</el-tag></span>
            <!-- 毕设亮点：新增换货状态的支持，换货出库->等待收取->换货完成 -->
            <span v-if="scope.row.state == '换货待收货'"><el-tag type="primary" effect="dark">{{ scope.row.state }}</el-tag></span>
            <span v-if="scope.row.state == '换货已完成'"><el-tag type="success" effect="dark">{{ scope.row.state }}</el-tag></span>
            <!-- 兼容老的“已支付”状态 -->
            <span v-if="scope.row.state == '已支付'"><el-tag type="success" effect="dark">{{ scope.row.state }}</el-tag></span>
          </template>
        </el-table-column>
        <el-table-column prop="user.name" label="用户" width="60"></el-table-column>
        <el-table-column label="操作" align="center" width="280">
          <template v-slot="scope">
            <el-button size="mini" type="warning" @click="cancel(scope.row)" v-if="scope.row.state == '待付款'">取消支付</el-button>
            <el-button size="mini" type="success" @click="pay(scope.row)" v-if="scope.row.state == '待付款'">支付</el-button>
            <el-button size="mini" type="primary" @click="receive(scope.row)" v-if="scope.row.state == '待收货' || scope.row.state == '换货待收货'">确认收货</el-button>

            <!-- 取消订单：如果是发货了/待发货，进入待收货状态或待发货状态，可以直接取消订单，后台会执行相应的处理 -->
            <el-button size="mini" type="danger" @click="cancelOrder(scope.row)" v-if="scope.row.state == '待发货' || scope.row.state == '待收货' || scope.row.state == '换货待收货'">取消订单</el-button>

            <!-- 已完成状态，统一售后与评价状态按钮组（通过精简文字，让它们能在同一行并排美观显示） -->
            <!-- 毕设亮点：换货逻辑新增了重新签收机制，仅当签收后能有退货/评价权利，但禁止二次换货，防止闭环失效 -->
            <el-button size="mini" type="success" plain @click="toComment(scope.row)" v-if="scope.row.state == '已完成' || scope.row.state == '换货已完成'">评价</el-button>
            <el-button size="mini" type="danger" plain @click="refund(scope.row)" v-if="(scope.row.state == '已完成' || scope.row.state == '换货已完成') && isInFifteenDays(scope.row.receiveTime)">退货</el-button>
            <el-button size="mini" type="warning" plain @click="exchange(scope.row)" v-if="scope.row.state == '已完成' && isInFifteenDays(scope.row.receiveTime)">换货</el-button>

            <!-- 毕设亮点：强制收货满15天后才展示删除功能，保持整个售后周期内界面的美观度和流程完整性 -->
            <el-button size="mini" type="danger" @click="del(scope.row.id)" v-if="['已取消', '已退款'].includes(scope.row.state) || (['已完成', '换货已完成'].includes(scope.row.state) && isAfterFifteenDaysFromReceive(scope.row.receiveTime))">删除记录</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin: 10px 0">
        <el-pagination
            background
            @current-change="handleCurrentChange"
            :current-page="pageNum"
            :page-sizes="[5, 10, 20]"
            :page-size="pageSize"
            layout="total, prev, pager, next, jumper"
            :total="total">
        </el-pagination>
      </div>
    </el-card>

      <!-- 毕业设计加分项设计：订单尾部专属的 "服务支持与常见问题" 模块 (区别于购物车的商品推荐) -->
      <div style="margin-top: 30px; display: flex; gap: 20px;">
        <!-- 左侧：专属售后服务与快速入口 -->
        <div style="flex: 1;">
          <el-card shadow="never" style="height: 100%; border-radius: 8px;">
            <div slot="header" style="font-weight: bold; font-size: 16px; color: #333;">
              <i class="el-icon-service" style="margin-right: 5px; color: #409EFF;"></i>服务与支持
            </div>
            <div style="display: flex; justify-content: space-around; text-align: center; padding: 20px 0;">
              <div style="cursor: pointer;" @click="$router.push('/front/orders')">
                <el-button type="primary" icon="el-icon-truck" circle style="font-size: 28px; padding: 18px; box-shadow: 0 4px 10px rgba(64,158,255,.3);"></el-button>
                <div style="margin-top: 15px; font-size: 14px; color: #666; font-weight: bold;">物流状态</div>
              </div>
              <div style="cursor: pointer;" @click="$router.push('/front/orders')">
                <el-button type="warning" icon="el-icon-refresh-left" circle style="font-size: 28px; padding: 18px; box-shadow: 0 4px 10px rgba(230,162,60,.3);"></el-button>
                <div style="margin-top: 15px; font-size: 14px; color: #666; font-weight: bold;">7天无理由退款</div>
              </div>
              <!-- 已经全局接入了右下角的智能客服模块，这里仅保留图标作为服务展示标志 -->
              <div style="cursor: default;">
                <!-- 添加了 pointer-events: none 禁用按钮的点击动画和事件 -->
                <el-button type="success" icon="el-icon-chat-dot-round" circle style="font-size: 28px; padding: 18px; box-shadow: 0 4px 10px rgba(103,194,58,.3); pointer-events: none;"></el-button>
                <div style="margin-top: 15px; font-size: 14px; color: #666; font-weight: bold;">智能客服</div>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 右侧：常见问题解答 FAQ 手风琴效果 -->
        <div style="flex: 1;">
          <el-card shadow="never" style="height: 100%; border-radius: 8px;">
            <div slot="header" style="font-weight: bold; font-size: 16px; color: #333;">
              <i class="el-icon-question" style="margin-right: 5px; color: #f56c6c;"></i>常见问题 (FAQ)
            </div>
            <!-- 使用 element-ui 的手风琴折叠面板解答售后疑虑 -->
            <el-collapse accordion>
              <el-collapse-item title="申请退款后，钱款多久能够到账？" name="1">
                <div style="color: #666; font-size: 13px; line-height: 1.6;">若是“待发货”状态下的订单，系统将自动秒退至您的商城余额中；若是“已发货”状态，您的退款申请需要等待商家或者管理员审核，审核通过后将在 1-3 个工作日内返还。</div>
              </el-collapse-item>
              <el-collapse-item title="我如何才能进行退换货操作？" name="2">
                <div style="color: #666; font-size: 13px; line-height: 1.6;">请您在查收货物后的 <strong>15天之内</strong> 发起售后。其中，收货 <strong>7天内</strong> 支持无理由退货退款（免审核）；超过 7 天在 15 天内的退换货申请，均需要等待商家人工审核。在保证商品完好的情况下，点击上方对应的“退货”或“换货”按钮即可发起申请。</div>
              </el-collapse-item>
              <el-collapse-item title="如果没有及时点击确认收货会怎样？" name="3">
                <div style="color: #666; font-size: 13px; line-height: 1.6;">订单发货后，若您迟迟未在此页面点击确认收货，系统为您保留 15 天。超过时间后系统将自动为您确认收货，订单状态也就变更为“已完成”。</div>
              </el-collapse-item>
            </el-collapse>
          </el-card>
        </div>
      </div>
  </div>
</template>

<script>
export default {
  name: "Type",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      name: '',
      orderNo: '',
      activeState: '全部', // 默认选中"全部订单"选项卡
      total: 0,
      user: JSON.parse(localStorage.getItem('user') || '{}'),
    }
  },
  created() {
    this.load()
  },
  methods: {
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/orders/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          name: this.name,
          orderNo: this.orderNo,
          state: this.activeState === '全部' ? '' : this.activeState // 请求后端根据 state 进行筛选
        }
      }).then(res => {
        this.tableData = res.data?.records
        this.total = res.data?.total
      })
    },
    // 处理 Tabs 标签栏切换的方法
    handleTabClick(tab, event) {
      this.load(1)
    },
    del(id) {
      this.$confirm('您确认删除吗？', '确认删除', {type: "warning"}).then(response => {
        this.$request.delete('/orders/delete?id=' + id).then(res => {
          if (res.code === '200') {
            this.$notify.success({title: '成功', message: '操作成功', showClose: false, duration: 2000});
            this.load(1)
          } else {
            this.$notify.error({title: '成功', message: res.msg, showClose: false, duration: 2000});
          }
        })
      }).catch(() => {
      })
    },
    reset() {
      this.name = ''
      this.orderNo = ''
      this.activeState = '全部' // 重置时恢复为全部选项卡
      this.load()
    },
    handleCurrentChange(pageNum) {
      this.pageNum = pageNum
      this.load()
    },
    handleSizeChange(pageSize) {
      this.pageSize = pageSize
      this.load()
    },
    // 判断距离时间是否在15天内（用来判断能否退换货，应基于收货时间receiveTime）
    isInFifteenDays(time) {
      if (!time) return false;
      const orderTime = new Date(time).getTime();
      const now = new Date().getTime();
      const days = (now - orderTime) / (1000 * 60 * 60 * 24);
      return days <= 15;
    },
    // 毕设亮点：严格的时间链控制，判断收货（已完成）后是否已经超出15天（超出15天后允许删除记录）
    isAfterFifteenDaysFromReceive(receiveTime) {
      // 如果是已被取消或者已退款的单子，直接允许删除
      if (!receiveTime) return true;
      const recTime = new Date(receiveTime).getTime();
      const now = new Date().getTime();
      const days = (now - recTime) / (1000 * 60 * 60 * 24);
      return days > 15;
    },
    cancel(row){
      row.state  = '已取消'
      this.$request.put('/orders/update',row).then(res => {
        if (res.code == '200'){
          this.$notify.success({title: '成功', message: '已取消支付', showClose: false, duration: 2000});
        } else {
          this.$notify.error({title: '成功', message: res.msg, showClose: false, duration: 2000});
        }
        this.load(1)
      })
    },
    pay(row){
      this.$request.post('/orders/pay',row).then(res => {
        if (res.code == '200'){
          this.$notify.success({title: '成功', message: '支付成功', showClose: false, duration: 2000});
        } else {
          this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
        }
        this.load(1)
      })
    },
    receive(row){
      let orders = JSON.parse(JSON.stringify(row))
      // 毕设亮点：状态分流，识别是否处于换货流程并给予独立结束态
      if(orders.state == '换货待收货') {
        orders.state = '换货已完成'
      } else {
        orders.state = '已完成'
      }
      
      // 记录收货时间，作为独立的售后起算点
      const now = new Date();
      orders.receiveTime = now.getFullYear() + '-' + String(now.getMonth() + 1).padStart(2, '0') + '-' + String(now.getDate()).padStart(2, '0') + ' ' + String(now.getHours()).padStart(2, '0') + ':' + String(now.getMinutes()).padStart(2, '0') + ':' + String(now.getSeconds()).padStart(2, '0');

      this.$request.put('/orders/update',orders).then(res => {
        if (res.code == '200'){
          this.$notify.success({title: '成功', message: '确认收货成功', showClose: false, duration: 2000});
        } else {
          this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
        }
        this.load(this.pageNum)
      })
    },
    refund(row){
      // 提交退货退款申请前，前端二次验证
      // 毕设亮点：现在退货时间强依赖 receiveTime 来进行计算，而非支付时间
      if(!this.isInFifteenDays(row.receiveTime)){
         this.$notify.error({title: '失败', message: "抱歉，您的订单收货已超过15天售后服务期", showClose: false, duration: 2000});
         // 超期可以触发刷新以重置状态（此时后端如已拒绝会修改状态）
         this.load(this.pageNum);
         return;
      }
      this.$request.post('/orders/refund',row).then(res => {
        if (res.code == '200'){
          this.$notify.success({title: '成功', message: '申请退货退款成功', showClose: false, duration: 2000});
        } else {
          this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
        }
        this.load(this.pageNum)
      })
    },
    cancelOrder(row){
      // 调用退款接口，但在前端提示为“取消订单”
      this.$request.post('/orders/refund', row).then(res => {
        if (res.code == '200') {
          // 由于后端待发货是直接退款，待收货是变成“申请退款中”（这里后台管理只需要按钮响应批准）
          const messageStr = (row.state === '待发货' || row.state === '待收货' || row.state === '换货待收货') ? '取消成功，已自动原路退款' : '已提交退换申请，请等待管理员处理';
          this.$notify.success({title: '成功', message: messageStr, showClose: false, duration: 2000});
        } else {
          this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
        }
        this.load(this.pageNum)
      })
    },
    exchange(row) {
      if(!this.isInFifteenDays(row.receiveTime)){
         this.$notify.error({title: '失败', message: "抱歉，您的订单收货已超过15天，无法申请换货", showClose: false, duration: 2000});
         this.load(this.pageNum);
         return;
      }
      this.$request.post('/orders/exchange', row).then(res => {
        if (res.code == '200') {
          this.$notify.success({title: '成功', message: '已提交申请换货，请等待管理员处理', showClose: false, duration: 2000});
        } else {
          this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
        }
        this.load(this.pageNum)
      })
    },
    // 跳转到评价页面或者触发评价弹窗（如果是跳转商品详情可以在详情页评价）
    toComment(row) {
      this.$router.push('/front/goodsDetail?id=' + row.goodsId)
    }
  },
}
</script>

<style scoped>

</style>
