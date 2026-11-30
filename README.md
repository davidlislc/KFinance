# KFinance

A Kotlin port of [jfinance](https://github.com/davidlislc/jfinance), providing access to Yahoo Finance chart data. It requires Java 11 or later.

## Usage

```kotlin
import com.github.kfinance.yahoo.YahooFinanceAPI

val api = YahooFinanceAPI()
api.getChartByRange("AAPL", "1h", "1d", "America/New_York")
    .onSuccess { println(it) }
    .onFailure { System.err.println("Chart request failed: ${it.message}") }

api.getChartByPeriod("AAPL", "5d", "2024-03-01", "2024-04-01")
    .onSuccess { println(it) }
    .onFailure { System.err.println("Historical query failed: ${it.message}") }

api.getChartsByRange(listOf("AAPL", "MSFT"), "1d", "5d")
    .onSuccess { charts -> charts.forEach { println(it) } }
    .onFailure { System.err.println("Multiple-symbol query failed: ${it.message}") }
```

Range and period methods also accept an optional output timezone. Period dates are interpreted at midnight in America/New_York, as in jfinance. Multiple-symbol methods fetch concurrently and retain input order.
Requests return `Result`; check `isSuccess`/`isFailure` or use `onSuccess`/`onFailure` to handle errors. A failed request makes a multiple-symbol operation fail as a whole.

Valid intervals: `1m`, `2m`, `5m`, `15m`, `30m`, `60m`, `90m`, `1h`, `1d`, `5d`, `1wk`, `1mo`, `3mo`. Valid ranges: `1d`, `5d`, `1mo`, `3mo`, `6mo`, `1y`, `2y`, `5y`, `10y`, `ytd`, `max`. Unrecognized intervals and ranges fall back to `1d` and `5d`, respectively.

## Build

Run `mvn test` to build and test, or `mvn package` to create the library jar.
