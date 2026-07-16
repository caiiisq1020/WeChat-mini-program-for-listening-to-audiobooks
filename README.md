# 听书谷粒随享 — 有声读物平台

基于 Spring Cloud 微服务 + uni-app 的在线有声读物平台，支持专辑管理、在线收听、搜索、直播、支付购买等功能。

## 🏗️ 项目架构

```
听书/
├── tingshu-parent/          # Spring Cloud 微服务后端
│   ├── common/              # 公共模块 (日志/工具/RabbitMQ)
│   ├── model/               # 实体类 & VO
│   ├── service/             # 微服务模块
│   │   ├── service-account/  # 账户服务
│   │   ├── service-album/    # 专辑管理
│   │   ├── service-comment/  # 评论服务
│   │   ├── service-dispatch/ # 任务调度
│   │   ├── service-live/     # 直播服务
│   │   ├── service-order/    # 订单服务
│   │   ├── service-payment/  # 支付服务
│   │   ├── service-search/   # 搜索服务 (ES)
│   │   └── service-user/     # 用户服务
│   ├── service-client/      # Feign 远程调用客户端
│   └── server-gateway/      # API 网关
├── service-cdc/             # Canal CDC 数据同步
└── mp-weixin/               # uni-app 微信小程序
```

## 🛠️ 技术栈

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.0.5 | 微服务框架 |
| Spring Cloud | 2022.0.2 | 微服务治理 |
| Spring Cloud Alibaba | 2022.0.0 | Nacos 注册/配置中心 |
| MyBatis Plus | 3.5.3.1 | ORM |
| MySQL | 8.0 | 关系型数据库 |
| MongoDB | - | 专辑详情/评论 |
| ElasticSearch | - | 专辑全文搜索 |
| Redis + Redisson | 3.20 | 缓存 + 分布式锁 |
| RabbitMQ | - | 消息队列 |
| Kafka | 3.1 | 流处理 |
| Canal | - | MySQL CDC 增量同步 |
| MinIO | 8.2 | 对象存储 |
| XXL-JOB | 2.4 | 分布式任务调度 |
| 腾讯云 VOD | 2.1.4 | 音频点播 |
| 微信支付 | 0.2.9 | 支付集成 |
| Knife4j | 4.1 | API 文档 |

### 前端

| 技术 | 说明 |
|------|------|
| uni-app | 跨平台框架 |
| Vue.js | 微信小程序 |

## ✨ 核心功能

| 模块 | 功能 |
|------|------|
| 🎵 专辑管理 | 创建/编辑/上架专辑，分类管理 |
| 🎙️ 声音管理 | 上传音频、声音列表、试听 |
| 🔍 智能搜索 | ElasticSearch 全文检索专辑 |
| 📻 在线收听 | 音频播放、进度记忆、收藏 |
| 💬 评论互动 | 专辑评论、点赞 |
| 🛒 购买支付 | VIP订阅、专辑购买、微信支付 |
| 📺 直播功能 | 直播推流、在线观看 |
| 📊 排行榜 | 热门专辑、新书上架 |
| ⏰ 任务调度 | XXL-JOB 定时任务 |

## 🚀 快速开始

### 环境要求

- JDK 17+ / Maven 3.6+
- MySQL 8.0 / MongoDB / Redis
- ElasticSearch / RabbitMQ / Kafka
- Nacos / Canal / MinIO
- XXL-JOB / 腾讯云 VOD

### 启动后端

```bash
cd 代码/tingshu-parent

# 1. 启动 Nacos
# 2. 修改各 service 中 application.yml 配置
# 3. 依次启动服务

cd service/service-account && mvn spring-boot:run
cd service/service-user && mvn spring-boot:run
cd service/service-album && mvn spring-boot:run
# ... 其他服务
```

### 启动前端

```bash
cd 代码/mp-weixin/mp-weixin

# 使用 HBuilderX 打开项目
# 运行 → 微信小程序
```

## 🔑 配置说明

需要配置以下服务密钥（在各服务的 `application.yml` 中）：

```yaml
# 微信小程序
wx:
  appId: 你的AppID
  appSecret: 你的AppSecret

# 腾讯云 VOD
vod:
  secretId: 你的SecretId
  secretKey: 你的SecretKey

# 微信支付
wxpay:
  merchant-id: 你的商户号
  private-key-path: /path/to/apiclient_key.pem
```
