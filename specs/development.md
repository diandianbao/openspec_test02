# AI 运营平台后端开发规范

## 1. TDD 开发流程

### 1.1 开发循环

每个 Task 的开发必须遵循 **TDD（测试驱动开发）** 模式，按照以下循环进行：

```
┌─────────────────────────────────────────────────────────────┐
│                    TDD 开发循环                              │
│                                                             │
│   1. 编写测试用例 → 2. 运行测试 (失败) → 3. 编写代码        │
│          ↑                                        ↓        │
│          │                                        │        │
│       重构代码 ←──────── 5. 运行测试 (通过) ← 4. 测试       │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 1.2 详细步骤

#### 步骤 1：编写测试用例（Red）

在实现功能代码**之前**，先编写测试用例：

```java
@Test
@DisplayName("Trace 列表查询 - 返回分页结果")
void testListTraces_returnsPaginatedResult() {
    // Given
    TraceQuery query = new TraceQuery().setPageNum(1).setPageSize(20);
    
    // When
    PageResult<TraceDTO> result = traceService.listTraces(query);
    
    // Then
    assertThat(result.getTotal()).isGreaterThan(0);
    assertThat(result.getRecords()).hasSizeLessThanOrEqualTo(20);
    assertThat(result.getPageNum()).isEqualTo(1);
}
```

**要求**：
- 测试用例命名清晰，使用 `test + 功能 + 预期行为` 格式
- 使用 `@DisplayName` 添加中文描述
- 遵循 AAA 模式（Arrange-Act-Assert）
- 每个测试用例只验证一个行为

#### 步骤 2：运行测试（失败）

```bash
mvn test -Dtest=TraceServiceTest
```

**预期**：测试应该失败（因为功能代码还未实现）

如果测试通过，说明：
- 测试用例编写有问题
- 或者功能已经存在（检查是否重复）

#### 步骤 3：编写代码（Green）

编写**最少**的代码让测试通过：

```java
@Service
public class TraceService {
    
    public PageResult<TraceDTO> listTraces(TraceQuery query) {
        // 实现功能
    }
}
```

**要求**：
- 只实现当前测试用例需要的功能
- 不要过度设计
- 保持代码简洁

#### 步骤 4：运行测试（通过）

```bash
mvn test -Dtest=TraceServiceTest
```

**预期**：所有测试通过

如果测试失败：
- 修复代码直到测试通过
- 不要修改测试用例（除非测试用例本身有误）

#### 步骤 5：重构（Refactor）

在测试保护下进行代码重构：

**重构检查项**：
- [ ] 消除重复代码
- [ ] 提取公共方法
- [ ] 优化变量命名
- [ ] 简化条件判断
- [ ] 提取常量

**重构后必须**：
```bash
mvn test -Dtest=TraceServiceTest
```
确保所有测试仍然通过

### 1.3 Task 完成标准

每个 Task 开发完毕，必须满足：

- [ ] 所有测试用例通过
- [ ] 代码覆盖率 ≥ 80%
- [ ] 无代码异味（Code Smell）
- [ ] 通过代码审查

## 2. 测试规范

### 2.1 测试框架

使用 **JUnit 5** + **AssertJ** + **Mockito**：

```xml
<dependencies>
    <!-- JUnit 5 -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.10.2</version>
        <scope>test</scope>
    </dependency>
    
    <!-- AssertJ -->
    <dependency>
        <groupId>org.assertj</groupId>
        <artifactId>assertj-core</artifactId>
        <version>3.25.3</version>
        <scope>test</scope>
    </dependency>
    
    <!-- Mockito -->
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-junit-jupiter</artifactId>
        <version>5.11.0</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### 2.2 测试分类

#### 单元测试（Unit Test）

测试单个类的方法：

```java
@ExtendWith(MockitoExtension.class)
class TraceServiceTest {
    
    @Mock
    private TraceMapper traceMapper;
    
    @InjectMocks
    private TraceService traceService;
    
    @Test
    void testGetTraceById() {
        // Given
        when(traceMapper.selectById("trace-123")).thenReturn(mockTrace);
        
        // When
        TraceDTO result = traceService.getTraceById("trace-123");
        
        // Then
        assertThat(result.getId()).isEqualTo("trace-123");
    }
}
```

#### 集成测试（Integration Test）

测试多个组件的协作：

```java
@SpringBootTest
@AutoConfigureMockMvc
class TraceControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void testListTraces_api() throws Exception {
        // When
        ResultActions result = mockMvc.perform(
            get("/api/observable/traces")
                .param("pageNum", "1")
                .param("pageSize", "20")
        );
        
        // Then
        result.andExpect(status().isOk())
              .andExpect(jsonPath("$.data.total").exists())
              .andExpect(jsonPath("$.data.records").isArray());
    }
}
```

### 2.3 测试命名规范

```java
// 格式：test + 方法名 + 场景 + 预期结果
@Test
void testListTraces_withValidQuery_returnsPaginatedResult() {}

@Test
void testGetTraceById_withNonExistentId_throwsNotFoundException() {}

@Test  
void testCreateTrace_withInvalidInput_throwsValidationException() {}
```

