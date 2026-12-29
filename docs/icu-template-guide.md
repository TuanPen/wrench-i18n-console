# ICU 模板编写规则

控制台「词条与译文」中，译文的 `format` 支持 `PLAIN` 与 `ICU` 两种模式：

- `PLAIN`：纯文本，按字面输出，不解析 `{...}`、`#` 等任何特殊写法；参数签名为空。
- `ICU`：按 ICU MessageFormat 子集解析并渲染，支持参数替换、数字/日期/时间格式化、复数、序数、枚举选择与嵌套。

> 只有 `format = ICU` 的译文才会解析占位符。所有语言译文必须使用一致的占位符签名（见第 4 节）。

## 1. 支持的写法

| 写法 | 含义 | 示例 |
|---|---|---|
| `{name}` | 文本参数 | `你好，{name}` → `你好，张三` |
| `{name, number}` | 按语言格式化数字 | `{n, number}` → `1,234.5` |
| `{name, number, integer}` | 整数 | `{n, number, integer}` |
| `{name, number, percent}` | 百分比 | `{p, number, percent}` → `25%`（入参 `0.25`） |
| `{name, number, currency}` | 当前语言的默认货币 | `{amount, number, currency}` → `¥12.50` / `$12.50` |
| `{name, number, #,##0.00}` | Java `DecimalFormat` 自定义格式 | `{amount, number, #,##0.00}` → `1,234.50` |
| `{name, date}` | 日期，默认 `medium` 风格 | `{d, date}` → `2026年12月22日` / `Dec 22, 2026` |
| `{name, date, short\|medium\|long\|full}` | 指定日期风格 | `{d, date, long}` |
| `{name, date, yyyy-MM-dd}` | Java `DateTimeFormatter` 自定义格式 | `{d, date, yyyy-MM-dd}` → `2026-12-22` |
| `{name, time}` / `{name, time, short\|medium\|long\|full\|<pattern>}` | 时间格式化 | `{t, time, short}` |
| `{name, plural, ...}` | 复数 | `{n, plural, =0 {暂无商品} one {# 件商品} other {# 件商品}}` |
| `{name, selectordinal, ...}` | 序数 | `{n, selectordinal, one {#st} two {#nd} few {#rd} other {#th}}` |
| `{name, select, ...}` | 枚举选择 | `{gender, select, male {他} female {她} other {TA}}` |

要点：

- 类型标记（`number`/`date`/`time`/`plural`/`select`/`selectordinal`）不区分大小写；`short/medium/long/full` 不区分大小写。
- `number`/`date`/`time` 的风格可以省略；自定义格式直接写在逗号后，风格内容中不能再出现 `{`。
- 日期/时间参数在运行时必须是 `TemporalAccessor` 或 `Date`；数字与复数参数必须是数字类型，否则渲染失败并降级（见第 5 节）。

## 2. plural / selectordinal / select 分支规则

- `plural` / `selectordinal` 的选择器（selector）只能是：
  - 精确值 `=数字`，例如 `=0`、`=1`、`=1.5`；
  - CLDR 类别关键字：`zero`、`one`、`two`、`few`、`many`、`other`；
  - 匹配顺序：先按 `=数字` 精确匹配，再按当前语言的复数规则匹配类别，最后回退到 `other`。
- `select` 的选择器是任意非空白字符串（不能含 `{`、`}`），例如 `male`、`female`、`guest`；参数值等于某个选择器就取对应分支，否则取 `other`。
- 所有 `plural` / `selectordinal` / `select` 都必须包含 `other` 分支，且同一参数内选择器不能重复。
- `plural` / `selectordinal` 分支内的 `#` 会被替换为当前复数参数按语言格式化的数值（如 `#` → `3`、`#` → `1,234`）；嵌套时 `#` 指向最近一层复数/序数参数；文本中原本想表达的 `#` 也会被替换，请避免在分支中直接写 `#` 字面量。
- 参数缺失或为 `null` 时，`plural` / `selectordinal` / `select` 渲染 `other` 分支，不会报错；参数存在但类型不符（如复数传了字符串）会触发渲染失败降级。

中文模板示例：

