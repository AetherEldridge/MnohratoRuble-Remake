> Текст переведено машинами или написано ИИ, некоторые слова могут не совпадать с терминологией игры.

<div align="center">

# Мнохрато Рубль — Руководство

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green)
![Loader](https://img.shields.io/badge/Forge-47.4.20-orange)
![License](https://img.shields.io/badge/License-LGPLv3+-yellow)

![Groovy](https://img.shields.io/badge/Groovy-6+-purple)
![MinecraftGroovyConfig](https://img.shields.io/badge/Minecraft%20Groovy%20Config-0.3.build+-magenta)

</div>

---

## Предметы

### Деньги

Существует 12 номиналов валюты: 1, 2, 5, 10, 20, 50, 100, 200, 500, 1000, 2000, 5000. Их нельзя создать из других
предметов, но можно обменивать друг на друга на верстаке. Лимит в стопке — 50.

### Сундучок для денег

Контейнер с 27 слотами, который может хранить только деньги. Кликните правой кнопкой мыши, держа его, чтобы открыть
интерфейс.

### Торговый стол

Блок, по которому можно кликнуть правой кнопкой мыши, чтобы открыть интерфейс торговой станции.

- В интерфейсе торговой станции игроки могут использовать валюту, чтобы покупать подходящие предметы, или продавать
  предметы, чтобы получить валюту.
- Оплата и сдача обрабатываются автоматически; игрокам нужно лишь следить, чтобы в инвентаре было достаточно места и
  нужное количество предметов для торговли.

> Кстати:
>
> Некоторые люди считают, что серия монет «2» усложняет выдачу сдачи и занимает много места в инвентаре. Позже может
> появиться опция, которая позволит приоритетно использовать монеты серии «2» или вообще не возвращать их, либо другие
> похожие функции, чтобы эти монеты не занимали слишком много места.

## Конфигурация

Эта конфигурация мода использует три формата для хранения различных типов и целей настроек.

### Формат JSON

Верхний уровень конфигурации JSON содержит только ключ `trade`, а каждый ключ внутри него — это элемент конфигурации
торговли.

Ключ элемента конфигурации торговли представляет его ID; просто убедитесь, что все ID уникальны. Его значение содержит
следующие пять свойств:

<details>
<summary>Торговый элемент</summary>

Определяет, какие предметы можно купить или продать.

Ключ — `item`, а значение — строка, содержащая namespace ID предмета Minecraft.

</details>

<details>
<summary>Теги</summary>

> Это свойство необязательное.

Указывает NBT-теги, которые должны иметь предметы в этой сделке.

При продаже можно продать только те предметы, которые строго соответствуют NBT-тегам.

Ключ — `nbt`, а значение — строка, содержащая NBT-строку предмета Minecraft.

Учтите, что символы в строке нужно экранировать.

</details>


<details>
<summary>Базовая цена</summary>

Определяет базовую цену продаваемого предмета.

Ключ — `basePrice`, а значение — число с плавающей запятой, которое должно быть положительным.

</details>

<details>
<summary>Направление торговли</summary>

Определяет, можно ли покупать или продавать предмет.

Ключи — `canBuy` и `canSell`, их значения — булевы.

- Если одно из значений `false`, предмет можно торговать только в одну сторону.
- Если оба `false`, предмет только для показа (?).

</details>

<details class="code">
<summary>Пример кода</summary>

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

### Формат Groovy

> - Если вы не понимаете соответствующие математические принципы, рекомендуется не изменять эти значения.
> - Если вы не знакомы с конфигурациями формата Groovy, вы можете
    посетить [этот проект](https://github.com/AetherEldridge/MinecraftGroovyConfig) для получения дополнительной
    информации.

Конфигурация формата Groovy содержит только один элемент конфигурации типа действия `priceModel`, который принимает
входной параметр типа [`PriceUpdateContext`](../src/main/java/studio/mnohrato/mnohratoruble/market/MarketManager.java) и
возвращает конечное число с двойной точностью.

<details class="code">
<summary>Пример кода</summary>

```groovy
priceModel = action { context ->
	double sigma = context.currentPrice * Math.sqrt( context.variance )
	double drift = context.meanReversion * ( context.meanPrice - context.currentPrice ) * context.deltaTime
	double diffusion = sigma * Math.sqrt( context.deltaTime ) * context.random.nextGaussian( )
	return Math.max( context.minimumPrice, context.currentPrice + drift + diffusion )
}
```

</details>

### Формат TOML

Конфигурация в формате TOML в основном управляет обновлениями в торговой системе.

```toml
[market]
```

<details>
<summary>Интервал обновления</summary>

Сколько тиков проходит между двумя обновлениями цен. 20 тиков = 1 секунда. Допустимый диапазон `[1,2147483647]`.

```toml
updateIntervalTicks = 1200
```

</details>


<details>
<summary>Относительная дисперсия</summary>

> Это значение не будет изменено перед использованием в расчетах, поэтому его смысл зависит от специфики модели
> расчетов. Здесь мы описываем его в стандартном сценарии.

Дисперсия одного обновления цены относительно текущей цены. Стандартная модель Groovy использует
`currentPrice * sqrt(relativeVariance)` как стандартное отклонение для одного обновления. Допустимый диапазон
`[0.0,100.0]`.

```toml
updateIntervalTicks = 1200
```

</details>

<details>
<summary>Среднее возвращение</summary>

> Это значение не будет изменено перед использованием в расчетах, поэтому его смысл зависит от специфики модели
> расчетов. Здесь мы описываем его в стандартном сценарии.

Доля разницы между текущей ценой и базовой ценой в каждом обновлении. `0` означает отсутствие долгосрочной тенденции к
возвращению, `1` означает мгновенное возвращение к базовой цене. Допустимый диапазон `[0.0,1.0]`.

```toml
meanReversion = 0.05
```

</details>


<details>
<summary>Минимальная цена</summary>

> Это значение не будет изменено перед использованием в расчетах, поэтому его смысл зависит от специфики модели
> расчетов. Здесь мы описываем его в стандартном сценарии.

Минимальная цена, которую может сгенерировать модель расчета. Допустимый диапазон `[0.0,1e12]`.

```toml
minimumPrice = 0.05
```

</details>

<details class="code">
<summary>Пример кода</summary>

```toml
[market]
updateIntervalTicks = 1200
relativeVariance = 0.0025
meanReversion = 0.05
minimumPrice = 1.0
```

</details>

## Команды

Система команд этого мода поддерживает динамическое изменение содержимого конфигурации в формате JSON, а также ручные
сброс или обновление цен на торговые предметы.

Дерево синтаксиса ниже должно быть самоочевидно игрокам, которые умеют использовать команды, так что дополнительного
текстового объяснения не требуется.

<details class="code">
<summary>Дерево синтаксиса команд</summary>

- Сплошные стрелки указывают, что следующий параметр обязателен; команда на этом этапе не считается полностью введённой;
- Пунктирные стрелки указывают, что следующий параметр необязателен; команда на этом этапе считается завершённой.

```mermaid
%%Если этот граф не отображается, пожалуйста, скопируйте этот код и откройте его в другом Mermaid рендерере.%%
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
    id$5 --> item$2 --> item$3
    id$5 --> price --> basePrice$2
    id$5 --> buy --> value$1
    id$5 --> sell --> value$2
    id$5 --> nbt$2 --> nbt$3
    id$5 --> clear_nbt
    trade --> reload
    trade --> remove --> id$4
    trade --> list -.-> id$2
    trade --> add --> id$3 --> item$1 --> basePrice$1 -.-> canBuy --> canSell -.-> nbt$1
```

</details>


<details class="code">
<summary>Примеры команд</summary>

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

> Остальной контент ещё не завершён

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
