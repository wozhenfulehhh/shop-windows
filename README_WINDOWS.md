# Windows 本地运行适配说明

该项目之前为了适配 Linux 系统、Docker 和 K8s 部署，被修改成了适合容器内网络以及 Nginx 反向代理配置的格式。为了能在 Windows 下面开箱即用地本地运行（不依赖 Nginx），对整个项目的部分网络及数据库配置进行了回退和修改。

## 主要修改的文件及内容

### 1. 前端接口请求基础地址
- **修改文件：** 
  - `vue/src/utils/request.js`
  - `vue/src/main.js`
  - `vue/src/views/front/Person.vue`
  - `vue/src/views/front/Profile.vue`
  - `vue/src/views/manager/Person.vue`
  - `vue/src/conponents/AiChatbot.vue`
- **修改内容：** 
  将 `axios` 实例的 `baseURL` 从 `/api` 改回了 `http://localhost:9999`；全局变量 `$baseUrl` 同样改回了本地后端地址；并修复了所有组件中被写死的图片上传组件 `action="/api/file/upload"`（改成了 `:action="$baseUrl + '/file/upload'"`）和硬编码的长连接地址（`/api/ai/...` 改为 `http://localhost:9999/ai/...`）。
  - **原因：** 在 Docker/K8s 部署时，通常会通过 Nginx 将 `/api` 前缀代理转发给后端的 9999 端口，以解决跨域并隐藏真实后端地址。但在 Windows 本地运行前端时，一般不会专门配置 Nginx。直接指向运行后的后端服务地址（`localhost:9999`），同时依靠 Spring Boot 后端中的 `CorsConfig` 实现跨域问题。除了请求拦截器外，很多 Vue 组件直接使用了硬编码地址或者 `$baseUrl` 来单独定义 `action`，需连同一起修改配置否则会导致图片无法在页面中正确渲染和上传。

### 2. 后端数据库连接地址
- **修改文件：** `springboot/src/main/resources/application.yml`
- **修改内容：** 
  将 `spring.datasource.url` 中的数据库 Host（主机名）从容器别名 `mysql` 改回了 `localhost`。
  - **原因：** 在 Docker Compose 等容器化编排中，不同服务通常通过容器名称互相访问（如 `mysql:3306`）。而在 Windows 本地开发时，MySQL 服务是在本机系统的默认 `3306` 端口运行的，因此要改为 `localhost`。

### 3. 数据库初始化文件及图片资源路径
- **修改文件：** `sql/bli_mall.sql`
- **修改内容：** 
  将文件内各表中写死在图片的存储路径统一替换回了本地运行模式的路径，即把 `/api/file/download/xxx.png` 批量替换成了 `http://localhost:9999/file/download/xxx.png`。
  - **原因：** 因为之前使用了 `/api` 作为请求前缀及反向代理规则，其图片地址也在插入数据库时改成了带 `/api/`。现在本地运行取消了此代理，因此把图片路径替换回后端 `FileController` 可以直接通过本地请求获取图片流响应的真实地址。

## Windows 下项目运行方法总结
1. **启动数据库：** 确保 Windows 下已经运行 MySQL (3306)，并且导入了最新的 `bli_mall.sql` 创建数据库表及初始化数据。
2. **启动后端：** 在 `springboot` 目录下打开，通过普通 Spring Boot Main 方法（`SpringbootApplication`）启动即可，监听 `9999` 端口。
3. **启动前端：** 在 `vue` 目录下执行 `npm i` 安装依赖，完成后运行 `npm run serve`，默认会在 `8080` 端口开启 Vue 本地界面，它会直接和 `9999` 端口后端完成通信。