# 校园安全预警系统

## 项目介绍
校园安全预警系统是一个基于 Vue 3 开发的现代化校园安全管理平台，用于监控和预警校园内的各类安全事件。

## 技术栈
- Vue 3
- Vue Router
- Pinia
- Element Plus
- Axios
- Vite
- SCSS

## 开发环境要求
- Node.js >= 16.0.0
- npm >= 7.0.0

## 项目设置
```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产环境
npm run build

# 预览生产环境
npm run preview
```

## 项目结构
```
front/
├── src/
│   ├── api/          # API 请求
│   ├── assets/       # 静态资源
│   ├── components/   # 公共组件
│   ├── router/       # 路由配置
│   ├── stores/       # 状态管理
│   ├── utils/        # 工具函数
│   ├── views/        # 页面组件
│   ├── App.vue       # 根组件
│   └── main.js       # 入口文件
├── public/           # 公共资源
├── index.html        # HTML 模板
├── vite.config.js    # Vite 配置
└── package.json      # 项目配置
```

## 功能特性
- 用户认证与授权
- 实时安全监控
- 预警信息管理
- 数据统计分析
- 系统管理配置

## 开发规范
- 使用 ESLint 进行代码规范检查
- 使用 Prettier 进行代码格式化
- 遵循 Vue 3 组合式 API 风格
- 使用 TypeScript 进行类型检查

## 贡献指南
1. Fork 本仓库
2. 创建特性分支
3. 提交更改
4. 推送到分支
5. 创建 Pull Request

## 许可证
MIT 