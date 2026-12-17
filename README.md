# Core Picker

**Try it online:** https://hananggg3332-boop.github.io/Core-picker/ ([العربية](https://hananggg3332-boop.github.io/Core-picker/?lang=ar))

Suggests laptops for a budget and a use: gaming, work or study. It comes as a JavaFX desktop app and as a web page.

![Web version](screenshots/web.png)

![Work laptops under 120,000 EGP](screenshots/work-results.png)

## How it chooses

Names and prices come from the [DummyJSON](https://dummyjson.com) demo store. That store gives no hardware details, so these come from `src/specs.json`, which lists one common configuration per laptop. A laptop missing from that file shows "Not listed".

| Use | Rule | Order |
|---|---|---|
| Gaming | Separate graphics card and at least 16 GB RAM | Most RAM, then largest screen |
| Work | At least 16 GB RAM | Most RAM, then largest screen |
| Student | At least 8 GB RAM and a screen up to 14.5 inches | Cheapest first |

The dollar rate is a box in the window. It is saved in `config.properties`.

The web page uses the same rules and the same `src/specs.json`, and also says why each laptop was ruled out.

## Run the desktop app

Needs JDK 17 or newer, Maven and an internet connection.

```
mvn javafx:run
```

In IntelliJ, open the folder and run `Launcher`.

Run the tests with `mvn test`.

## Files

- `index.html`: the web version
- `src/LaptopFinder.java`: loading, rules and sorting
- `src/Controller.java`: the window
- `src/Settings.java`: the saved dollar rate
- `src/specs.json`: hardware details, add new laptops here

## Limits

The store is a demo with five laptops, so prices are not real shop prices.

University team project, Delta University.
