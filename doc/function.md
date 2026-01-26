# 校园宿舍管理系统 - 系统需求文档

## 一、系统概述

### 1.1 项目背景
校园宿舍管理系统是一个面向高校的信息化管理平台，旨在实现宿舍楼、房间、学生入住、报修申请和宿舍评分等功能的数字化管理，提高宿舍管理效率，为学生提供便捷的宿舍服务。

### 1.2 系统目标
- 实现宿舍楼和房间的信息化管理
- 简化学生入住和退宿流程
- 提供便捷的报修申请和处理机制
- 建立宿舍评分体系，促进宿舍卫生和秩序管理

### 1.3 用户角色
| 角色 | 角色值 | 权限说明 |
|------|--------|----------|
| 学生 | 1 | 查看个人入住信息、提交报修申请、查看宿舍评分 |
| 宿管员 | 2 | 管理所辖宿舍楼、处理报修申请、进行宿舍评分 |
| 管理员 | 3 | 系统全部功能权限，包括用户管理、宿舍楼管理等 |

---

## 二、功能模块详细设计

### 2.1 用户管理模块（已有模板）

#### 2.1.1 功能描述
系统用户的基础管理功能，包括注册、登录、用户信息管理。

#### 2.1.2 数据表设计
**表名：user（用户表）**

| 字段名 | 类型 | 说明 |
|--------|------|------|
| user_id | bigint | 用户ID，主键自增 |
| username | varchar(50) | 用户名，唯一 |
| password | varchar(255) | 密码（加密存储） |
| real_name | varchar(50) | 真实姓名 |
| student_no | varchar(30) | 学号 |
| phone | varchar(20) | 手机号 |
| email | varchar(100) | 邮箱 |
| gender | int | 性别：1-男，2-女 |
| role | int | 角色：1-学生，2-宿管员，3-管理员 |
| avatar | varchar(255) | 头像URL |
| status | int | 状态：1-正常，0-禁用 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |
| deleted | int | 逻辑删除：0-未删除，1-已删除 |

#### 2.1.3 接口列表
| 接口路径 | 方法 | 说明 |
|----------|------|------|
| /api/auth/register | POST | 用户注册 |
| /api/auth/login | POST | 用户登录 |
| /api/auth/info | GET | 获取当前用户信息 |
| /api/admin/user/page | GET | 分页查询用户 |
| /api/admin/user/add | POST | 新增用户 |
| /api/admin/user/update | POST | 更新用户 |
| /api/admin/user/delete | GET | 删除用户 |

---

### 2.2 宿舍楼管理模块

#### 2.2.1 功能描述
- 宿舍楼基本信息的增删改查
- 宿舍楼列表展示和搜索
- 为宿舍楼分配宿管员
- 查看宿舍楼下的所有房间

#### 2.2.2 数据表设计
**表名：building（宿舍楼表）**

| 字段名 | 类型 | 说明 |
|--------|------|------|
| building_id | bigint | 宿舍楼ID，主键自增 |
| building_name | varchar(50) | 宿舍楼名称（如：1号楼、A栋） |
| building_code | varchar(20) | 宿舍楼编码，唯一 |
| total_floors | int | 总楼层数 |
| total_rooms | int | 总房间数 |
| gender_type | int | 性别类型：1-男生宿舍，2-女生宿舍，3-混合 |
| manager_id | bigint | 宿管员ID，关联user表 |
| address | varchar(200) | 宿舍楼地址/位置描述 |
| description | varchar(500) | 备注说明 |
| status | int | 状态：1-正常使用，0-停用 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |
| deleted | int | 逻辑删除：0-未删除，1-已删除 |

#### 2.2.3 业务规则
1. 宿舍楼编码必须唯一
2. 删除宿舍楼前需要确保楼内无学生入住
3. 每栋宿舍楼可以分配一名或多名宿管员
4. 总房间数应与实际房间记录数一致

#### 2.2.4 接口列表
| 接口路径 | 方法 | 说明 |
|----------|------|------|
| /api/admin/building/page | GET | 分页查询宿舍楼 |
| /api/admin/building/list | GET | 获取全部宿舍楼列表（用于下拉选择） |
| /api/admin/building/add | POST | 新增宿舍楼 |
| /api/admin/building/update | POST | 更新宿舍楼 |
| /api/admin/building/delete | GET | 删除宿舍楼 |
| /api/admin/building/detail | GET | 获取宿舍楼详情 |

---

### 2.3 房间管理模块