### 2.4 测试数据准备

使用 `@BeforeEach` 准备测试数据：

```java
class TraceServiceTest {
    
    private List<Trace> mockTraces;
    
    @BeforeEach
    void setUp() {
        mockTraces = List.of(
            createTrace("trace-1", "app-1"),
            createTrace("trace-2", "app-2")
        );
    }
    
    private Trace createTrace(String id, String appName) {
        Trace trace = new Trace();
        trace.setTraceId(id);
        trace.setAppName(appName);
        trace.setInput("test input");
        trace.setOutput("test output");
        return trace;
    }
}
```

## 3. 代码规范

### 3.1 目录结构

```
src/
├── main/
│   ├── java/com/aiplatform/observable/
│   │   ├── ObservableApplication.java
│   │   ├── config/           # 配置类
│   │   ├── controller/       # 控制器
│   │   ├── service/          # 服务层
│   │   │   ├── TraceService.java
│   │   │   └── impl/
│   │   │       └── TraceServiceImpl.java
│   │   ├── mapper/          # MyBatis Mapper
│   │   ├── entity/          # 实体类
│   │   ├── dto/             # 数据传输对象
│   │   ├── vo/              # 视图对象
│   │   ├── exception/       # 异常类
│   │   └── common/          # 公共类
│   └── resources/
│       ├── application.yml
│       └── mapper/          # MyBatis XML
└── test/
    └── java/com/aiplatform/observable/
        ├── controller/       # 控制器测试
        ├── service/          # 服务层测试
        └── integration/      # 集成测试
```

### 3.2 分层规范

#### Controller 层

```java
@RestController
@RequestMapping("/api/observable/traces")
@Tag(name = "Trace 管理", description = "Trace 相关接口")
public class TraceController {
    
    private final TraceService traceService;
    
    // 只负责参数校验和响应封装
    @GetMapping
    public Result<PageResult<TraceDTO>> listTraces(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize) {
        
        TraceQuery query = new TraceQuery(pageNum, pageSize);
        PageResult<TraceDTO> result = traceService.listTraces(query);
        return Result.success(result);
    }
}
```

#### Service 层

```java
@Service
public class TraceServiceImpl implements TraceService {
    
    private final TraceMapper traceMapper;
    
    @Override
    public PageResult<TraceDTO> listTraces(TraceQuery query) {
        // 业务逻辑
        Page<Trace> page = traceMapper.selectPage(
            new Page<>(query.getPageNum(), query.getPageSize()),
            query.getWrapper()
        );
        
        List<TraceDTO> dtos = page.getRecords().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        return new PageResult<>(dtos, page.getTotal(), page.getCurrent(), page.getSize());
    }
}
```

#### Mapper 层

```java
@Mapper
public interface TraceMapper extends BaseMapper<Trace> {
    
    @Select("SELECT * FROM trace WHERE trace_id = #{traceId}")
    Trace selectByTraceId(String traceId);
}
```

### 3.3 异常处理

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(NotFoundException.class)
    public Result<Void> handleNotFoundException(NotFoundException e) {
        return Result.error(404, e.getMessage());
    }
    
    @ExceptionHandler(ValidationException.class)
    public Result<Void> handleValidationException(ValidationException e) {
        return Result.error(400, e.getMessage());
    }
    
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error("系统异常，请稍后重试");
    }
}
```

## 4. Git 提交规范

### 4.1 提交格式

```
<type>(<scope>): <subject>

<body>

<footer>
```

### 4.2 Type 类型

- `feat`: 新功能
- `fix`: 修复 bug
- `test`: 添加测试
- `refactor`: 重构
- `docs`: 文档更新
- `chore`: 构建/工具变动

### 4.3 提交示例

```
feat(trace): 实现 Trace 列表查询功能

- 添加 listTraces 方法
- 支持分页和排序
- 添加单元测试

Closes #123

---

test(trace): 添加 TraceService 单元测试

- 测试正常查询场景
- 测试空结果场景
- 测试异常场景
```

## 5. 代码审查清单

### 5.1 测试相关

- [ ] 每个公共方法都有对应的测试用例
- [ ] 测试用例覆盖正常和异常场景
- [ ] 测试用例独立，不依赖执行顺序
- [ ] 测试数据不依赖外部环境

### 5.2 代码质量

- [ ] 方法长度 ≤ 50 行
- [ ] 类长度 ≤ 500 行
- [ ] 圈复杂度 ≤ 10
- [ ] 无重复代码
- [ ] 变量命名清晰

### 5.3 性能

- [ ] 无 N+1 查询问题
- [ ] 大数据量查询使用分页
- [ ] 合理使用缓存

## 6. 开发环境要求

### 6.1 工具

- JDK 21+
- Maven 3.9+
- IDEA 2024.1+

### 6.2 插件

- Lombok
- CheckStyle-IDEA
- SonarLint

### 6.3 命令

```bash
# 运行所有测试
mvn test

# 运行单个测试类
mvn test -Dtest=TraceServiceTest

# 运行并生成覆盖率报告
mvn test jacoco:report

# 代码检查
mvn checkstyle:check

# 打包
mvn clean package -DskipTests
```
