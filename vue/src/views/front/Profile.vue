<template>
  <div class="page-container">
    <div class="profile-container">
      <!--侧边导航栏，模仿 ProfileView.vue 设计，去除了行为记录和地址-->
      <aside class="sidebar-card">
        <div class="user-card">
          <div class="avatar-wrapper">
            <img v-if="user.avatar" :src="user.avatar" alt="Avatar" />
            <div v-else class="avatar-placeholder">{{ user.name ? user.name.charAt(0) : '访' }}</div>
          </div>
          <div class="user-info">
            <h3>{{ user.name || user.username }}</h3>
            <p>{{ user.role === 'USER' ? '普通用户' : user.role || '访客' }}</p>
          </div>
        </div>
        <!-- [修改] 侧边导航栏通过 activeTab 控制视图切换，而非路由跳转 -->
        <nav class="sidebar-menu">
          <div class="menu-item" :class="{ active: activeTab === 'profile' }" @click="activeTab = 'profile'">
            <i class="el-icon-user"></i> 个人资料
          </div>
          <div class="menu-item" :class="{ active: activeTab === 'orders' }" @click="activeTab = 'orders'">
            <i class="el-icon-s-order"></i> 我的订单
          </div>
          <div class="menu-item" :class="{ active: activeTab === 'collect' }" @click="activeTab = 'collect'">
            <i class="el-icon-star-off"></i> 我的收藏
          </div>
          <div class="menu-item" :class="{ active: activeTab === 'comment' }" @click="activeTab = 'comment'">
            <i class="el-icon-chat-dot-round"></i> 我的评价
          </div>
          <div class="menu-item" :class="{ active: activeTab === 'password' }" @click="activeTab = 'password'">
            <i class="el-icon-lock"></i> 修改密码
          </div>
          <div class="menu-item text-danger" @click="logout">
            <i class="el-icon-switch-button"></i> 退出登录
          </div>
        </nav>
      </aside>

      <!--内容区主体，取代了原来的单调小表单-->
      <section class="content-section">
        <!-- [修改] 仅当 activeTab 为 profile 时显示个人资料卡片 -->
        <el-card v-show="activeTab === 'profile'" class="box-card" shadow="never">
          <div slot="header" class="clearfix">
            <span style="font-size: 18px; font-weight: bold;">个人资料</span>
            <span style="font-size: 13px; color: #909399; margin-left: 10px;">完善你的账号信息</span>
          </div>

          <!--头像上传区域，增加了预览效果提示-->
          <div class="avatar-upload-box">
            <div class="avatar-preview">
              <img v-if="user.avatar" :src="user.avatar" />
              <div v-else class="avatar-placeholder-large">{{ user.name ? user.name.charAt(0) : '访' }}</div>
            </div>
            <div class="avatar-actions">
               <el-upload
                  :action="$baseUrl + '/file/upload'"
                  :headers="{ token: user.token }"
                  :show-file-list="false"
                  :on-success="handleAvatarSuccess"
              >
                <el-button size="small" type="primary" plain>更换头像</el-button>
              </el-upload>
              <span class="avatar-hint">支持 JPG/PNG 格式，头像上传后请点击下方保存生效</span>
            </div>
          </div>

          <!--详情表单呈现用两列栅格，增加美观度-->
          <el-form :model="user" label-width="100px" label-position="left">
            <div class="form-grid">
              <el-form-item label="用户名">
                <el-input v-model="user.username" disabled />
              </el-form-item>
              <el-form-item label="姓名">
                <el-input v-model="user.name" placeholder="请输入姓名" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="user.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="邮箱地址">
                <el-input v-model="user.email" placeholder="请输入邮箱地址" />
              </el-form-item>
              <el-form-item label="年龄">
                <el-input v-model="user.age" placeholder="请输入年龄" />
              </el-form-item>
              <el-form-item label="性别">
                <el-radio-group v-model="user.sex">
                  <el-radio label="男">男</el-radio>
                  <el-radio label="女">女</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="联系地址" class="full-width">
                <el-input type="textarea" v-model="user.address" placeholder="请输入常用联系地址" />
              </el-form-item>
              <el-form-item label="个人介绍" class="full-width">
                <el-input type="textarea" :rows="3" v-model="user.infos" placeholder="介绍一下自己吧" />
              </el-form-item>

              <!--余额和充值-->
              <el-form-item label="账户余额" class="full-width balance-item">
                <div style="display: flex; align-items: center; gap: 20px;">
                  <span class="balance-text">￥ {{ user.account || '0.00' }}</span>
                  <el-button type="warning" size="small" plain @click="handleOpen">充值</el-button>
                </div>
              </el-form-item>
            </div>

            <div class="form-footer">
              <el-button type="primary" size="medium" @click="update">保存修改</el-button>
            </div>
          </el-form>
        </el-card>

        <!-- 内部充值弹窗 -->
        <el-dialog title="账户充值" :visible.sync="dialogFormVisible" width="400px" :close-on-click-modal="false" custom-class="recharge-dialog">
          <el-form label-width="80px" :model="user">
            <el-form-item label="充值金额">
              <el-input-number v-model="account" :min="1" :max="100000" label="金额" style="width: 100%;"></el-input-number>
            </el-form-item>
            <el-form-item label="支付方式">
              <el-radio-group v-model="type" size="small">
                <el-radio-button label="微信支付"></el-radio-button>
                <el-radio-button label="支付宝支付"></el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-form>
          <div slot="footer" class="dialog-footer">
            <el-button @click="dialogFormVisible = false"> 取 消 </el-button>
            <el-button type="primary" @click="saveRecharge"> 确认充值 </el-button>
          </div>
        </el-dialog>

        <!-- [修改] 动态渲染其他功能板块，避免页面跳转 -->
        <div v-if="activeTab === 'orders'" class="embedded-component hide-extras">
          <Orders />
        </div>
        <div v-if="activeTab === 'collect'" class="embedded-component full-width-component">
          <Collect />
        </div>
        <div v-if="activeTab === 'comment'" class="embedded-component hide-extras">
          <Comment />
        </div>
        <div v-if="activeTab === 'password'" class="embedded-component">
          <Password @update:user="$emit('update:user', $event)" />
        </div>

      </section>
    </div>
  </div>
