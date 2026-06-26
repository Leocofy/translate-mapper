# Translator - 声明式对象映射框架

一个轻量级的声明式对象映射框架，通过注解方式定义字段映射关系，自动生成映射实现，简化 DTO 转换逻辑。

## 特性

- **声明式映射**：通过注解定义字段映射，无需编写繁琐的转换代码
- **双模式 Resolver**：支持字段级和对象级两种解析器模式
- **默认值支持**：映射结果为 null 时可自动填充默认值
- **Spring Boot 集成**：自动扫描并注册 Mapper 接口
- **依赖注入支持**：Resolver 可作为 Spring Bean 注入，支持依赖注入

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.felix</groupId>
    <artifactId>translate-autoconfigure</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

### 2. 启用映射器

```java
@SpringBootApplication
@EnableTranslateMapper(basePackageClasses = {UserMapper.class})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### 3. 定义 Mapper 接口

```java
@TranslateMapper
public interface UserMapper {
    UserTargetDto toTarget(UserSourceDto source);
}
```

### 4. 定义目标 DTO（带字段映射注解）

```java
@Data
public class UserTargetDto {
    
    @FieldMapping(resolverClass = FullNameResolver.class, defaultValue = "匿名")
    private String fullName;
    
    @FieldMapping(resolverClass = AgeGroupResolver.class, sourceField = "age", defaultValue = "UNKNOWN")
    private String ageGroup;
    
    @FieldMapping(sourceField = "province", defaultValue = "未知地区")
    private String regionLabel;
}
```

## 核心注解

### @TranslateMapper

标记接口为映射器，用于自动扫描和识别。

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| targetClass | Class<?> | Void.class | 目标类，缺省时从方法返回类型推断 |
| sourceClass | Class<?> | Void.class | 源类，缺省时从方法第一个参数类型推断 |

### @FieldMapping

定义字段级映射规则，可标注在目标字段或 Mapper 方法上。

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| targetField | String | "" | 目标字段名，标注在字段上时自动使用字段名 |
| sourceField | String | "" | 源字段名，缺省时自动使用 targetField 值 |
| resolverClass | Class<?> | Void.class | 自定义解析器类，需实现 MappingResolver 或 Function |
| resolverBeanName | String | "" | Spring Bean 名称，与 resolverClass 二选一 |
| defaultValue | String | "" | 映射结果为 null 时的默认值 |

### @EnableTranslateMapper

启用自动配置，扫描并注册 Mapper 接口。

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| basePackages | String[] | {} | 扫描的基础包名 |
| basePackageClasses | Class<?>[] | {} | 扫描的基础类（使用其所在包） |

## MappingResolver 双模式

### 字段级 Resolver（可复用）

当指定 `sourceField` 时，Resolver 接收的是**单个字段值**，可在不同 DTO 间复用：

```java
@Component
public class MaskedPhoneResolver implements MappingResolver<String, String> {
    @Override
    public String resolve(String source) {
        if (source == null || source.length() < 7) return source;
        return source.substring(0, 3) + "****" + source.substring(source.length() - 4);
    }
}
```

使用方式：
```java
@FieldMapping(resolverClass = MaskedPhoneResolver.class, sourceField = "phone")
private String maskedPhone;
```

### 对象级 Resolver（多字段逻辑）

当不指定 `sourceField` 时，Resolver 接收的是**完整源对象**，适用于需要多个字段组合的场景：

```java
@Component
public class FullNameResolver implements MappingResolver<UserSourceDto, String> {
    @Override
    public String resolve(UserSourceDto source) {
        String firstName = source.getFirstName() == null ? "" : source.getFirstName().trim();
        String lastName = source.getLastName() == null ? "" : source.getLastName().trim();
        return firstName + " " + lastName;
    }
}
```

使用方式：
```java
@FieldMapping(resolverClass = FullNameResolver.class)
private String fullName;
```

## 映射规则

### 自动字段映射

当目标字段与源字段同名时，无需额外配置，框架自动映射：

```java
// 自动映射 UserSourceDto.age -> UserTargetDto.age
private Integer age;
```

### 字段名映射

通过 `sourceField` 指定不同的源字段名：

```java
@FieldMapping(sourceField = "deviceId")
private String deviceCode;
```

### 自定义解析器

通过 `resolverClass` 或 `resolverBeanName` 指定自定义解析器：

```java
@FieldMapping(resolverClass = GenderTextResolver.class, sourceField = "genderCode")
private String genderText;
```

### 默认值

当映射结果为 null 时，使用 `defaultValue` 指定的默认值：

```java
@FieldMapping(resolverClass = MaskedPhoneResolver.class, sourceField = "phone", defaultValue = "********")
private String maskedPhone;
```

默认值支持自动类型转换：
- 字符串原样使用
- 数字类型自动解析
- 布尔类型自动解析
- 枚举类型自动解析

## 项目结构

```
translator/
├── translate-core/          # 核心引擎模块
│   ├── annotation/          # 注解定义
│   │   ├── TranslateMapper.java
│   │   ├── FieldMapping.java
│   │   └── FieldMappings.java
│   ├── engine/              # 映射引擎
│   │   └── MapperInvocationHandler.java
│   ├── resolver/            # 解析器接口
│   │   ├── MappingResolver.java
│   │   ├── MappingMetadata.java
│   │   └── ReflectiveResolver.java
│   ├── exception/           # 异常定义
│   └── util/                # 工具类
├── translate-autoconfigure/ # Spring Boot 自动配置模块
│   ├── EnableTranslateMapper.java
│   ├── TranslateAutoConfiguration.java
│   ├── MapperFactoryBean.java
│   ├── MapperRegistry.java
│   └── TranslateMapperRegistrarImportSelector.java
└── example/                 # 示例项目
    ├── dto/                 # 数据传输对象
    ├── mapper/              # 映射器接口
    └── resolver/            # 自定义解析器
