> 机器翻译或 AI 编写，部分词汇可能不符合游戏内表述。

<div align="center">

# 诺赫拉托卢布——教程

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green)
![Loader](https://img.shields.io/badge/Forge-47.4.20-orange)
![License](https://img.shields.io/badge/License-LGPLv3+-yellow)

![Groovy](https://img.shields.io/badge/Groovy-6+-purple)
![MinecraftGroovyConfig](https://img.shields.io/badge/Minecraft%20Groovy%20Config-0.3.build+-magenta)

</div>

---

## 物品

### 钱

有 1、2、5、10、20、50、100、200、500、1000、2000、5000，共 12 种面额的货币，它们不能从其他物品合成，但可以通过工作台互相转换。堆叠上限为
50。

### 钱箱

一种带 27 个槽位的容器，只能放置钱币，手持此物品右键即可打开 GUI。

### 交易台

一个方块，右键此方块可以打开交易台 GUI。

- 玩家在交易台 GUI 中，可以使用货币购买合适的物品，或售出物品获得货币。
- 支付和找零由游戏自动完成，玩家只需要确保物品栏有空位以及有足够的交易内容即可。

> 题外话：
>
> 有人认为面额为 “2” 系列的货币反而会使得找零变得复杂，并且占用很多的物品栏槽位。
> 后期可能会添加选项，优先消耗和不找回 “2” 系列面额的货币，或其他的类似功能，以避免这些货币占用过多空间。

## 配置

此模组配置使用了三种格式，用于存放不同作用和形式的配置。

### JSON 格式

JSON 格式的配置第一层只包含一个 `trade` 键，其内部每一个键都是一个交易配置项。

交易配置项的键代表 ID，只需要确保整个配置两两不相同即可。其值包含已下五条属性：

<details>
<summary>交易物品</summary>

指明此项可以购买或售出什么物品。

键名为 `item`，值为一个包含 Minecraft 物品的命名空间 ID 字符串

</details>

<details>
<summary>标签</summary>

> 这条属性是可选的。

指明此项交换的物品中带有什么 NBT 标签。

售出时，只有严格匹配 NBT 标签的物品才可以被售出。

键名为 `nbt`，值为一个包含 Minecraft 物品 NBT 字符串的字符串。

注意，字符串内的相关字符需要转义。

</details>

<details>
<summary>基础价格</summary>

指明此项交换的物品的基础价格是多少。

键名为 `basePrice`，值为一个浮点数，必须是正数。

</details>

<details>
<summary>交易方向</summary>

指明此项交换的物品是否可以售出或购入。

键名为 `canBuy` 和 `canSell` ，其值都是布尔值。

- 它们的值其一为 `false` 时，代表此商品只能单向交易。
- 二者都为 `false` 时，代表此商品仅供观赏（？）。

</details>

<details class="code">
<summary>代码样例</summary>

```json
{
  "trade": {
    "sharpness_book": {
      "item": "minecraft:enchanted_book",
      "nbt": "{\"Enchantments\":[{\"id\":\"minecraft:sharpness\",\"lvl\":5s}]}",
      "basePrice": 500.0,
      "canBuy": true,
      "canSell": true
    }
  }
}
```

</details>

### Groovy 格式

> - 如果您不了解相关数学原理，那么推荐不要修改此处的值
> - 如果您不清楚 Groovy 格式的配置，那么可以访问[这个项目](https://github.com/AetherEldridge/MinecraftGroovyConfig)获取相关信息

Groovy 格式配置内只包含一个动作（Action）类型的配置项 `priceModel`，它接受一个
[`PriceUpdateContext`](../src/main/java/studio/mnohrato/mnohratoruble/market/MarketManager.java) 类型的输入，并输出一个有限的双精度浮点数。

<details class="code">
<summary>代码样例</summary>

```groovy
priceModel = action { context ->
    double sigma = context.currentPrice * Math.sqrt( context.variance )
    double drift = context.meanReversion * ( context.meanPrice - context.currentPrice ) * context.deltaTime
    double diffusion = sigma * Math.sqrt( context.deltaTime ) * context.random.nextGaussian( )
    return Math.max( context.minimumPrice, context.currentPrice + drift + diffusion )
}
```

</details>

### TOML 格式

TOML 格式配置主要管理交易系统的更新。

```toml
[market]
```

<details>
<summary>更新间隔</summary>

两次价格更新之间间隔多少刻。20 刻 = 1 秒。取值范围是 `[1,2147483647]`。

```toml
updateIntervalTicks = 1200
```

</details>


<details>
<summary>相对方差</summary>

> 此配置值在传入计算前不会被修改，因此其含义取决于计算模型的具体写法，本条目以默认情况说明。

相对于当前价格的一次价格更新的方差。默认的 Groovy 模型使用 `currentPrice * sqrt(relativeVariance)` 作为一次更新的标准差。
取值范围是 `[0.0,100.0]`。

```toml
updateIntervalTicks = 1200
```

</details>

<details>
<summary>均值回归</summary>

> 此配置值在传入计算前不会被修改，因此其含义取决于计算模型的具体写法，本条目以默认情况说明。

每次更新时当前价格与基础价格之间差距的比例。`0` 表示没有长期回归趋势，`1` 表示立即回到基础价格。 取值范围是 `[0.0,1.0]`。

```toml
meanReversion = 0.05
```

</details>

<details>
<summary>最低价格</summary>

> 此配置值在传入计算前不会被修改，因此其含义取决于计算模型的具体写法，本条目以默认情况说明。

计算模型可能产生的最低价格。取值范围是 `[0.0,1e12]`。

```toml
minimumPrice = 0.05
```

</details>

<details class="code">
<summary>代码样例</summary>

```toml
[market]
updateIntervalTicks = 1200
relativeVariance = 0.0025
meanReversion = 0.05
minimumPrice = 1.0
```

</details>

## 命令

本模组的命令系统支持动态修改 JSON 格式的配置内容，以及手动重置或刷新交易条目价格。

下面的语法树对于能够使用命令的玩家应该已经自解释，无需另外使用文字说明。

<details class="code">
<summary>命令语法树</summary>

- 实线箭头表示下一个参数必选，命令在当前位置尚不完整；
- 虚线箭头表示下一个参数可选，命令在当前位置已经完整。

```mermaid
%%如果此图表没有渲染，请将此处代码复制到其他 Mermaid 渲染器打开。%%
flowchart LR
    mnohratoruble([mnohratoruble])
    prices([prices])
    trade([trade])
    reset([reset])
    update([update])
    id$1{{id}}
    id$2{{id}}
    add([add])
    remove([remove])
    set([set])
    list([list])
    reload([reload])
    id$3{{id}}
    id$4{{id}}
    id$5{{id}}
    item$1{{item}}
    basePrice$1{{basePrice}}
    canBuy{{canBuy}}
    canSell{{canSell}}
    nbt$1{{nbt}}
    item$2([item])
    price([price])
    buy([buy])
    sell([sell])
    nbt$2([nbt])
    clear_nbt([clear_nbt])
    item$3{{item}}
    nbt$3{{nbt}}
    basePrice$2{{basePrice}}
    value$1{{value}}
    value$2{{value}}

    mnohratoruble --> prices
    mnohratoruble --> trade
    prices --> reset -.-> id$1
    prices --> update ~~~~ price
    trade --> set --> id$5
    id$5 --> item$2-->item$3
    id$5 --> price-->basePrice$2
    id$5 --> buy-->value$1
    id$5 --> sell-->value$2
    id$5 --> nbt$2-->nbt$3
    id$5 --> clear_nbt

    trade --> reload
    trade --> remove --> id$4
    trade --> list -.-> id$2
    trade --> add --> id$3 --> item$1 --> basePrice$1 -.-> canBuy --> canSell -.-> nbt$1
```

</details>


<details class="code">
<summary>命令示例</summary>

```mcfunction
mnohratoruble prices reset
mnohratoruble prices reset diamond
mnohratoruble prices update
mnohratoruble trade set diamond item minecraft:diamond
mnohratoruble trade set diamond price 150
mnohratoruble trade set diamond buy true
mnohratoruble trade set diamond sell false
mnohratoruble trade set diamond nbt {meaninglessNumTag:325}
mnohratoruble trade set diamond clear_nbt
mnohratoruble trade reload
mnohratoruble trade remove diamond
mnohratoruble trade list
mnohratoruble trade list diamond
mnohratoruble trade add gold_ingot minecraft:gold_ingot 70
mnohratoruble trade add gold_ingot minecraft:gold_ingot 70 false true
mnohratoruble trade add gold_ingot minecraft:gold_ingot 70 false true {anotherMeaninglessNumTag:799}
```

</details>

---

> 更多内容暂未完成

<style>
    details {
        background-color: #333333;
        margin: 1em 0.5em;
        padding: 0.3em 1em;
    }

    .code {
        background-color: #292437;
        margin: 1em 0.5em;
        padding: 0.3em 1em;
    }
</style>
