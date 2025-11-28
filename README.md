# scan-pdf 项目说明

## 项目概述

本项目是一个基于Spring Boot的PDF扫描和数据提取系统，主要用于从PDF文件中提取结构化数据并存储到PostgreSQL数据库中。系统能够自动识别PDF中的表格数据，提取关键信息，并进行数据清洗和持久化。

## 技术栈

- **后端框架**：Spring Boot
- **ORM框架**：MyBatis-Plus
- **数据库**：PostgreSQL
- **PDF解析**：Apache PDFBox
- **表格提取**：Tabula
- **数据处理**：Gson
- **日志框架**：Logback
- **构建工具**：Maven

## 功能特点

- 自动扫描指定目录下的PDF文件
- 识别并解析PDF中的表格数据
- 数据清洗和格式化处理
- 批量插入数据到数据库
- 支持自定义字段映射配置

## 项目结构

```
src/main/java/org/example/
├── Main.java                # 应用程序入口
├── mapper/                  # MyBatis映射器
│   ├── WaterIntakingPermissionMapper.java
│   └── WaterIntakingWellMapper.java
├── model/                   # 数据模型
│   ├── WaterIntakingPermissionPO.java
│   └── WaterIntakingWellPO.java
├── utils/                   # 工具类
│   ├── PDFTabulaUtil.java   # PDF表格提取工具
│   ├── PDFUtil.java         # PDF处理工具
│   └── CodeOptimizer.java   # 代码优化和字段映射工具
└── constant/                # 常量定义
    └── TypeEnum.java
```

## 核心功能

### 1. PDF文件扫描与解析

系统通过`Main`类中的`inserts`方法扫描指定目录下的所有PDF文件，并使用`PDFTabulaUtil`类对每个文件进行解析。

### 2. 数据提取与清洗

使用`CodeOptimizer`类中定义的字段映射规则，将PDF中的文本内容映射到对应的Java对象属性中。系统会自动处理文本清洗、格式转换等操作，确保数据的准确性和一致性。

### 3. 数据持久化

解析完成的数据通过MyBatis-Plus批量插入到PostgreSQL数据库中，分别存储在`water_intaking_permission`和`water_intaking_well`两个表中。

## 配置说明

项目的主要配置位于`application.properties`文件中：

```properties
server.port=8080
spring.application.name=pdf-service

spring.datasource.url=jdbc:postgresql://{IP}:5432/{数据库名称}
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver
```

## 使用方法

1. 修改`application.properties`文件中的数据库连接信息
2. 在`Main`类的`inserts`方法中修改需要扫描的PDF文件路径
3. 运行`Main`类的`main`方法启动应用程序
4. 系统会自动扫描指定目录下的PDF文件，提取数据并保存到数据库

## 扩展与定制

- 可以在`CodeOptimizer`类中修改或添加字段映射规则，以支持更多类型的PDF文件
- 可以扩展数据模型，增加更多的数据字段
- 可以添加新的PDF解析策略，提高对不同格式PDF文件的兼容性

## 注意事项

- 系统目前主要针对特定格式的xxxPDF文件进行优化
- 对于非标准格式的PDF文件，可能需要调整字段映射规则
- 请确保有足够的系统资源处理大量PDF文件的解析任务# scan-pdf
# scan-pdf
# scan-pdf
