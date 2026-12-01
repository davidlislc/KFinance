# KFinance

A Kotlin port of [jfinance](https://github.com/davidlislc/jfinance), providing access to Yahoo Finance chart data. It requires Java 11 or later.

## Usage

```kotlin
import com.github.kfinance.yahoo.service.PriceBarService

val api = PriceBarService()
val symbols = listOf("AAPL", "MSFT")

api.getChartByRange("AAPL", "1h", "1d", "America/New_York")
    .onSuccess { bars -> bars.forEach(::println) }
    .onFailure { System.err.println("Range query failed: ${it.message}") }

api.getChartByPeriod("AAPL", "5d", "2024-03-01", "2024-04-01")
    .onSuccess { bars -> bars.forEach(::println) }
    .onFailure { System.err.println("Period query failed: ${it.message}") }

api.getChartsByRange(symbols, "1d", "5d")
    .onSuccess { results ->
        results.forEachIndexed { index, bars -> println("${symbols[index]}: $bars") }
    }
    .onFailure { System.err.println("Multiple-symbol range query failed: ${it.message}") }

api.getChartsByPeriod(symbols, "5d", "2024-03-01", "2024-04-01")
    .onSuccess { results ->
        results.forEachIndexed { index, bars -> println("${symbols[index]}: $bars") }
    }
    .onFailure { System.err.println("Multiple-symbol period query failed: ${it.message}") }
```

Range and period methods also accept an optional output timezone. Period dates are interpreted at midnight in America/New_York, as in jfinance. Multiple-symbol methods fetch concurrently and retain input order.
For daily and longer intervals, price bar `tradeTime` values use midnight on the returned date; intraday bars retain their returned time.
Requests return `Result`; check `isSuccess`/`isFailure` or use `onSuccess`/`onFailure` to handle errors. A failed request makes a multiple-symbol operation fail as a whole.

Valid intervals: `1m`, `2m`, `5m`, `15m`, `30m`, `60m`, `90m`, `1h`, `1d`, `5d`, `1wk`, `1mo`, `3mo`. Valid ranges: `1d`, `5d`, `1mo`, `3mo`, `6mo`, `1y`, `2y`, `5y`, `10y`, `ytd`, `max`. Unrecognized intervals and ranges fall back to `1d` and `5d`, respectively.

## Build

Run `mvn test` to build and test, or `mvn package` to create the library jar.