#### 2.3.1 功能描述
- 房间基本信息的增删改查
- 按宿舍楼、楼层筛选房间
- 查看房间入住情况
- 设置房间床位数和状态

#### 2.3.2 数据表设计
**表名：room（房间表）**

| 字段名 | 类型 | 说明 |
|--------|------|------|
| room_id | bigint | 房间ID，主键自增 |
| building_id | bigint | 所属宿舍楼ID |
| room_code | varchar(20) | 房间编号（如：101、A-101） |
| floor | int | 所在楼层 |
| bed_count | int | 床位数（如：4人间、6人间） |
| current_count | int | 当前入住人数 |
| room_type | int | 房间类型：1-普通宿舍，2-研究生宿舍，3-留学生宿舍 |
| has_bathroom | int | 是否有独立卫生间：1-有，0-无 |
| has_air_conditioner | int | 是否有空调：1-有，0-无 |
| price | decimal(10,2) | 住宿费用（每学年） |
| status | int | 状态：1-可入住，2-已满，3-维修中，0-停用 |
| description | varchar(500) | 备注说明 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |
| deleted | int | 逻辑删除：0-未删除，1-已删除 |

#### 2.3.3 业务规则
1. 房间编号在同一宿舍楼内唯一
2. 楼层数不能超过宿舍楼的总楼层数
3. 当前入住人数不能超过床位数
4. 当current_count = bed_count时，状态自动变为"已满"
5. 删除房间前需要确保房间内无学生入住

#### 2.3.4 接口列表
| 接口路径 | 方法 | 说明 |
|----------|------|------|
| /api/admin/room/page | GET | 分页查询房间 |
| /api/admin/room/list | GET | 获取房间列表（按宿舍楼筛选） |
| /api/admin/room/add | POST | 新增房间 |
| /api/admin/room/update | POST | 更新房间 |
| /api/admin/room/delete | GET | 删除房间 |
| /api/admin/room/detail | GET | 获取房间详情（含入住学生列表） |
| /api/admin/room/available | GET | 获取可入住房间列表 |

---

### 2.4 学生入住管理模块

#### 2.4.1 功能描述
- 学生入住登记
- 学生退宿处理
- 学生换宿申请和处理
- 入住记录查询

#### 2.4.2 数据表设计
**表名：check_in（入住记录表）**

| 字段名 | 类型 | 说明 |
|--------|------|------|
| check_in_id | bigint | 入住记录ID，主键自增 |
| user_id | bigint | 学生ID，关联user表 |
| building_id | bigint | 宿舍楼ID |
| room_id | bigint | 房间ID |
| bed_number | int | 床位号 |
| check_in_date | date | 入住日期 |
| expected_checkout_date | date | 预计退宿日期 |
| actual_checkout_date | date | 实际退宿日期 |
| status | int | 状态：1-在住，2-已退宿，3-换宿中 |
| academic_year | varchar(20) | 学年（如：2025-2026） |
| semester | int | 学期：1-第一学期，2-第二学期 |
| remark | varchar(500) | 备注 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |
| deleted | int | 逻辑删除：0-未删除，1-已删除 |

**表名：room_change（换宿申请表）**

| 字段名 | 类型 | 说明 |
|--------|------|------|
| change_id | bigint | 换宿申请ID，主键自增 |
| user_id | bigint | 申请学生ID |
| old_room_id | bigint | 原房间ID |
| new_room_id | bigint | 目标房间ID |
| reason | varchar(500) | 换宿原因 |
| status | int | 状态：0-待审核，1-已通过，2-已拒绝，3-已完成 |
| reviewer_id | bigint | 审核人ID |
| review_time | datetime | 审核时间 |
| review_remark | varchar(500) | 审核意见 |
| create_time | datetime | 申请时间 |
| update_time | datetime | 更新时间 |
| deleted | int | 逻辑删除：0-未删除，1-已删除 |

#### 2.4.3 业务规则
1. 一个学生同一时间只能有一条"在住"状态的入住记录
2. 入住时需要检查房间是否有空余床位
3. 退宿时需要更新房间的当前入住人数
4. 换宿申请需要审核通过后才能执行
5. 换宿时需要确保目标房间有空余床位
6. 床位号在同一房间内唯一

#### 2.4.4 接口列表
| 接口路径 | 方法 | 说明 |
|----------|------|------|
| /api/admin/checkin/page | GET | 分页查询入住记录 |
| /api/admin/checkin/add | POST | 学生入住登记 |
| /api/admin/checkin/checkout | POST | 学生退宿 |
| /api/admin/checkin/detail | GET | 获取入住详情 |
| /api/admin/checkin/my | GET | 获取当前学生的入住信息 |
| /api/admin/roomchange/page | GET | 分页查询换宿申请 |
| /api/admin/roomchange/apply | POST | 提交换宿申请 |
| /api/admin/roomchange/review | POST | 审核换宿申请 |
| /api/admin/roomchange/my | GET | 获取我的换宿申请 |

