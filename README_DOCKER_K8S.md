# Docker 与 Kubernetes 部署适配说明

该项目目前已经适配为 **Windows 本地运行版本**（前后端直接通过 `localhost` 通信）。如果未来需要打包成 Docker 镜像，或者使用 Docker Compose、Kubernetes (K8s) 进行容器化编排部署，需要将部分网络和数据库配置修改回适配容器内部通信和 Nginx 反向代理的格式。

**注意：本指南仅作为部署前的修改参考，无需在本地开发时修改。**

## 1. 前端请求配置修改 (Vue)

在容器化部署时，前端通常由 Nginx 托管，并通过 Nginx 将 API 请求反向代理（代理前缀通常为 `/api`）给后端容器，以避免跨域问题并隐藏后端真实地址。

### 修改内容：
1. **全局接口基础地址**：
   - **文件**：`vue/src/utils/request.js`
   - 将 `axios` 的 `baseURL: 'http://localhost:9999'` 修改为 `baseURL: '/api'`。
2. **Vue 原型基础地址**：
   - **文件**：`vue/src/main.js`
   - 将 `Vue.prototype.$baseUrl = 'http://localhost:9999'` 修改为 `Vue.prototype.$baseUrl = '/api'`。
3. **上传组件和硬编码请求**：
   - **涉及文件**：`vue/src/views/front/Person.vue`、`vue/src/views/front/Profile.vue`、`vue/src/views/manager/Person.vue` 等。
   - 将由 `$baseUrl` 或完整 URL 拼接的上传地址修改为 `/api/file/upload`。
   - **文件**：`vue/src/conponents/AiChatbot.vue` 的 `fetch` 请求。
   - 将 `fetch('http://localhost:9999/ai/chat/stream...')` 替换为 `fetch('/api/ai/chat/stream...')`。

## 2. 后端数据库连接配置修改 (Spring Boot)

在 Docker Compose 或 K8s 中，各个服务运行在独立的容器（Pod）中。Spring Boot 后端不能再使用 `localhost` 访问数据库，而应该使用 Docker 网络中的**服务名称**或 K8s 中的 **Service 名称**。

### 修改内容：
- **文件**：`springboot/src/main/resources/application.yml`
- 找到 `spring.datasource.url` 配置。
- 将 `localhost` 替换为你的 MySQL 容器服务名（例如 `mysql` 或 `mysql-service`）。
  ```yaml
  # 修改前
  url: jdbc:mysql://localhost:3306/bli_mall?...
  
  # 修改后
  url: jdbc:mysql://mysql:3306/bli_mall?...
  ```

## 3. 数据库初始化文件修改 (SQL)

数据库中保存了商品的图片路径。如果前端通过 Nginx 访问后端，图片下载链接也需要经过 `/api` 路由，而不能写死。

### 修改内容：
- **文件**：`sql/bli_mall.sql`
- 搜索所有 `http://localhost:9999/file/download/xxx.png`。
- 将它们全部替换为 `/api/file/download/xxx.png`。
- 这样，当数据库初始化数据录入时，前端获取到的图片地址就会自动走 Nginx 代理，不会出现公网访问本地地址的情况。

## 4. 补充：Nginx 代理配置示例

在打包 Vue 项目并配置 Nginx (`vue/default.conf` 等) 时，需要配置相应的代理转发块：

```nginx
server {
    listen       80;
    server_name  localhost;

    location / {
        root   /usr/share/nginx/html;
        index  index.html index.htm;
        try_files $uri $uri/ /index.html;
    }

    # 处理前端所有的 /api 请求，转发给后端的 9999 端口
    location /api/ {
        # 注意：这里的 backend 是你的 Spring Boot 容器名称
        # 视具体网关或路由规则，若后端接口不带 /api，需使用 rewrite 去除
        proxy_pass http://backend:9999/; 
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

通过以上 4 个步骤的修改，当前项目即可顺利在 Docker / Kubernetes 等容器化编排环境中正常部署和通信。