# wxcloudrun-springboot
[![GitHub license](https://img.shields.io/github/license/WeixinCloud/wxcloudrun-express)](https://github.com/WeixinCloud/wxcloudrun-express)
![GitHub package.json dependency version (prod)](https://img.shields.io/badge/maven-3.9-green)
![GitHub package.json dependency version (prod)](https://img.shields.io/badge/jdk-21-green)

微信云托管 Java Springboot 框架模版，实现简单的计数器读写接口，使用云托管 MySQL 读写、记录计数值。

![](https://qcloudimg.tencent-cloud.cn/raw/be22992d297d1b9a1a5365e606276781.png)


## 快速开始
前往 [微信云托管快速开始页面](https://developers.weixin.qq.com/miniprogram/dev/wxcloudrun/src/basic/guide.html)，选择相应语言的模板，根据引导完成部署。

## 本地调试
下载代码在本地调试，请参考[微信云托管本地调试指南](https://developers.weixin.qq.com/miniprogram/dev/wxcloudrun/src/guide/debug/)。

后端使用 Spring profile 区分数据库连接：本地启动时设置 `SPRING_PROFILES_ACTIVE=test`，连接 `localhost:3306/springboot_demo`，并从 `MYSQL_USERNAME`、`MYSQL_PASSWORD` 读取本地 MySQL 凭据；云端服务设置 `SPRING_PROFILES_ACTIVE=prod`，继续使用云托管注入的 `MYSQL_ADDRESS`、`MYSQL_DATABASE`、`MYSQL_USERNAME` 和 `MYSQL_PASSWORD`。本地后端监听 8080 端口。不要把数据库凭据提交到仓库。

小程序开发版会自动请求 `http://127.0.0.1:8080`；体验版和正式版使用云托管服务。开发者工具需关闭合法域名校验。本地测试的食谱和菜单使用固定测试用户；封面图片仍上传到当前生产云环境。

```sh
SPRING_PROFILES_ACTIVE=test MYSQL_USERNAME=你的本地账号 MYSQL_PASSWORD=你的本地密码 mvn spring-boot:run
```

## 实时开发
代码变动时，不需要重新构建和启动容器，即可查看变动后的效果。请参考[微信云托管实时开发指南](https://developers.weixin.qq.com/miniprogram/dev/wxcloudrun/src/guide/debug/dev.html)

## Dockerfile最佳实践
请参考[如何提高项目构建效率](https://developers.weixin.qq.com/miniprogram/dev/wxcloudrun/src/scene/build/speed.html)

## 目录结构说明
~~~
.
├── Dockerfile                      Dockerfile 文件
├── LICENSE                         LICENSE 文件
├── README.md                       README 文件
├── container.config.json           模板部署「服务设置」初始化配置（二开请忽略）
├── mvnw                            mvnw 文件，处理mevan版本兼容问题
├── mvnw.cmd                        mvnw.cmd 文件，处理mevan版本兼容问题
├── pom.xml                         pom.xml文件
├── settings.xml                    maven 配置文件
├── springboot-cloudbaserun.iml     项目配置文件
└── src                             源码目录
    └── main                        源码主目录
        ├── java                    业务逻辑目录
        └── resources               资源文件目录
~~~


## 服务 API 文档

### `GET /api/count`

获取当前计数

#### 请求参数

无

#### 响应结果

- `code`：错误码
- `data`：当前计数值

##### 响应结果示例

```json
{
  "code": 0,
  "data": 42
}
```

#### 调用示例

```
curl https://<云托管服务域名>/api/count
```



### `POST /api/count`

更新计数，自增或者清零

#### 请求参数

- `action`：`string` 类型，枚举值
  - 等于 `"inc"` 时，表示计数加一
  - 等于 `"clear"` 时，表示计数重置（清零）

##### 请求参数示例

```
{
  "action": "inc"
}
```

#### 响应结果

- `code`：错误码
- `data`：当前计数值

##### 响应结果示例

```json
{
  "code": 0,
  "data": 42
}
```

#### 调用示例

```
curl -X POST -H 'content-type: application/json' -d '{"action": "inc"}' https://<云托管服务域名>/api/count
```

## 每日菜单 API

体验版和正式版通过微信小程序 `wx.cloud.callContainer` 调用每日菜单业务接口；开发版使用 `wx.request` 访问本地后端。生产环境的数据归属依据是云托管注入的 `X-WX-OPENID`，客户端不得在请求体中传入用户身份。

小程序连接参数位于 `miniprogram/config/cloud.ts`。微信云托管控制台需确认服务名和环境 ID，并在仅由该小程序访问时关闭公网访问；云存储需在关联环境中启用，封面文件权限设为仅上传者可读写。不要将封面设为公共读。

### 食谱

- `GET /api/recipes?keyword=&category=&status=active&page=1&pageSize=20`：分页查询；`status` 可为 `active` 或 `archived`。
- `GET /api/recipes/{id}`：读取本人食谱。
- `POST /api/recipes`：创建食谱，字段为 `name`、`category`、`prepMinutes`、`ingredients`、`steps`、`description`、`tags`、`coverFileId`。
- `PUT /api/recipes/{id}`：更新本人食谱，带当前 `revision`。
- `PATCH /api/recipes/{id}/status`：归档或恢复，body 为 `{ "status": "archived", "revision": 1 }`。

### 菜单

- `GET /api/menus/{yyyy-MM-dd}/{lunch|dinner}`：读取某日某餐；未保存时 `data` 为 `null`。
- `PUT /api/menus/{yyyy-MM-dd}/{lunch|dinner}`：保存或更新菜单，body 为 `{ "recipeIds": [1, 2], "expectedRevision": 1 }`。首次创建不传 `expectedRevision`，更新必须传当前版本。
- `GET /api/menus?limit=10`：读取最近保存菜单。

成功响应为 `{ "code": 0, "errorMsg": "", "data": ... }`。错误响应使用相同字段，并返回匹配的 HTTP 状态和非零 `code`；并发冲突为 `409`。

### 数据库迁移

部署前由维护者手动执行 `src/main/resources/db/migration/V2__daily_menu.sql`。脚本仅创建新业务表，不删除或改写 `Counters`。该项目未配置自动迁移器，应用启动不会自动执行此脚本。

## 使用注意
如果不是通过微信云托管控制台部署模板代码，而是自行复制/下载模板代码后，手动新建一个服务并部署，需要在「服务设置」中补全以下环境变量，才可正常使用，否则会引发无法连接数据库，进而导致部署失败。
- MYSQL_ADDRESS
- MYSQL_PASSWORD
- MYSQL_USERNAME
以上三个变量的值请按实际情况填写。如果使用云托管内MySQL，可以在控制台MySQL页面获取相关信息。


## License

[MIT](./LICENSE)