---

### 2.5 报修申请模块

#### 2.5.1 功能描述
- 学生提交报修申请
- 宿管员查看和处理报修申请
- 报修进度跟踪
- 报修记录统计

#### 2.5.2 数据表设计
**表名：repair（报修申请表）**

| 字段名 | 类型 | 说明 |
|--------|------|------|
| repair_id | bigint | 报修ID，主键自增 |
| user_id | bigint | 申请人ID（学生） |
| building_id | bigint | 宿舍楼ID |
| room_id | bigint | 房间ID |
| repair_type | int | 报修类型：1-水电，2-门窗，3-家具，4-网络，5-其他 |
| title | varchar(100) | 报修标题 |
| description | varchar(1000) | 问题描述 |
| images | varchar(1000) | 图片URL（多个用逗号分隔） |
| urgency | int | 紧急程度：1-一般，2-紧急，3-非常紧急 |
| status | int | 状态：0-待处理，1-处理中，2-已完成，3-已取消 |
| handler_id | bigint | 处理人ID |
| handle_time | datetime | 开始处理时间 |
| complete_time | datetime | 完成时间 |
| handle_result | varchar(500) | 处理结果说明 |
| rating | int | 满意度评分：1-5星 |
| rating_comment | varchar(500) | 评价内容 |
| create_time | datetime | 申请时间 |
| update_time | datetime | 更新时间 |
| deleted | int | 逻辑删除：0-未删除，1-已删除 |

#### 2.5.3 业务规则
1. 学生只能为自己入住的房间提交报修
2. 报修申请可以上传多张图片（最多5张）
3. 只有"待处理"状态的报修可以取消
4. 完成报修后，学生可以进行满意度评价
5. 宿管员只能处理所管辖宿舍楼的报修申请

#### 2.5.4 接口列表
| 接口路径 | 方法 | 说明 |
|----------|------|------|
| /api/admin/repair/page | GET | 分页查询报修记录 |
| /api/admin/repair/add | POST | 提交报修申请 |
| /api/admin/repair/update | POST | 更新报修信息 |
| /api/admin/repair/handle | POST | 处理报修申请 |
| /api/admin/repair/complete | POST | 完成报修 |
| /api/admin/repair/cancel | GET | 取消报修申请 |
| /api/admin/repair/detail | GET | 获取报修详情 |
| /api/admin/repair/my | GET | 获取我的报修申请 |
| /api/admin/repair/rate | POST | 评价报修服务 |
| /api/admin/repair/stats | GET | 报修统计数据 |

---

### 2.6 宿舍评分模块

#### 2.6.1 功能描述
- 宿管员对宿舍进行卫生、安全等方面的评分
- 学生查看本宿舍的评分记录
- 评分排行榜展示
- 评分统计分析

#### 2.6.2 数据表设计
**表名：room_score（宿舍评分表）**

| 字段名 | 类型 | 说明 |
|--------|------|------|
| score_id | bigint | 评分ID，主键自增 |
| building_id | bigint | 宿舍楼ID |
| room_id | bigint | 房间ID |
| check_date | date | 检查日期 |
| hygiene_score | int | 卫生评分（0-100） |
| safety_score | int | 安全评分（0-100） |
| discipline_score | int | 纪律评分（0-100） |
| total_score | int | 总分（计算得出） |
| grade | varchar(10) | 等级：A/B/C/D |
| checker_id | bigint | 检查人ID（宿管员） |
| images | varchar(1000) | 检查图片 |
| comment | varchar(500) | 评语/问题说明 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |
| deleted | int | 逻辑删除：0-未删除，1-已删除 |

#### 2.6.3 业务规则
1. 每个房间每天最多一条评分记录
2. 总分 = (卫生评分 + 安全评分 + 纪律评分) / 3
3. 等级划分：A(90-100)、B(80-89)、C(60-79)、D(0-59)
4. 只有宿管员和管理员可以进行评分
5. 评分记录一旦创建，只能修改当天的记录

