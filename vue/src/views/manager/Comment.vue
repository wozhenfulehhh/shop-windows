<template>
  <div>
    <!-- 这边是查询条件区域 -->
    <div style="margin-bottom: 20px">
      <el-input style="width: 200px" placeholder="请输入用户名称或用户名进行查询" v-model="userName"></el-input>
      <el-input style="width: 200px; margin-left: 5px" placeholder="请输入商品名称查询评价" v-model="goodsName"></el-input>
      <!-- 条件查询方法通过 load(1) 进行回调，返回到第一页以完成过滤结果展现 -->
      <el-button type="primary" style="margin-left: 10px" @click="load(1)">查 询</el-button>
      <el-button type="info" @click="reset">重 置</el-button>
    </div>

    <!-- 这是评价展示操作的表格区域，和其它管理页面的模板格式保持高度的一致 -->
    <el-table :data="tableData" stripe>
      <el-table-column prop="id" label="序号" width="80"></el-table-column>
      <el-table-column prop="goodsName" label="评论商品名"></el-table-column>
      <el-table-column prop="userName" label="评论用户"></el-table-column>
      <el-table-column prop="content" label="评论内容" show-overflow-tooltip></el-table-column>
      <el-table-column prop="rate" label="评分">
         <template v-slot="scope">
           <el-rate v-model="scope.row.rate" disabled></el-rate>
         </template>
      </el-table-column>
      <el-table-column prop="time" label="评论时间" width="150"></el-table-column>
      <el-table-column prop="reply" label="商家回复" show-overflow-tooltip></el-table-column>
      <el-table-column label="是否隐藏" width="100">
        <!-- 引入 El-Switch 进行开关的显示和实时控制该行的评价是否对买家进行隐藏的操作 -->
        <template v-slot="scope">
          <!-- 采用数值和布尔的双绑定，1 表示隐藏生效 -->
          <el-switch v-model="scope.row.hidden" :active-value="1" :inactive-value="0" @change="changeHidden(scope.row)"></el-switch>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180" align="center">
        <!-- 通过插槽拿到表格的数据进行按钮的挂载方法参数回调 -->
        <template v-slot="scope">
          <!-- 新增一个回复的功能弹载交互对话框 -->
          <el-button size="mini" type="primary" plain @click="handleReply(scope.row)">回复</el-button>
          <!-- 配置弹框操作确认二次检查。避免误删数据 -->
          <el-button size="mini" type="danger" plain @click="del(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 这是进行数据展现和偏移导航底部分页器 -->
    <div style="margin-top: 20px">
      <!-- @current-change 就是当有用户点击了哪一小页的标签跳转时发起方法。该事件回调函数 load(pageNum) 带有选定页数值传人 -->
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

    <!-- 当用户管理员在上面按钮点击了（回复）时所产生的弹层和录入域表单 -->
    <el-dialog title="商家回复" :visible.sync="replyDialogVisible" width="40%" :close-on-click-modal="false">
      <el-form label-width="100px" style="padding-right: 50px">
        <el-form-item label="回复内容">
          <!-- 支持富文本或是长输入以写入回复评论文宣 -->
          <el-input type="textarea" v-model="form.reply" :rows="4"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="replyDialogVisible = false">取 消</el-button>
        <!-- 当我们写完按保存操作发送数据包至后台 API 并且提示该交互已成完成状态 -->
        <el-button type="primary" @click="saveReply">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  /**
   * 设定评价管理页的名字用于在路由引用
   */
  name: "Comment",
  data() {
    return {
      tableData: [], // 后台通过API查到的数据分页存储变量
      pageNum: 1,    // 默认展示1这一页
      pageSize: 10,  // 分页的一页显示的评价列表条数控制
      total: 0,      // 目前满足于查总条项条数用来控制组件的最大数值大小
      userName: '',  // 需要查询的用户检索条件的收集绑定
      goodsName: '', // 需要查询的商品名字输入查询框条件的绑定
      replyDialogVisible: false,  // 评价回复对话显示及关闭布尔开关
      form: {}       // 修改数据暂存表单收集模型
    }
  },
  created() {
    // 钩子发起拉第一页展现表的操作
    this.load(1)
  },
  methods: {
    /**
     * 该前端页面核心拉数据渲染，发送后台API的带参 Get 申请
     * @param pageNum 查询第几页
     */
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum;
      this.$request.get('/comment/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          userName: this.userName,
          goodsName: this.goodsName
        }
      }).then(res => {
        if (res.code === '200') {
          // 因为用Page插件返回值封装所以在数据对象的.records以及.total下
          this.tableData = res.data.records
          this.total = res.data.total
        }
      })
    },
    
    /**
     * 将两边的输入条件绑给字符串归空刷新为全部的原始展示状态列表并且恢复为查询状态 1 页面
     */
    reset() {
      this.userName = ''
      this.goodsName = ''
      this.load(1)
    },
    
    /**
     * 表格里面内置组件开关按钮回调用来请求并更新状态（向用户隐匿这条评级记录）的后台同步开关
     */
    changeHidden(row) {
      this.$request.put('/comment/update', row).then(res => {
        if (res.code === '200') {
          this.$message.success('操作成功')
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    
    /**
     * 点击某一行的（回复）操作时，克隆当前选行的实体进入将要弹出了表单收集暂存区里面并且展开该浮窗
     */
    handleReply(row) {
        // 利用深拷贝把要修的传人，避免跟随着更改表格实时显示污染未存提交的状态
        this.form = JSON.parse(JSON.stringify(row))
        this.replyDialogVisible = true
    },
    
    /**
     * 对话窗体操作栏填满完以后点击保存则对后台执行包含该reply的新内容行的保存刷新，并发起更新页重新载入回调以便刷到列表页去
     */
    saveReply() {
        this.$request.put('/comment/update', this.form).then(res => {
           if (res.code === '200') {
               this.$message.success('回复成功')
               this.replyDialogVisible = false
               this.load(this.pageNum)
           } else {
               this.$message.error(res.msg)
           }
        })
    },

    /**
     * 管理进行表删数据的动作，利用后台的 Delete 注释的按评论的主键 ID 请求路径 API 完成移除之后并发起列表展示更新拉回当前显示面
     */
    del(id) {
      this.$confirm('您确定删除该条评价吗？', '确认删除', {type: "warning"}).then(() => {
        this.$request.delete('/comment/delete?id=' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('操作成功')
            this.load(this.pageNum)
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {})
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum)
    }
  }
}
</script>

<style scoped>

</style>