```

## 使用示例

### 完整示例：UserMapper

**源 DTO**：
```java
@Data
public class UserSourceDto {
    private String firstName;
    private String lastName;
    private Integer age;
    private String phone;
    private String province;
    private String genderCode;
    private Boolean vip;
    private Double balance;
}
```

**目标 DTO**：
```java
@Data
public class UserTargetDto {
    @FieldMapping(resolverClass = FullNameResolver.class, defaultValue = "匿名")
    private String fullName;
    
    @FieldMapping(resolverClass = AgeGroupResolver.class, sourceField = "age", defaultValue = "UNKNOWN")
    private String ageGroup;
    
    private Integer age;
    
    @FieldMapping(resolverClass = MaskedPhoneResolver.class, sourceField = "phone", defaultValue = "********")
    private String maskedPhone;
    
    @FieldMapping(sourceField = "province", defaultValue = "未知地区")
    private String regionLabel;
    
    @FieldMapping(resolverClass = GenderTextResolver.class, sourceField = "genderCode", defaultValue = "未指定")
    private String genderText;
    
    @FieldMapping(resolverBeanName = "vipLevelResolverBean")
    private String vipLevel;
    
    @FieldMapping(resolverClass = BalanceDisplayResolver.class, sourceField = "balance", defaultValue = "¥0.00")
    private String balanceDisplay;
}
```

**Mapper 接口**：
```java
@TranslateMapper
public interface UserMapper {
    UserTargetDto toTarget(UserSourceDto source);
}
```

**使用方式**：
```java
@Autowired
private UserMapper userMapper;

public void example() {
    UserSourceDto source = UserSourceDto.builder()
            .firstName("李").lastName("明")
            .age(32).phone("13812345678")
            .province("浙江省").genderCode("M")
            .vip(true).balance(25680.50).build();
    
    UserTargetDto target = userMapper.toTarget(source);
    // target.getFullName() -> "李 明"
    // target.getAgeGroup() -> "ADULT"
    // target.getMaskedPhone() -> "138****5678"
}
```

## 与 MapStruct 对比

| 特性 | Translator | MapStruct |
|------|------------|-----------|
| 实现方式 | 运行时动态代理 | 编译时代码生成 |
| 性能 | 反射调用 | 直接方法调用 |
| 灵活性 | 高（运行时可扩展） | 中等（编译时确定） |
| 学习曲线 | 低 | 中等 |
| 依赖注入 | 原生支持 | 需要配置 componentModel |
| 默认值处理 | 原生支持 | 需要自定义方法 |

## 注意事项

1. 目标类必须拥有无参构造函数
2. Resolver 类可通过 `@Component` 注册为 Spring Bean，或通过无参构造函数实例化
3. `resolverClass` 和 `resolverBeanName` 二选一，`resolverBeanName` 优先级更高
4. 当 `sourceField` 指定时，Resolver 接收字段值；否则接收完整源对象
5. 框架会自动缓存映射元数据，提升性能

## License

MIT License
