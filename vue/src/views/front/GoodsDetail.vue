<template>
  <div style="width: 60%;min-height: 90vh;margin: 10px auto">
    <div style="display: flex">
      <div style="flex: 4">
        <el-image v-if="goods.cover" style="width: 400px; height: 300px" :src="goods.cover" fit="cover" :preview-src-list="[goods.cover]"></el-image>
      </div>
      <div style="flex: 6">
        <div style="padding: 0 15px">
          <b style="font-size: 20px;color: #303133;">{{goods.name}}</b>
        </div>
        <div style="padding: 0 15px;margin-top: 10px;">
          <p style="font-size: 11px;color: #606266;line-height: 17px;">{{goods.descr}}</p>
          <div style="border-bottom: 1px dashed #eaeaea;margin-top: 10px"></div>
        </div>
        <div style="display: flex;padding: 0 15px;margin-top: 20px;align-items: center">
          <div>
            <span style="font-size: 11px;color: #606266">价格：</span>
            <span style="font-size: 17px;color: #ff6700;font-weight: bold">￥{{goods.price}}</span>
          </div>
          <div style="margin-left: 20px">
            <span style="font-size: 11px;color: #606266">库存：{{goods.store}}</span>
          </div>
          <div style="margin-left: 20px">
            <span style="font-size: 11px;color: #606266">累计热销：{{goods.sales || 0}}</span>
          </div>
        </div>
        <div style="padding: 0 15px;margin-top: 20px">
          <span style="font-size: 11px;color: #606266">上架时间：{{goods.date}}</span>
        </div>
        <div style="display: flex;padding: 0 15px;margin-top: 15px;gap: 20px">
          <div>
            <el-input-number v-model="num" @change="handleChange" :min="1" :max="goods.store" label="描述文字"></el-input-number>
          </div>
          <div>
            <!-- 毕设新增：加入购物车功能按钮 -->
            <el-button type="warning" style="width: 140px" @click="addCart">加入购物车</el-button>
          </div>
          <div>
            <el-button type="primary" style="width: 140px" @click="buy">立即购买</el-button>
          </div>
          <div>
            <el-button :type="isCollect ? 'danger' : 'warning'" style="width: 140px" @click="collect">{{isCollect ? '已收藏' : '收藏'}}</el-button>
          </div>
        </div>
      </div>
    </div>

    <div style="margin-top: 30px">
      <el-card>
        <el-tabs v-model="activeName" type="card" @tab-click="handleClick">
          <el-tab-pane label="详细介绍" name="goods">
            <div class="w-e-text" v-html="goods.content"></div>
          </el-tab-pane>
          <el-tab-pane label="商品评价" name="comment">
            <!-- 评价功能主面板区域 -->
            <div style="padding: 20px;">
              <!-- 发表新评价区域 -->
              <div style="margin-bottom: 20px;">
                <!-- 评分组件，默认绑定 5 分，用于让用户点选星星为商品打分 -->
                <el-rate v-model="rate" style="margin-bottom: 10px;"></el-rate>
                <div style="display: flex; gap: 10px;">
                  <!-- 内容输入框，收集当前想发表的对商品的评论文字文本 -->
                  <el-input type="textarea" v-model="commentContent" placeholder="请输入你的评价内容..." :rows="3" style="flex: 1;"></el-input>
                  <!-- 提交评价功能按钮 -->
                  <el-button type="primary" @click="submitComment" style="height: 75px;">发表评价</el-button>
                </div>
              </div>
              
              <!-- 已有评价列表展示区域，使用 v-if 进行判断：只有存在数据才执行此块标签内容的加载和呈现 -->
              <!-- [新增特性：滚动条容器] 在外部容器中加入了最大高度控制(max-height)并设置超出垂直域可滚动(overflow-y: auto)，从而实现多条评论时被包裹在一个局部的窗口内部，避免父页面被无限制撑长 -->
              <div v-if="comments.length > 0" style="max-height: 300px; overflow-y: auto; padding-right: 15px;">
                <!-- 遍历循环后端返回的评价列表 -->
                <div v-for="item in comments" :key="item.id" style="border-bottom: 1px solid #eaeaea; padding: 15px 0; display: flex;">
                  <!-- 每一条对应用户的头像。若不存在该用户头像的话就给个 Element UI 的全局默认展示占位切图 -->
                  <img :src="item.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" style="width: 50px; height: 50px; border-radius: 50%; margin-right: 15px;" alt="">
                  <!-- 中间块部分：顶部的名字与时间，以及下部的具体描述与显示分数 -->
                  <div style="flex: 1;">
                    <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                      <!-- 用户昵称，通过后端的关联查询封装直接在这渲染绑定显示 -->
                      <span style="font-weight: bold; color: #333;">{{ item.userName }}</span>
                      
                      <!-- 发表此天动态或者评价创建的具体字符串的时间 -->
                      <span style="color: #999; font-size: 12px;">{{ item.time }}</span>
                    </div>
                    <!-- 只读样式的分值星级，直接用来向其他用户呈现发表者的分数值 -->
                    <el-rate v-model="item.rate" disabled show-score text-color="#ff9900" score-template="{value}"></el-rate>
                    <!-- 发表的具体评论的描述正文 -->
                    <div style="margin-top: 10px; color: #666; line-height: 1.5;">
                      {{ item.content }}
                    </div>

                    <!-- [新增特性：展示商家回复] v-if 判断该评论实体中的 reply 字段是否有商家写的回复数据。如果有，则以嵌套底色的区块化格式将其加载在这条个人评价贴子的下部 -->
                    <div v-if="item.reply" style="margin-top: 15px; padding: 12px 15px; background-color: #f5f5f5; border-radius: 6px; color: #606266; font-size: 13px; line-height: 1.6;">
                      <span style="color: #ff6700; font-weight: bold; margin-right: 5px;">商家回复：</span>
                      <span>{{ item.reply }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <!-- v-else块为评论空状态显示页面组件布局替代块 -->
              <div v-else style="text-align: center; color: #999; padding: 30px 0;">
                暂无评价内容，快来发表你的看法吧！
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="购买须知" name="notice">
            <div style="padding: 25px;">
              <h3 style="color: #333;margin: 15px 0;">购买说明</h3>
              <div>
                <div style="margin: 10px 0;color: #666;">1、正品保证</div>
                <div style="margin: 10px 0;color: #666;">2、7天无理由退货</div>
                <div style="margin: 10px 0;color: #666;">3、全国包邮</div>
                <div style="margin: 10px 0;color: #666;">4、售后无忧</div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>
  </div>
</template>

<script>
export default {
  name: "GoodsDetail",
  data(){
    return{
      id: this.$route.query.id,
      goods: {},
      num: 1,
      activeName: 'goods',
      user: localStorage.getItem("user") ? JSON.parse(localStorage.getItem("user")) : {},
      isCollect: false,
      comments: [],
      commentContent: '',
      rate: 5
    }
  },
  created() {
    this.loadGoods()
    this.loadComments()
  },
  methods:{
    /**
     * 该方法会在生命周期或者提交之后运行
     * 作用：按照目前所在的具体商品编号调接口查数据库里相关商品评价和星级评分
     */
    loadComments() {
      this.$request.get('/comment/selectByGoodsId?goodsId=' + this.id).then(res => {
        if (res.code === '200') {
          // 请求成功：将数据映射给视图对应的数组内以供在模板里进行通过 v-for 的页面渲染展示
          this.comments = res.data
        }
      })
    },
    
    /**
     * 该方法即点击 "发表" 时触发的前端发部核心主方法封装
     * 作用：封装要新增数据内容，请求给后端的对应接口控制器以并写入数据库。
     */
    submitComment() {
      // 通过 localStorage 的判断判断当前的前端客户是否登录状态，没有提示然后直接中断下面进行的动作方法
      if (!this.user.id) {
        this.$message.warning('请先登录后评价')
        return
      }
      
      // 防止后端保存一些类似于单纯的空值（空格啥可以进行扩充优化功能检查的）
      if (!this.commentContent) {
        this.$message.warning('评价内容不能为空')
        return
      }
      
      // 声明请求给后端的评价主要结构参数字典（对象包裹的）
      let data = {
        goodsId: this.id, // 所要评论的商品当前页关联id
        content: this.commentContent, // 评价填入的正文的内容
        rate: this.rate // 用户赋予的点星数的分级
      }
      
      // 正式的网络接口请求调用以及回掉回调成功时的处理函数
      this.$request.post('/comment/add', data).then(res => {
        if (res.code === '200') {
          this.$message.success('评价成功')
          
          // 对表单里的填写的数据通过绑定的 V-model 进行赋空，重制以备可以方便连续二次点评使用
          this.commentContent = ''
          this.rate = 5
          
          // 操作完进行本页评价刷新重新回现刚才自己发的最新一条数据的记录（通过刷新来实现）
          this.loadComments()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    loadGoods(){
      this.$request.get('/goods/selectById?id=' + this.id).then(res => {
        this.goods = res.data
        this.isCollect = this.goods.isCollect
      })
    },
    // [毕设新增] 加入购物车逻辑
    addCart() {
      if (!this.user.id) {
        this.$message.warning('请先登录再操作')
        this.$router.push('/login')
        return
      }
      let data = {
        userId: this.user.id,
        goodsId: this.goods.id,
        num: this.num
      }
      this.$request.post('/cart/add', data).then(res => {
        if (res.code === '200') {
          this.$message.success('加入购物车成功')
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    handleChange(value) {
      this.num = value;
      console.log(this.num)
    },
    handleClick(tab, event) {
      console.log(tab, event);
    },
    collect(){
      const data = {goodsId: this.goods.id}
      this.$request.post('/collect/add',data).then(res => {
        if (res.code == '200'){
          this.$notify.success({title: '成功', message: '收藏成功', showClose: false, duration: 2000});
          this.isCollect = true
        } else {
          this.$notify.error({title: '成功', message: res.msg, showClose: false, duration: 2000});
          this.isCollect = false
        }
        this.loadGoods()
      })
    },
    buy(){
      const data = {
        name: this.goods.name,
        goodsId: this.goods.id,
        price: this.goods.price * this.num,
        nums: this.num,
        userName: this.user.username,
        userPhone: this.user.phone,
        userAddress: this.user.address,
        userId: this.user.id
      }
      this.$request.post('/orders/add',data).then(res => {
        if (res.code == '200'){
          this.$notify.success({title: '成功', message: '下单成功，请尽快支付', showClose: false, duration: 2000});
          this.$router.push('/front/orders')
        } else {
          this.$notify.error({title: '成功', message: res.msg, showClose: false, duration: 2000});
        }
      })
    }
  }
}
</script>

<style scoped>

</style>