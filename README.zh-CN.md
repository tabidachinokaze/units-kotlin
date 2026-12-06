# units-kotlin

[English](README.md) · 简体中文

用于 Kotlin Multiplatform 的物理量与单位换算库。公制、英制和美制可以写在同一个表达式里。包名为 `moe.tabidachi.units`。

```kotlin
import moe.tabidachi.units.*

val height = 5.ft + 8.inches
val heightCm = height.inUnit(Units.centimetre)          // 约 172.72
val speed: Quantity<Speed> = 1.mi / 2.min
val mph = speed.inUnit(Units.milePerHour)               // 约 30
val distance = (speed * 10.min).convertTo(Units.mile)  // 约 5 mi
val power = (12.V * 2.A).convertTo(Units.watt)         // 24 W
```

`inUnit(unit)` 返回数值，`convertTo(unit)` 返回带单位的物理量。`+` 和 `-` 保留左操作数的显示单位。量纲是类型的一部分，`1.m + 1.s` 和 `1.m.inUnit(Units.pound)` 都会在编译时出错。

## 在项目中使用

使用发布到 Maven Central 的版本时，在使用方的仓库配置中启用 `mavenCentral()`。如果要使用本机构建，在本仓库运行 `./gradlew publishToMavenLocal`，并在使用方额外启用 `mavenLocal()`。然后在 `commonMain` 引入依赖。

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("moe.tabidachi.units:units-kotlin:0.1.0")
        }
    }
}
```

支持 JVM、Kotlin/JS（浏览器和 Node.js）、Linux x64、iOS arm64 真机和 arm64 模拟器。JVM 产物使用 Java 8 字节码。项目使用 Kotlin 2.5.0 和 Gradle 9.9.3 构建。

## 内置单位

| 范围 | 示例 |
| --- | --- |
| SI 基本单位和有专名的导出单位 | 米、千克、秒、安培、开尔文、摩尔、坎德拉，以及牛顿、瓦特、伏特、韦伯、流明等 |
| 公制和英美制 | 英寸、英尺、英里、海里、英亩、磅、磅力、短吨、长吨、节、psi |
| 容量 | 升、美制液量加仑、英制加仑，以及各自的品脱和液量盎司 |
| 信息量与前缀 | bit、B、kB、KiB。支持从 quecto 到 quetta 的 SI 前缀和从 kibi 到 quebi 的二进制前缀 |

`1.usGal` 约为 3.78541 L，`1.impGal` 等于 4.54609 L。`1.lb` 表示质量，`1.lbf` 表示力。完整名称见 [Units 目录](src/commonMain/kotlin/moe/tabidachi/units/Catalog.kt)，简写见 [数值扩展](src/commonMain/kotlin/moe/tabidachi/units/CatalogDsl.kt)。换算依据包括 [NIST 换算表](https://www.nist.gov/pml/special-publication-811/nist-guide-si-appendix-b-conversion-factors/nist-guide-si-appendix-b8)。

## 温度和温差

```kotlin
val warmer = (20.degC + 18.deltaDegF).convertTo(TemperatureUnits.celsius)
val rise = (212.degF - 32.degF).inUnit(TemperatureUnits.kelvin.delta)
// warmer.value 约为 30，rise 约为 100
```

绝对温度可以比较、相减、加减温差。`1.degC + 2.degC` 会在编译时出错。负温差有效，低于绝对零度的温度会被拒绝。对于热容等复合单位，可用 `TemperatureUnits.kelvin.delta` 表示每开尔文温差。

## 精确分数

数值扩展默认用 `Double` 计算。比较测量值时可以显式指定容差，例如 `height.isCloseTo(172.72.cm, 1.mm)`。需要精确比例时使用 `exact`，它在四则运算和换算中保留任意精度有理数。

```kotlin
val thirdOfFoot = Units.foot.exact(1, 3)
val inches = thirdOfFoot.inUnit(Units.inch)            // 精确等于 4
val litres = Units.usGallon.exact(1).inUnit(Units.litre)
check(litres == Rational.parse("3.785411784"))
```

`exact("0.1")` 从十进制字符串读入精确值。像角度到弧度这样依赖 π 的换算使用浮点路径。`ExactQuantity.approximate()` 可以显式转换为普通物理量。有理数使用 [Kotlin Multiplatform Bignum](https://github.com/ionspin/kotlin-multiplatform-bignum) 实现。

## 自定义单位与公式

```kotlin
val hand = Units.inch.scaled("hand", 4)
val heightInHands = 16 * hand
val terawatt = Units.watt.prefixed(SiPrefix.tera)
val mebibyte = Units.byte.prefixed(BinaryPrefix.mebi)
val feetPerMinute = Units.foot / Units.minute
val airflowSpeed = feetPerMinute(120)
```

新单位可以复用已有量纲和精确比例，也可通过实现 `Dimension` 声明独立的领域量纲。乘除产生 `Product<A, B>` 与 `Quotient<A, B>` 类型，常见公式支持静态约分。不同的乘法顺序或括号可能产生不同的 Kotlin 类型。需要重排公式时，`checkedTo` 在运行时比较各基本量纲的指数。

```kotlin
val force = ((2.kg * 3.m) / (2.s * 3.s)).checkedTo(Units.newton)
// force.value == 1.0
```

## 验证

```sh
./gradlew jvmTest jsNodeTest
./gradlew jsBrowserTest
./gradlew linuxX64Test
./gradlew iosSimulatorArm64Test
```

## 发布与许可证

[发布指南](PUBLISHING.md) 说明如何验证并发布新版本。本项目采用 [Apache License 2.0](LICENSE)，允许在遵守许可证条款的前提下使用、修改和分发代码。