</template>

<script>
// [修改] 引入相关的业务组件，实现单页标签切换
import Orders from './Orders.vue';
import Collect from './Collect.vue';
import Comment from './Comment.vue';
import Password from './Password.vue';

export default {
  name: "Profile",
  components: {
    Orders,
    Collect,
    Comment,
    Password
  },
  data() {
    return {
      activeTab: 'profile', // [修改] 控制当前展示的板块，默认显示个人资料
      user: JSON.parse(localStorage.getItem('user') || '{}'),
      dialogFormVisible: false,
      account: 100,
      type: '微信支付'
    }
  },
  created() {
    this.loadUser()
  },
  methods: {
    /* 加载用户信息，从原 Person.vue 中迁移过来 */
    loadUser() {
      if (!this.user.username) {
        this.$notify.warning({title: '提示', message: '请先登录', showClose: false, duration: 2000});
        this.$router.push('/login')
        return;
      }
      this.$request.get('/user/selectById/' + this.user.id).then(res => {
        if (res.code === '200') {
          let token = this.user.token;
          this.user = res.data;
          this.user.token = token;
        } else {
          this.$notify.error({title: '错误', message: res.msg, showClose: false, duration: 2000});
        }
      })
    },
    /* 保存用户信息 */
    update() {
      this.$request.put('/user/update', this.user).then(res => {
        if (res.code === '200') {
          this.$message.success('资料保存成功')
          localStorage.setItem('user', JSON.stringify(this.user))
          this.$emit('update:user', this.user)
        } else {
          this.$notify.error({title: '错误', message: res.msg, showClose: false, duration: 2000});
        }
      })
    },
    /* 处理头像上传成功后的回显 */
    handleAvatarSuccess(response) {
      if (response.code === '200') {
        this.user.avatar = response.data;
        this.$message.success('头像上传成功，请点击下方"保存修改"以生效');
      } else {
        this.$message.error('上传失败: ' + (response.msg || '未知错误'));
      }
    },
    /* 打开充值弹窗 */
    handleOpen() {
      this.account = 100;
      this.dialogFormVisible = true
    },
    /* 处理充值并保存 */
    saveRecharge() {
      this.user.account = Number(this.user.account || 0) + Number(this.account)
      this.$request.put('/user/update', this.user).then(res => {
        if (res.code === '200') {
          this.$notify.success({title: '成功', message: '充值成功', showClose: false, duration: 2000});
          localStorage.setItem('user', JSON.stringify(this.user))
          this.$emit('update:user', this.user)
          this.dialogFormVisible = false
        } else {
          this.$notify.error({title: '错误', message: res.msg, showClose: false, duration: 2000});
        }
      })
    },
    /* 侧边栏内集成的登出功能 */
    logout() {
      localStorage.removeItem("user");
      this.$router.push('/front/home');
      setTimeout(() => {
        window.location.reload();
      }, 100);
    }
  }
}
</script>

