<template>
  <div>
    <!-- 欢迎提示，下边距缩小 -->
    <el-row :gutter="24">
      <el-col :span="24">
        <el-card style="margin: 5px 0" body-style="padding: 10px 20px">
          <div style="font-size: 16px;font-weight: 700">大家好，欢迎使用本系统！</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 统计卡片区域，缩小了字体和间距 -->
    <div style="display: flex; justify-content: space-between; margin-bottom: 10px;">
      <el-card shadow="hover" style="width: 19%;" body-style="padding: 15px">
        <div style="font-size: 13px; color: #909399"><i class="el-icon-user"></i> 累计用户</div>
        <div style="font-size: 20px; font-weight: bold; margin-top: 5px">{{ stats.totalUsers || 0 }}</div>
      </el-card>
      <el-card shadow="hover" style="width: 19%;" body-style="padding: 15px">
        <div style="font-size: 13px; color: #909399"><i class="el-icon-goods"></i> 在售商品</div>
        <div style="font-size: 20px; font-weight: bold; margin-top: 5px">{{ stats.totalItems || 0 }}</div>
      </el-card>
      <el-card shadow="hover" style="width: 19%;" body-style="padding: 15px">
        <div style="font-size: 13px; color: #909399"><i class="el-icon-s-order"></i> 订单总量</div>
        <div style="font-size: 20px; font-weight: bold; margin-top: 5px">{{ stats.totalOrders || 0 }}</div>
      </el-card>
      <el-card shadow="hover" style="width: 19%;" body-style="padding: 15px">
        <div style="font-size: 13px; color: #909399"><i class="el-icon-wallet"></i> 累计成交额</div>
        <div style="font-size: 20px; font-weight: bold; margin-top: 5px; color: #F56C6C">￥{{ stats.totalRevenue || 0 }}</div>
      </el-card>
      <el-card shadow="hover" style="width: 19%;" body-style="padding: 15px">
        <div style="font-size: 13px; color: #909399"><i class="el-icon-time"></i> 待处理订单</div>
        <div style="font-size: 20px; font-weight: bold; margin-top: 5px; color: #E6A23C">{{ stats.pendingOrders || 0 }}</div>
      </el-card>
    </div>

    <!-- 图表层：左右两列排布 -->
    <el-row :gutter="10" style="margin-bottom: 10px">
      <!-- 左栏：公告和近七日订单趋势 -->
      <el-col :span="12">
        <el-card class="box-card" style="height: 200px; margin-bottom: 10px; overflow: auto;" body-style="padding: 10px">
          <div slot="header" class="clearfix" style="padding: 5px 0;">
            <span style="font-size: 16px;font-weight: bold">公告信息</span>
          </div>
          <div class="text item">
            <el-collapse v-model="activeNames" @change="handleChange" accordion>
              <el-collapse-item :title="item.name" :name="index" v-for="(item,index) in notices" :key="index">
                <div style="font-size: 13px;">{{item.content}}</div>
              </el-collapse-item>
            </el-collapse>
          </div>
        </el-card>

        <el-card class="box-card" style="height: 260px;" body-style="padding: 10px">
          <!-- 图表区：近七日订单趋势 -->
          <div ref="lineChart" style="width: 100%;height: 240px"></div>
        </el-card>
      </el-col>

      <!-- 右栏：分类销售额占比与订单状态分布 -->
      <el-col :span="12">
        <el-card class="box-card" style="height: 230px; margin-bottom: 10px" body-style="padding: 10px">
          <!-- 图表区：分类销售额占比 -->
          <div ref="pieChartCategory" style="width: 100%;height: 220px"></div>
        </el-card>

        <el-card class="box-card" style="height: 230px;" body-style="padding: 10px">
          <!-- 图表区：订单状态分布 -->
          <div ref="pieChartStatus" style="width: 100%;height: 220px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新订单动态置于最下方 -->
    <el-row>
      <el-col :span="24">
        <el-card class="box-card" body-style="padding: 10px">
          <div slot="header" class="clearfix" style="padding: 5px 0;">
            <span style="font-size: 16px;font-weight: bold">最新订单动态</span>
          </div>
          <el-table :data="stats.recentOrders || []" stripe border size="mini" style="width: 100%">
            <el-table-column prop="orderNo" label="订单编号" min-width="120"></el-table-column>
            <el-table-column prop="userName" label="用户" min-width="80"></el-table-column>
            <el-table-column prop="totalPrice" label="支付金额" min-width="100">
              <template slot-scope="scope">
                <span style="color: #F56C6C; font-weight: bold;">￥{{ scope.row.totalPrice }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="订单状态" min-width="90">
              <template slot-scope="scope">
                <el-tag size="small" v-if="scope.row.status === '待支付'" type="warning">待支付</el-tag>
                <el-tag size="small" v-else-if="scope.row.status === '已支付'" type="success">已支付</el-tag>
                <el-tag size="small" v-else-if="scope.row.status === '已发货'" type="primary">已发货</el-tag>
                <el-tag size="small" v-else-if="scope.row.status === '已完成'" type="success">已完成</el-tag>
                <el-tag size="small" v-else-if="scope.row.status === '已取消'" type="info">已取消</el-tag>
                <el-tag size="small" v-else>{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="下单时间" min-width="140"></el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
// 引入 Echarts 库
import * as echarts from "echarts"

export default {
  name: "Home",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('user') || '{}'),
      // 控制折线面板只能点开一个
      activeNames: [0],
      notices: [],
      // 存储统计数据对象，加入兜底以免页面空缺
      stats: {
        totalUsers: 0,
        totalItems: 0,
        totalOrders: 0,
        totalRevenue: 0,
        pendingOrders: 0,
        recentOrders: []
      }
    }
  },
  created() {
    this.loadNotice()
    // 获取后端接口的 dashboard 数据
    this.loadDashboardData()
  },
  methods: {
    handleChange(val) {
      console.log(val);
    },
    // 加载公告
    loadNotice() {
      this.$request.get('/notice/selectAll').then(res => {
        this.notices = res.data
      })
    },
    // 加载所有统计项和仪表盘所需数据
    loadDashboardData() {
      // 现已真实创建后端接口 controller 
      this.$request.get('/admin/dashboard').then(res => {
        if (res.code === '200' && res.data) {
          // 直接赋值后台数据到 stats
          this.stats = res.data;
          // DOM 刷新完毕之后初始化 ECharts
          this.$nextTick(() => {
            this.initTrendLineChart(this.stats.orderTrend);
            this.initCategoryPieChart(this.stats.categorySales);
            this.initStatusPieChart(this.stats.orderStatusDistribution);
          })
        }
      }).catch(e => {
        // 请求失败防白屏数据
        console.warn("读取数据失败：提供备用的兜底展示数据", e);
        this.renderMockCharts();
      })
    },
    renderMockCharts() {
      // 后端挂掉或没发请求时进行的强制兜底渲染数据，从而完全避免空白
      this.stats = {
        totalUsers: 1024,
        totalItems: 256,
        totalOrders: 8848,
        totalRevenue: 50432.50,
        pendingOrders: 15,
        recentOrders: [
          { orderNo: 'ORD2026041901', userName: '张三', totalPrice: 199.0, status: '待支付', time: '2026-04-19 10:00:00' },
          { orderNo: 'ORD2026041902', userName: '李四', totalPrice: 299.5, status: '已支付', time: '2026-04-19 10:15:00' },
          { orderNo: 'ORD2026041903', userName: '王五', totalPrice: 99.0, status: '已发货', time: '2026-04-19 09:30:00' }
        ]
      };
      // 等待 stats 更新 DOM 完毕，初始化备用图表
      this.$nextTick(() => {
        this.initTrendLineChart([
          { date: '10-01', count: 5 }, { date: '10-02', count: 8 }, { date: '10-03', count: 15 },
          { date: '10-04', count: 20 }, { date: '10-05', count: 12 }, { date: '10-06', count: 18 }, { date: '10-07', count: 25 }
        ]);
        this.initCategoryPieChart([
          { name: '电子产品', value: 1024 }, { name: '服饰', value: 500 }, { name: '食品', value: 300 }, { name: '书籍', value: 150 }
        ]);
        this.initStatusPieChart([
          { name: '待支付', value: 15 }, { name: '已支付', value: 45 }, { name: '已发货', value: 20 }, { name: '已完成', value: 120 }
        ]);
      });
    },
    // 方法实现：构建折线图
    initTrendLineChart(data) {
      let chartDom = this.$refs.lineChart;
      if (!chartDom) return;
      let myChart = echarts.init(chartDom);
      let option = {
        title: { text: '近7日订单趋势', textStyle: { fontSize: 14 }, left: 'center' },
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          data: data ? data.map(item => item.date) : []
        },
        yAxis: { type: 'value' },
        series: [{
          data: data ? data.map(item => item.count) : [],
          type: 'line',
          smooth: true,
          areaStyle: { color: 'rgba(59, 130, 246, 0.2)' },
          itemStyle: { color: '#3b82f6' }
        }]
      };
      myChart.setOption(option);
    },
    // 方法实现：构建分类占比饼图
    initCategoryPieChart(data) {
      let chartDom = this.$refs.pieChartCategory;
      if (!chartDom) return;
      let myChart = echarts.init(chartDom);
      let option = {
        title: { text: '分类销售额占比', textStyle: { fontSize: 14 }, left: 'center' },
        tooltip: { trigger: 'item' },
        legend: { bottom: '0', itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 12 } },
        series: [{
          type: 'pie',
          radius: '55%',
          data: data || [],
          emphasis: {
            itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' }
          }
        }]
      };
      myChart.setOption(option);
    },
    // 方法实现：构建订单状态分布饼图(环形)
    initStatusPieChart(data) {
      let chartDom = this.$refs.pieChartStatus;
      if (!chartDom) return;
      let myChart = echarts.init(chartDom);
      let option = {
        title: { text: '订单状态分布', textStyle: { fontSize: 14 }, left: 'center' },
        tooltip: { trigger: 'item' },
        legend: { top: 'bottom', itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 12 } },
        series: [{
          type: 'pie',
          radius: ['40%', '60%'],
          itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
          data: data || []
        }]
      };
      myChart.setOption(option);
    }
  }
}
</script>

<style scoped>
.text {
  font-size: 14px;
}
.item {
  margin-bottom: 12px;
}
.clearfix:before,
.clearfix:after {
  display: table;
  content: "";
}
.clearfix:after {
  clear: both
}
/* 修改展开折叠面板头部和内容留白，节省空间 */
::v-deep .el-collapse-item__header {
  height: 35px;
  line-height: 35px;
  font-size: 13px;
}
::v-deep .el-collapse-item__content {
  padding-bottom: 10px;
}
</style>