```text
{n, plural, one {共 # 件商品} other {共 # 件商品}}
```

- 占位符签名：`n:PLURAL`（只记录参数名 `n` 与种类 `PLURAL`，`one`/`other` 等分支不进入签名）。
- 渲染（`zh-CN`，`n=3`）：命中 `other` 分支，`#` 替换为 `3`，输出 `共 3 件商品`。
- 英文对应译文 `{n, plural, one {# item} other {# items}}` 签名为 `n:PLURAL`，校验通过。

## 3. 转义与字符约束

- 转义仅使用反斜杠：`\{` 输出 `{`，`\}` 输出 `}`，`\\` 输出 `\`。
- 单引号不是转义符，按普通字符输出；不要套用 ICU 标准里的单引号转义写法。
- 只建议使用 `\{`、`\}`、`\\` 三种转义；其他 `\x` 会直接输出字符 `x`（例如 `\n` 输出字母 `n`，不是换行）。
- 参数名必须匹配 `[A-Za-z_][A-Za-z0-9_]{0,31}`；同一模板中同名参数不能以不同类型出现（例如 `{n}` 与 `{n, number}` 冲突）。

## 4. 限制与跨语言一致性

| 约束 | 限制 |
|---|---|
| 单条译文长度 | ≤ 1000 字符（词条配置了 `maxLength` 时同时受 `maxLength` 约束） |
| 单模板参数个数 | ≤ 16 |
| `plural`/`selectordinal`/`select` 嵌套深度 | ≤ 4 层 |
| 分支要求 | 必须包含 `other`，选择器不可重复 |

参数签名（`placeholderSig`）由模板中所有参数按 `参数名:种类` 排序编码，例如 `n:PLURAL`、`price:NUMBER,title:TEXT`。

- 同一 key 的所有语言译文签名必须完全一致，否则保存时返回错误码 `4105 placeholder signature mismatch`。
- 比较只看参数名与种类，不看分支内容、分支数量或选择器名称；因此中文只写 `other`、英文写 `one` + `other` 仍视为一致。
- `PLAIN` 译文视为无参数（空签名）。同一 key 其他语言是带参数的 ICU 时，`PLAIN` 译文会因签名不一致被拦截；不含任何占位符的 ICU 模板与 `PLAIN` 空签名等价。
- ICU 模板语法错误（如缺少 `other`、括号不匹配、不支持的写法、超限等）保存时返回错误码 `4102 invalid message template`，错误信息会带上 locale 与解析位置。

## 5. 运行时渲染与降级

数据面渲染 ICU 模板时：

- 缺少必需参数（`{name}` / `{name, number}` / `{name, date}` / `{name, time}` 等非分支参数）、参数类型不符、数字/日期格式非法时，抛出渲染异常，该词条按缺失处理：返回可读文案并计入缺失词条统计（`/missing-keys` 上报），不会把 `$i18n{...}` 原始标记暴露给前端。
- `plural` / `selectordinal` / `select` 参数缺失时走 `other` 分支，不算缺失。
- 渲染结果作为最终文本输出，不再参与二次扫描或二次翻译（译文里即使包含 `$i18n{...}`、`{}` 等文本，也不会被再次解析）。

## 6. 常见错误示例

| 错误写法 | 原因 |
|---|---|
| `{n, plural, one {# item}}` | 缺少 `other` 分支 → 4102 |
| `{n, plural, one {a} one {b} other {c}}` | 选择器 `one` 重复 → 4102 |
| `{n, plural, lots {many} other {#}}` | `lots` 不是合法的复数类别 → 4102 |
| `{n, plural, =x {a} other {b}}` | `=x` 不是合法数字 → 4102 |
| `{n, number, {#}}` | 风格中不能嵌套 `{` → 4102 |
| `{n}` 与 `{n, number}` 混用 | 同名参数种类冲突 → 4102 |
| 中文用 `{n, plural, other {共 # 件}}`，英文用 `{n} items` | 签名 `n:PLURAL` 与 `n:TEXT` 不一致 → 4105 |
| 译文格式选 `PLAIN` 却写了 `{n, plural, ...}` | `PLAIN` 不解析占位符，页面原样显示该字符串 |
