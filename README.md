# 师生谈心谈话记录生成系统

基于 Vue 3 + Spring Boot 的高校谈心谈话全过程管理系统。系统不是单纯的记录表单，而是覆盖“学生预约 → 教师确认 → 谈话记录生成 → 回访提醒 → 阶段总结 → 材料导出”的完整业务闭环。

## 主要功能

- 基于 JWT 的登录与管理员、教师、学生三级权限
- 学生档案管理与 Excel 导入
- 谈话预约、改期、接受、拒绝、完成状态流转
- 谈话记录新增、编辑、归档、检索
- 根据要点自动生成正式谈话记录，支持可选的大模型接口和无网络模板降级
- 文本润色、学生阶段性谈话总结
- 后续回访任务、到期提醒、完成反馈
- 首页待办与业务统计
- 谈话模板管理
- 单次记录和学生历史记录导出为 Word
- Docker Compose 在 Linux 上一键部署

## 技术栈

- 前端：Vue 3、Vite、Vue Router、Pinia、Element Plus、Axios
- 后端：Spring Boot 3、Spring Security、Spring Data JPA、JWT、Apache POI
- 数据库：MySQL 8（开发环境也支持 H2）
- 部署：Docker、Docker Compose、Nginx

## 快速启动（Linux）

```bash
cp .env.example .env
docker compose up -d --build
```

启动后访问：`http://服务器IP`

默认账号：

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | admin | admin123 |
| 教师 | teacher | teacher123 |
| 学生 | student | student123 |

首次部署后应立即修改默认密码。

## 本地开发

后端：

```bash
cd backend
mvn spring-boot:run
```

前端：

```bash
cd frontend
npm install
npm run dev
```

开发环境默认使用 H2 文件数据库；生产环境由 Docker Compose 注入 MySQL 配置。

提交前可执行完整验证：

```bash
cd backend && mvn test
cd ../frontend && npm install && npm run build
```

## 可选 AI 配置

系统默认不依赖外部 AI，未配置接口时使用内置结构化模板生成完整记录。需要接入 OpenAI 兼容接口时，在 `.env` 中配置：

```env
AI_ENABLED=true
AI_BASE_URL=https://example.com/v1
AI_API_KEY=your-key
AI_MODEL=your-model
```

启用外部 AI 前，应确认学校的数据管理要求，避免将不必要的个人敏感信息发送到第三方接口。未启用时，内置生成器仍能完成主要业务流程。

## 目录结构

```text
backend/              Spring Boot API
frontend/             Vue 管理端与学生端（含 Nginx 配置）
docs/                 毕业设计与演示说明
docker-compose.yml    Linux 一键部署编排
```

## 业务边界

本系统用于教育管理和谈话材料整理，不进行心理疾病诊断，不替代专业心理咨询。敏感记录默认仅对对应教师和管理员可见。
