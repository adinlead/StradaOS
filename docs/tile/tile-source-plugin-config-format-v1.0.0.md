# 瓦片源插件配置格式规范 v1.0.0

> 面向开发者的地图瓦片源插件配置规范。本文是**带说明的规范文档**（供开发参考）；
> 实际导入运行的配置文件必须是**严格 JSON**（UTF-8、无注释、无尾逗号），文件名后缀为 `.json`。
>
> English version: [English](#english)（英文翻译见文末）

---

## 1. 目的与范围

- 让地图瓦片源以**配置文件导入**，而非硬编码在程序中。
- **开发者**通过编辑配置条目（尤其是瓦片 URL）来新增/调整源；**使用者**只需选中源并按提示填写参数。
- 注记层、渲染差异等由**开发者**用不同的 URL 条目表达，不暴露给使用者处理。
- 本规范 v1.0.0 只描述「URL 模板 + 填写参数」。

### 范围边界（重要）
- **坐标系纠偏方案由 APP 的「瓦片坐标系」设置负责**（WGS84 / GCJ02 / 腾讯 TMS / BD09）。插件可用可选字段 `coordinateSystem` 声明**推荐坐标系**（§3.5）：选中该源时若值匹配到系统坐标系就自动套用，缺省或匹配不到则**不改动**当前设置。
- **多 key 轮换不在 v1.0.0**：自定义占位符输入后即固定，不参与逐瓦片动态替换。
- 注记/渲染差异（如天地图矢量 `vec_w` 与影像 `img_w`、是否叠注记层）由开发者拆成**独立插件条目**、在 URL 中组合表达。

---

## 2. 文件结构

- 顶层为**数组**，每个元素是一个插件对象；一个文件可包含多个插件。
- 每个插件**自描述格式版本**（`schemaVersion`）。
- 导入文件后缀为 `.json`；文件名可带语言标记（如 `tianditu-tencent.zh_cn.json`，APP 不解析文件名）；内容必须为严格 JSON、UTF-8、无 `//` 注释、无尾逗号。APP 里从「地图来源」弹窗标题右侧的「导入」链接选择文件导入。

```jsonc
[ { /* 插件1 */ }, { /* 插件2 */ } ]
```

---

## 3. 字段说明

### 3.1 标准 Header

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | string | 是 | 唯一稳定标识，导入去重依据；建议小写短横线命名 |
| `schemaVersion` | int | 是 | 插件所用**格式版本**，纯递增整数（当前 `100`），格式变更 +1，**不绑语义版本** |
| `minSchemaVersion` | int | 是 | 运行本插件所需的**最低格式版本**，用于兼容门控（见 §4） |
| `version` | string | 是 | 插件自身版本（语义版本，如 `1.0.0`），**仅展示，不参与兼容门控** |
| `author` | string | 否 | 作者 |
| `homepage` | string | 否 | 主页 |
| `description` | string | 否 | 描述 |
| `license` | string | 否 | 许可证 |

### 3.2 `name`（插件名称）

- **纯字符串**，界面直接显示原文；APP 不做语言匹配、翻译或回退。
- 需要多语言时由作者另出对应语言的配置文件（文件名可用语言标记，后缀仍为 `.json`），用户导入自己语言的那一份即可。

```json
"name": "天地图-矢量"
```

- 插件顶层的 `description`（§3.1）同样是纯字符串。

### 3.3 `URL`（瓦片 URL 模板）

- **标准占位符** `{x}` `{y}` `{z}`：每块瓦片**动态替换**。
- **自定义占位符**（如 `{tks}` `{lang}` `{style}`）：选中插件后由 `args` 填写，**填写后固定**，不参与逐瓦片动态替换。
- 标准占位符名为**保留名**，自定义 `flag` 不得占用 `x` / `y` / `z`。
- `{z}` 可映射到任意查询参数名（如天地图的 `l={z}`）。
- 没有 `{-y}` 之类的 TMS 变量：Y 轴自下而上的源（如腾讯）`URL` 仍写 `{y}`，由 `coordinateSystem: "tencent"`（或用户手选腾讯坐标系）负责翻转（§3.5）。

### 3.4 `args`（参数数组）

选中源后，按数组**顺序**、按**类型**生成填写 UI。仅支持三种 `type`：

| type | 含义 |
|---|---|
| `input` | 用户输入 |
| `env` | 环境变量（APP 可获取的非敏感上下文，见 §5） |
| `select` | 下拉选择 |

**通用字段**：`flag`（对应 URL 中 `{flag}` 占位符）、`required`。

**统一填写规则**：有 `default` 先填进框；`required` 且最终为空 → 提示用户输入。        

#### input
| 字段 | 说明 |
|---|---|
| `name` / `description` | 纯字符串 |
| `placeholder` | 纯字符串；`required` 为 true 时显示在输入框中的提示 |
| `default` | 默认值，预填输入框 |
| `regex` | 正则；空或缺省则不校验；否则校验，不合法**仅提示「输入不合法」**，不提示具体错误。限制数字/特殊字符须在 `description` 说明 |

#### env
| 字段 | 说明 |
|---|---|
| `env-name` | 环境键名，须取自 §5 键表 |
| `default` | 取不到环境值时用此默认值 |
| `alert` | 纯字符串；当环境值不存在**且**无 `default` 时，终止录入并弹此提示 |

#### select
| 字段 | 说明 |
|---|---|
| `name` / `description` | 纯字符串 |
| `options` | 选项数组，每项含 `name`（纯字符串）、`value`、可选 `selected` |
| `selected` | 默认选中项；唯一 `selected:true` 为默认；无或多个 `selected` → 取**第一项** |

> select 为下拉选择，**不使用** `placeholder`。

### 3.5 `coordinateSystem`（推荐坐标系，可选）

- 字符串，可选；表示选中该源时推荐使用的「瓦片坐标系」，与 APP 设置项「瓦片坐标系」的取值一一对应。
- **枚举项**（严格匹配，区分大小写）：

| 枚举值 | 坐标系 |
|---|---|
| `wgs84` | WGS-84（OSM 及大多数源） |
| `gcj02` | GCJ-02（高德/Amap 等） |
| `tencent` | GCJ-02 + 腾讯 TMS（瓦片 Y 轴自下而上翻转，`{y}` 由 APP 取反） |
| `bd09` | BD-09（百度） |

- **应用规则**：选择该源时，若值与上表匹配 → APP 自动把「瓦片坐标系」设为对应项；**缺省、为空或不在上表 → 不改动当前的坐标系设置**。
- 示例：`"coordinateSystem": "tencent"`

---

## 4. 兼容性规则

1. **格式门控（唯一判据）**：若 `插件.minSchemaVersion > APP 内置 schemaVersion` → 格式过高，**禁止选中**。
2. `version` **仅展示**，不参与门控。
3. **未知字段忽略**：解析器只认已知字段，遇到未知键一律跳过、不报错。
4. **未知 arg type**：旧版本跳过该参数或整条降级，不崩溃。
5. **升级平滑**：新配置喂给旧程序，未知字段被忽略仍可运行。

**schemaVersion 递增约定**：纯递增整数，当前 `100`；每次格式变更 +1（如 `101`、`102`…），与插件 `version` 的语义版本无关。

---

## 5. env 键表（已定稿）

`env` 取 **APP 可获取的非敏感上下文**，不是操作系统环境变量。

**键表**：

| 键名 | 含义 | 来源 / 存储键 | 取值说明 |
|---|---|---|---|
| `app.language` | APP 内用户设置的语言 | `I18n.lang`（已解析） | 返回解析后的语言短码（如 `zh`、`en`、`es`），不返回 `auto` |
| `app.versionName` | APP 版本名 | 程序 | 如 `2.56.2` |
| `app.theme` | 当前主题（深/浅） | 用户设置 | 深色返回 `dark`，浅色返回 `light` |
| `user.name` | 你的名字 | 设置→你的车辆，prefs `user_name` | 留空视为取不到 |
| `vehicle.name` | 车辆名称 | 设置→你的车辆，prefs `car_name` | 未设置时取 APP 默认显示名（「Mi vehículo」/ 我的车辆） |
| `vehicle.tag` | 标签（版本或车牌，可留空） | 设置→你的车辆，prefs `car_tag` | 留空则取不到（按下方失败规则处理） |
| `device.model` | 设备型号 | 系统（非敏感） | `Build.MODEL` |
| `device.brand` | 设备品牌 | 系统（非敏感） | `Build.BRAND`；为空时用 `Build.MANUFACTURER` |
| `device.androidVersion` | 安卓版本 | 系统（非敏感） | `Build.VERSION.RELEASE` |

**用户自定义车辆资料（非敏感）**：`user.name` / `vehicle.name` / `vehicle.tag` 是用户在「设置 → 你的车辆」里自愿填写的显示值（昵称、车名、标签），非真实身份/证件信息，按非敏感纳入键表。`vehicle.tag` 可填版本或车牌，是否填真实车牌由用户自行决定；留空则该键取不到值。

**敏感项**：真实身份证件、未脱敏联系方式等默认**不暴露**，需用户授权，另议。

**取值失败处理**：键取不到或取到空串都按失败处理；有 `default` 用 `default`；无 `default` 且 `required` → 终止录入并弹 `alert`。

---

## 6. 完整示例（严格 JSON，可直接导入）

```json
[
  {
    "id": "tianditu-vector",
    "schemaVersion": 100,
    "minSchemaVersion": 100,
    "version": "1.0.0",
    "author": "adinlead",
    "homepage": "https://example.com",
    "description": "天地图矢量图",
    "license": "MIT",
    "coordinateSystem": "wgs84",
    "name": "天地图-矢量",
    "URL": "https://t0.tianditu.gov.cn/DataServer?T=vec_w&x={x}&y={y}&l={z}&tk={tks}&lang={lang}&style={style}",
    "args": [
      {
        "flag": "tks",
        "name": "密钥",
        "description": "天地图密钥",
        "type": "input",
        "required": true,
        "placeholder": "请输入天地图密钥",
        "default": "",
        "regex": "^\\w+$"
      },
      {
        "flag": "lang",
        "type": "env",
        "env-name": "app.language",
        "required": true,
        "default": "zh",
        "alert": "找不到语言环境变量"
      },
      {
        "flag": "style",
        "name": "样式",
        "description": "天地图样式",
        "type": "select",
        "options": [
          {
            "selected": true,
            "name": "暗黑",
            "value": "dark"
          },
          {
            "name": "亮色",
            "value": "light"
          }
        ],
        "required": true
      }
    ]
  }
]
```

> 示例中 `style=dark/light` 仅为演示 select 用法；天地图 `vec_w` 实际是否支持该参数以官方为准。

---

## 7. 开发者注意事项

- **一源一条目**：底图与影像、是否带注记，拆成独立插件条目，用 URL 区分（如 `T=vec_w` / `T=img_w`）。
- **坐标系**：插件不声明纠偏算法；用可选 `coordinateSystem`（枚举 `wgs84` / `gcj02` / `tencent` / `bd09`）声明推荐坐标系，APP 选择该源时套用；缺省或未知值不改动用户当前设置。
- **TMS**：Y 轴自下而上的源（如腾讯）URL 仍写 `{y}`，靠 `coordinateSystem: "tencent"`（或用户手选腾讯坐标系）翻转，没有 `{-y}` 变量。
- **占位符**：自定义 `flag` 避开保留名 `x/y/z`；自定义占位符输入后固定。
- **语言**：配置里的文本（`name` / `description` / `placeholder` / `alert` / `options[].name`）一律纯字符串，APP 原样显示、不做 i18n；如需多语言，另出对应语言的配置文件（文件名可带语言标记，后缀仍 `.json`）。
- **校验**：`regex` 仅做合法性提示，不暴露具体错误。
- **兼容**：新增字段务必保持「未知字段忽略」可降级；格式破坏性变更须升 `schemaVersion` 并合理设置 `minSchemaVersion`。

---

## 8. 版本记录

| 格式版本 (schemaVersion) | 插件规范版本 | 变更 |
|---|---|---|
| 100 | 1.0.0 | Header + name(纯字符串) + URL + args(input/env/select) + coordinateSystem（可选，推荐坐标系枚举 wgs84/gcj02/tencent/bd09）；导入文件后缀 .json；兼容仅查 minSchemaVersion；version 仅展示；文案（name/description/placeholder/alert/options[].name）统一纯字符串、解析器只读纯字符串（无 i18n 对象，旧对象字段忽略）；多语言由作者提供不同语言的配置文件（.json，文件名不限制） |

---

<a id="english"></a>
# English — Tile Source Plugin Configuration Format Specification v1.0.0

> A configuration specification for map tile source plugins, aimed at developers. This is an **annotated specification** (for development reference).
> Configuration files that are actually imported and run must be **strict JSON** (UTF-8, no comments, no trailing commas) with a `.json` file extension.

---

## 1. Purpose and Scope

- Let map tile sources be added by **importing configuration files** rather than being hard-coded in the app.
- **Developers** add or adjust sources by editing configuration entries (especially tile URLs); **users** simply pick a source and fill in the parameters as prompted.
- Overlays, rendering differences, etc. are expressed by **developers** through separate URL entries and are not exposed to users.
- This v1.0.0 specification only describes the "URL template + fill-in parameters" model.

### Scope Boundaries (Important)
- **Coordinate correction is handled by the app's "Tile coordinate system" setting** (WGS84 / GCJ02 / Tencent TMS / BD09). A plugin may declare a **recommended coordinate system** via the optional `coordinateSystem` field (§3.5): when the source is selected, the app applies it if the value matches a known system coordinate system; if the field is absent or unmatched, the **current setting is left unchanged**.
- **Multi-key rotation is not part of v1.0.0**: custom placeholders are fixed once entered and do not participate in per-tile dynamic substitution.
- Overlay/rendering differences (e.g. Tianditu vector `vec_w` vs. imagery `img_w`, whether to stack a label layer) are split by developers into **independent plugin entries** and expressed in their URLs.

---

## 2. File Structure

- The top level is an **array**; each element is a plugin object; one file may contain multiple plugins.
- Each plugin **self-describes its format version** (`schemaVersion`).
- The import file extension is `.json`; filenames may carry a language tag (e.g. `tianditu-tencent.zh_cn.json`; the app does not parse filenames). The content must be strict JSON, UTF-8, with no `//` comments and no trailing commas. In the app, import via the "Import" link on the right side of the "Map source" dialog title.

```jsonc
[ { /* plugin 1 */ }, { /* plugin 2 */ } ]
```

---

## 3. Field Reference

### 3.1 Standard Header

| Field | Type | Required | Description |
|---|---|---|---|
| `id` | string | Yes | Unique stable identifier; basis for import deduplication; lowercase kebab-case recommended |
| `schemaVersion` | int | Yes | **Format version** used by the plugin; a pure incrementing integer (currently `100`), +1 per format change; **not tied to semantic versioning** |
| `minSchemaVersion` | int | Yes | **Minimum format version** required to run this plugin, used for compatibility gating (see §4) |
| `version` | string | Yes | The plugin's own version (semantic version, e.g. `1.0.0`); **display only, never used for compatibility gating** |
| `author` | string | No | Author |
| `homepage` | string | No | Homepage |
| `description` | string | No | Description |
| `license` | string | No | License |

### 3.2 `name` (Plugin Name)

- A **plain string**, displayed verbatim in the UI; the app performs no language matching, translation, or fallback.
- For multiple languages, authors publish a separate configuration file per language (filenames may use a language tag; the suffix is still `.json`); users import the file for their language.

```json
"name": "Tianditu Vector"
```

- The top-level `description` (§3.1) is likewise a plain string.

### 3.3 `URL` (Tile URL Template)

- **Standard placeholders** `{x}` `{y}` `{z}` are replaced **dynamically for each tile**.
- **Custom placeholders** (e.g. `{tks}` `{lang}` `{style}`) are filled in via `args` after selecting the plugin; once entered they are **fixed** and are not dynamically replaced per tile.
- Standard placeholder names are **reserved**; custom `flag`s must not use `x`, `y`, or `z`.
- `{z}` may map to any query parameter name (e.g. `l={z}` for Tianditu).
- There is no `{-y}`-style TMS variable: for bottom-up Y sources (e.g. Tencent), the `URL` still uses `{y}`; `coordinateSystem: "tencent"` (or the user manually choosing the Tencent coordinate system) is responsible for the flip (see §3.5).

### 3.4 `args` (Argument Array)

After a source is selected, the input UI is generated in **array order** and by **type**. Only three `type` values are supported:

| type | Meaning |
|---|---|
| `input` | User input |
| `env` | Environment value (non-sensitive context the app can obtain, see §5) |
| `select` | Dropdown selection |

**Common fields**: `flag` (the `{flag}` placeholder in the URL), `required`.

**Unified input rules**: prefill the field with `default` if present; if `required` and still empty → prompt the user for input.

#### input
| Field | Description |
|---|---|
| `name` / `description` | Plain strings |
| `placeholder` | Plain string; hint shown in the input field when `required` is true |
| `default` | Default value, prefilled into the input field |
| `regex` | Regular expression; empty or absent → no validation; otherwise validate, and invalid input only shows **"Invalid input"** with no specific error. Digit/special-character restrictions must be explained in `description` |

#### env
| Field | Description |
|---|---|
| `env-name` | Environment key name; must come from the key table in §5 |
| `default` | Fallback used when the environment value is unavailable |
| `alert` | Plain string; when the environment value is missing **and** there is no `default`, stop input and show this message |

#### select
| Field | Description |
|---|---|
| `name` / `description` | Plain strings |
| `options` | Option array; each item contains `name` (plain string), `value`, and optional `selected` |
| `selected` | Default selection; a unique `selected:true` is the default; none or multiple `selected` → the **first** item is used |

> `select` is a dropdown and does **not** use `placeholder`.

### 3.5 `coordinateSystem` (Recommended Coordinate System, Optional)

- Optional string; the recommended "Tile coordinate system" when this source is selected, mapping one-to-one to the values of the app's "Tile coordinate system" setting.
- **Enum values** (exact, case-sensitive match):

| Value | Coordinate system |
|---|---|
| `wgs84` | WGS-84 (OSM and most sources) |
| `gcj02` | GCJ-02 (Amap/Gaode, etc.) |
| `tencent` | GCJ-02 + Tencent TMS (bottom-up tile Y axis; the app flips `{y}`) |
| `bd09` | BD-09 (Baidu) |

- **Application rule**: when this source is selected, if the value matches the table above → the app automatically sets "Tile coordinate system" to the corresponding item; **if absent, empty, or not listed → the current coordinate system setting is left unchanged**.
- Example: `"coordinateSystem": "tencent"`

---

## 4. Compatibility Rules

1. **Format gating (the only criterion)**: if `plugin.minSchemaVersion > app built-in schemaVersion` → format too new; **selection is forbidden**.
2. `version` is **display only** and does not participate in gating.
3. **Unknown fields are ignored**: the parser only reads known fields and silently skips unknown keys.
4. **Unknown arg type**: older versions skip that argument or downgrade the whole entry without crashing.
5. **Smooth upgrades**: feeding new configurations to an older app still works with unknown fields ignored.

**schemaVersion increment convention**: a pure incrementing integer, currently `100`; +1 for every format change (e.g. `101`, `102`…), unrelated to the semantic version of `version`.

---

## 5. env Key Table (Final)

`env` provides **non-sensitive context the app can obtain**, not operating-system environment variables.

**Key table**:

| Key | Meaning | Source / storage key | Value notes |
|---|---|---|---|
| `app.language` | Language selected by the user in the app | `I18n.lang` (resolved) | Returns the resolved short language code (e.g. `zh`, `en`, `es`), never `auto` |
| `app.versionName` | App version name | App | e.g. `2.56.2` |
| `app.theme` | Current theme (dark/light) | User setting | `dark` for dark theme, `light` for light theme |
| `user.name` | Your name | Settings → Your vehicle, prefs `user_name` | Empty counts as unavailable |
| `vehicle.name` | Vehicle name | Settings → Your vehicle, prefs `car_name` | When unset, uses the app's default display name ("Mi vehículo" / 我的车辆) |
| `vehicle.tag` | Tag (version or license plate, optional) | Settings → Your vehicle, prefs `car_tag` | Empty means unavailable (handled by the failure rules below) |
| `device.model` | Device model | System (non-sensitive) | `Build.MODEL` |
| `device.brand` | Device brand | System (non-sensitive) | `Build.BRAND`; falls back to `Build.MANUFACTURER` when empty |
| `device.androidVersion` | Android version | System (non-sensitive) | `Build.VERSION.RELEASE` |

**User-defined vehicle profile (non-sensitive)**: `user.name` / `vehicle.name` / `vehicle.tag` are display values voluntarily entered by the user under "Settings → Your vehicle" (nickname, car name, tag). They are not real identity or document information and are included as non-sensitive keys. `vehicle.tag` may hold a version or a license plate; whether to enter a real license plate is up to the user; leaving it empty means the key is unavailable.

**Sensitive items**: real identity documents, unmasked contact information, etc. are **not exposed** by default and require user authorization; to be discussed separately.

**Failure handling**: a key that is missing or resolves to an empty string counts as unavailable; use `default` if present; if there is no `default` and `required` → stop input and show the `alert`.

---

## 6. Complete Example (Strict JSON, Ready to Import)

```json
[
  {
    "id": "tianditu-vector",
    "schemaVersion": 100,
    "minSchemaVersion": 100,
    "version": "1.0.0",
    "author": "adinlead",
    "homepage": "https://example.com",
    "description": "Tianditu vector map",
    "license": "MIT",
    "coordinateSystem": "wgs84",
    "name": "Tianditu Vector",
    "URL": "https://t0.tianditu.gov.cn/DataServer?T=vec_w&x={x}&y={y}&l={z}&tk={tks}&lang={lang}&style={style}",
    "args": [
      {
        "flag": "tks",
        "name": "Key",
        "description": "Tianditu key",
        "type": "input",
        "required": true,
        "placeholder": "Enter the Tianditu key",
        "default": "",
        "regex": "^\\w+$"
      },
      {
        "flag": "lang",
        "type": "env",
        "env-name": "app.language",
        "required": true,
        "default": "zh",
        "alert": "Language environment variable not found"
      },
      {
        "flag": "style",
        "name": "Style",
        "description": "Tianditu style",
        "type": "select",
        "options": [
          {
            "selected": true,
            "name": "Dark",
            "value": "dark"
          },
          {
            "name": "Light",
            "value": "light"
          }
        ],
        "required": true
      }
    ]
  }
]
```

> The `style=dark/light` values in the example only demonstrate `select` usage; whether Tianditu `vec_w` actually supports this parameter is subject to the official documentation.

---

## 7. Developer Notes

- **One source, one entry**: split basemap vs. imagery, or labeled vs. unlabeled, into independent plugin entries distinguished by URL (e.g. `T=vec_w` / `T=img_w`).
- **Coordinate system**: plugins do not declare correction algorithms; use the optional `coordinateSystem` (enum `wgs84` / `gcj02` / `tencent` / `bd09`) to declare a recommended coordinate system, which the app applies when the source is selected; absent or unknown values leave the user's current setting unchanged.
- **TMS**: bottom-up Y sources (e.g. Tencent) still write `{y}` in the URL and rely on `coordinateSystem: "tencent"` (or the user manually choosing the Tencent coordinate system) to flip; there is no `{-y}` variable.
- **Placeholders**: custom `flag`s must avoid the reserved names `x`/`y`/`z`; custom placeholders are fixed once entered.
- **Language**: all text in the configuration (`name` / `description` / `placeholder` / `alert` / `options[].name`) is a plain string; the app displays it verbatim and does no i18n. For multiple languages, publish separate translated configuration files (filenames may carry a language tag, suffix still `.json`).
- **Validation**: `regex` only signals validity and never exposes the specific error.
- **Compatibility**: new fields must remain degradable via "ignore unknown fields"; breaking format changes must bump `schemaVersion` and set `minSchemaVersion` accordingly.

---

## 8. Version History

| Format version (schemaVersion) | Spec version | Changes |
|---|---|---|
| 100 | 1.0.0 | Header + name (plain string) + URL + args (input/env/select) + coordinateSystem (optional; enum wgs84/gcj02/tencent/bd09); import file `.json`; compatibility checks only minSchemaVersion; version is display-only; all text fields (name/description/placeholder/alert/options[].name) are plain strings and the parser reads strings only (no i18n objects; legacy object fields are ignored); multi-language via separate translated config files (`.json`, filename unrestricted) |