<style scoped>
/* 页面最外层容器背景等设定，带来和 ProfileView.vue 一致的分区效果 */
.page-container {
  background-color: #f5f7fa;
  padding: 20px 0;
  min-height: 80vh;
}

.profile-container {
  display: grid;
  grid-template-columns: 250px 1fr;
  gap: 20px;
  width: 80%;
  margin: 0 auto;
}

/* 侧边栏整体样式 */
.sidebar-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,.05);
  padding: 20px;
  align-self: start;
  /* position: sticky 以便滚屏也能常驻侧边信息 */
  position: -webkit-sticky;
  position: sticky;
  top: 20px;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 15px;
  padding-bottom: 20px;
  margin-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.avatar-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  overflow: hidden;
  background: #ecf5ff;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409EFF;
  font-size: 24px;
  font-weight: bold;
}

.avatar-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-info h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #303133;
}

.user-info p {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.sidebar-menu {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 15px;
  border-radius: 6px;
  color: #606266;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.menu-item:hover {
  background: #f5f7fa;
  color: #409EFF;
}

.menu-item.active {
  color: #409EFF;
  background: #ecf5ff;
  font-weight: bold;
}

.menu-item i {
  font-size: 16px;
}

.text-danger:hover {
  color: #F56C6C !important;
  background: #fef0f0 !important;
}

/* 内容区通用卡片修正 */
.content-section {
  min-width: 0;
}

.box-card {
  border-radius: 8px;
}

.avatar-upload-box {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px dashed #dcdfe6;
  margin-bottom: 25px;
}

.avatar-preview {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  overflow: hidden;
  background: #ecf5ff;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409EFF;
  font-size: 28px;
  font-weight: bold;
  border: 2px solid #fff;
  box-shadow: 0 2px 4px rgba(0,0,0,.1);
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.avatar-hint {
  font-size: 12px;
  color: #909399;
}

/* 双列栅格呈现表单项 */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 40px;
}

.full-width {
  grid-column: 1 / -1;
}

.balance-item {
  margin-top: 10px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.balance-text {
  font-size: 24px;
  font-weight: bold;
  color: #E6A23C;
}

.form-footer {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: flex-start;
}

/* 适配移动端或窄屏 */
@media (max-width: 900px) {
  .profile-container {
    grid-template-columns: 1fr;
    width: 95%;
  }
  
  .sidebar-card {
    position: static;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
  }
}

/* [新增] 嵌入子组件的样式容器与动画，使切换时不显得突兀 */
.embedded-component {
  width: 100%;
  animation: fadeIn 0.3s ease;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
}

/* [新增] 强制重写引入组件( Orders, Comment, Collect )原本在外层为了居中而设置的宽70%限定属性 */
.hide-extras ::v-deep > div,
.full-width-component ::v-deep > div {
  width: 100% !important;
  margin: 0 !important;
  min-height: auto !important;
  box-sizing: border-box;
}

/* [新增] 通过结构伪类和行内样式选择器，完美屏蔽掉 Orders.vue 和 Comment.vue 中底部的常见问题和猜你喜欢区域，不触碰原文件源码 */
.hide-extras ::v-deep > div > div:last-child {
  display: none !important;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(5px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