#### 2.6.4 接口列表
| 接口路径 | 方法 | 说明 |
|----------|------|------|
| /api/admin/score/page | GET | 分页查询评分记录 |
| /api/admin/score/add | POST | 新增评分 |
| /api/admin/score/update | POST | 更新评分 |
| /api/admin/score/detail | GET | 获取评分详情 |
| /api/admin/score/room | GET | 获取房间的评分历史 |
| /api/admin/score/ranking | GET | 获取评分排行榜 |
| /api/admin/score/stats | GET | 评分统计数据 |
| /api/admin/score/my | GET | 获取我所在房间的评分 |

---

## 三、数据库设计总览

### 3.1 ER关系图

```
┌─────────────┐      ┌─────────────┐      ┌─────────────┐
│    user     │      │  building   │      │    room     │
│  (用户表)    │◄────│ (宿舍楼表)   │─────►│  (房间表)    │
└─────────────┘      └─────────────┘      └─────────────┘
       │                    │                    │
       │                    │                    │
       ▼                    ▼                    ▼
┌─────────────┐      ┌─────────────┐      ┌─────────────┐
│  check_in   │      │   repair    │      │ room_score  │
│ (入住记录表) │      │ (报修申请表) │      │(宿舍评分表) │
└─────────────┘      └─────────────┘      └─────────────┘
       │
       ▼
┌─────────────┐
│ room_change │
│(换宿申请表)  │
└─────────────┘
```

### 3.2 表关系说明
| 主表 | 从表 | 关系 | 说明 |
|------|------|------|------|
| user | building | 1:N | 一个宿管员管理多栋楼 |
| building | room | 1:N | 一栋楼包含多个房间 |
| user | check_in | 1:N | 一个学生多条入住记录 |
| room | check_in | 1:N | 一个房间多条入住记录 |
| user | repair | 1:N | 一个学生多条报修记录 |
| room | repair | 1:N | 一个房间多条报修记录 |
| room | room_score | 1:N | 一个房间多条评分记录 |
| user | room_change | 1:N | 一个学生多条换宿申请 |

---

## 四、前端页面规划

### 4.1 页面结构

```
├── 登录页 /login
├── 注册页 /register
├── 首页 /dashboard
│
├── 宿舍楼管理 /building
│   ├── 宿舍楼列表 /building/list
│   └── 宿舍楼详情 /building/detail/:id
│
├── 房间管理 /room
│   ├── 房间列表 /room/list
│   └── 房间详情 /room/detail/:id
│
├── 入住管理 /checkin
│   ├── 入住记录 /checkin/list
│   ├── 入住登记 /checkin/add
│   └── 换宿申请 /checkin/change
│
├── 报修管理 /repair
│   ├── 报修列表 /repair/list
│   ├── 提交报修 /repair/add
│   └── 我的报修 /repair/my
│
├── 宿舍评分 /score
│   ├── 评分记录 /score/list
│   ├── 新增评分 /score/add
│   └── 评分排行 /score/ranking
│
└── 用户管理 /user （管理员专属）
    └── 用户列表 /user/list
```

### 4.2 权限控制
| 页面/功能 | 学生 | 宿管员 | 管理员 |
|-----------|------|--------|--------|
| 首页 | ✓ | ✓ | ✓ |
| 宿舍楼管理 | 查看 | 查看 | 全部 |
| 房间管理 | 查看 | 查看 | 全部 |
| 入住登记 | × | ✓ | ✓ |
| 我的入住信息 | ✓ | × | × |
| 换宿申请 | ✓ | 审核 | 审核 |
| 提交报修 | ✓ | ✓ | ✓ |
| 处理报修 | × | ✓ | ✓ |
| 宿舍评分 | 查看 | 全部 | 全部 |
| 用户管理 | × | × | ✓ |

---

## 五、非功能性需求

### 5.1 性能需求
- 页面响应时间 < 2秒
- 支持100+并发用户
- 数据库查询优化，添加必要索引

### 5.2 安全需求
- 用户密码加密存储
- JWT令牌认证
- 接口权限控制
- 防SQL注入和XSS攻击

### 5.3 兼容性需求
- 支持Chrome、Firefox、Edge等主流浏览器
- 响应式设计，支持PC端访问

---

## 六、开发计划建议

### 第一阶段：基础框架
1. 数据库表创建
2. 实体类和Mapper生成
3. 基础Service和Controller搭建

### 第二阶段：核心功能
1. 宿舍楼管理（CRUD）
2. 房间管理（CRUD）
3. 学生入住管理


### 第三阶段：业务功能
1. 报修申请功能
2. 宿舍评分功能
3. 换宿申请功能

### 第四阶段：完善优化
1. 前端页面开发
2. 权限控制
3. 数据统计
4. 系统测试
