> Machine-translated or AI-written, some words might not match the in-game terminology.

<div align="center">

# Mnohrato Ruble - Tutorial

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green)
![Loader](https://img.shields.io/badge/Forge-47.4.20-orange)
![License](https://img.shields.io/badge/License-LGPLv3+-yellow)

![Groovy](https://img.shields.io/badge/Groovy-6+-purple)
![MinecraftGroovyConfig](https://img.shields.io/badge/Minecraft%20Groovy%20Config-0.3.build+-magenta)

</div>

---

## Items

### Money

There are 12 denominations of currency: 1, 2, 5, 10, 20, 50, 100, 200, 500, 1000, 2000, 5000. They cannot be crafted
from other items, but can be converted between each other at a crafting table. The stack limit is 50.

### Money box

A container with 27 slots that can only hold money. Right-click while holding it to open the GUI.

### Trading table

A block that you can right-click to open the trading station GUI.

- In the trading station GUI, players can use currency to buy suitable items, or sell items to receive currency.
- Payment and change are handled automatically by the game; players just need to make sure there is enough space in
  their inventory and sufficient items for the trade.

> Side note:
>
> Some people think that the "2" series of currency makes giving change more complicated and takes up a lot of inventory
> slots. Later on, an option might be added to prioritize using up the "2" series or not returning it, or other similar
> features, to prevent these coins from taking up too much space.

## Configuration

This mod configuration uses three formats for storing different types and purposes of settings.

### JSON Format

The JSON configuration's top level only contains a `trade` key, and each key within it is a trade configuration item.

The key of a trade configuration item represents its ID; just make sure all IDs are unique. Its value contains the
following five properties:

<details>
<summary>Trade Item</summary>

Specifies what items can be bought or sold.

The key is `item`, and the value is a string containing the Minecraft item's namespace ID.

</details>

<details>
<summary>Tags</summary>

> This property is optional.

Specifies the NBT tags the items in this trade should have.

When selling, only items that strictly match the NBT tags can be sold.

The key is `nbt`, and the value is a string containing the Minecraft item's NBT string.

Note that characters within the string need to be escaped.

</details>

<details>
<summary>Base Price</summary>

Specifies the base price of the traded item.

The key is `basePrice`, and the value is a floating-point number that must be positive.

</details>

<details>
<summary>Trade Direction</summary>

Specifies whether the traded item can be bought or sold.

The keys are `canBuy` and `canSell`, and their values are both boolean.

- If either value is `false`, the item can only be traded one way.
- If both are `false`, the item is only for display (?).

</details>

<details class="code">
<summary>Code Sample</summary>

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

### Groovy Format

> - If you don’t understand the related mathematical principles, it’s recommended not to modify these values.
> - If you’re not familiar with Groovy format configurations, you can
    visit [this project](https://github.com/AetherEldridge/MinecraftGroovyConfig) for more information.

The Groovy format configuration contains only one action-type configuration item `priceModel`, which accepts a [
`PriceUpdateContext`](../src/main/java/studio/mnohrato/mnohratoruble/market/MarketManager.java) type input and outputs a
finite double-precision floating-point number.

<details class="code">
<summary>Code Sample</summary>

```groovy
priceModel = action { context ->
	double sigma = context.currentPrice * Math.sqrt( context.variance )
	double drift = context.meanReversion * ( context.meanPrice - context.currentPrice ) * context.deltaTime
	double diffusion = sigma * Math.sqrt( context.deltaTime ) * context.random.nextGaussian( )
	return Math.max( context.minimumPrice, context.currentPrice + drift + diffusion )
}
```

</details>

### TOML Format

TOML format configuration mainly manages updates in the trading system.

```toml
[market]
```

<details>
<summary>Update Interval</summary>

How many ticks between two price updates. 20 ticks = 1 second. Valid range is `[1,2147483647]`.

```toml
updateIntervalTicks = 1200
```

</details>

<details>
<summary>Relative Variance</summary>

> This value won’t be altered before being passed into calculations, so its meaning depends on the specifics of the
> calculation model. Here, we describe it in the default scenario.

The variance of a single price update relative to the current price. The default Groovy model uses
`currentPrice * sqrt(relativeVariance)` as the standard deviation for a single update. Valid range is `[0.0,100.0]`.

```toml
updateIntervalTicks = 1200
```

</details>

<details>
<summary>Mean Reversion</summary>

> This value won’t be altered before being passed into calculations, so its meaning depends on the specifics of the
> calculation model. Here, we describe it in the default scenario.

The proportion of the difference between the current price and the base price in each update. `0` means no long-term
reversion trend, `1` means instantly returning to the base price. Valid range is `[0.0,1.0]`.

```toml
meanReversion = 0.05
```

</details>

<details>
<summary>Minimum Price</summary>

> This value won’t be altered before being passed into calculations, so its meaning depends on the specifics of the
> calculation model. Here, we describe it in the default scenario.

The minimum price the calculation model might generate. Valid range is `[0.0,1e12]`.

```toml
minimumPrice = 0.05
```

</details>

<details class="code">
<summary>Code Sample</summary>

```toml
[market]
updateIntervalTicks = 1200
relativeVariance = 0.0025
meanReversion = 0.05
minimumPrice = 1.0
```

</details>

## Commands

The command system of this module supports dynamically modifying JSON-format configuration content, as well as manually
resetting or refreshing trade item prices.

The syntax tree below should be self-explanatory to players who can use commands, so no additional textual explanation
is needed.

<details class="code">
<summary>Command Syntax Tree</summary>

- Solid arrows indicate the next parameter is required; the command is not complete at this point;
- Dashed arrows indicate the next parameter is optional; the command is complete at this point.


```mermaid
%%If this graph doesn't render, please copy this code and open it in another Mermaid renderer.%%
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
<summary>Command examples</summary>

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

> More content not yet completed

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
