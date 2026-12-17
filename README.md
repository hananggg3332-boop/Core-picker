# Core Picker

A JavaFX app that suggests laptops for a budget and a use: gaming, work or study.

![Work laptops under 120,000 EGP](screenshots/work-results.png)

## How it chooses

Names and prices come from the [DummyJSON](https://dummyjson.com) demo store. That store gives no hardware details, so these come from `src/specs.json`, which lists one common configuration per laptop. A laptop missing from that file shows "Not listed".

| Use | Rule | Order |
|---|---|---|
| Gaming | Separate graphics card and at least 16 GB RAM | Most RAM, then largest screen |
| Work | At least 16 GB RAM | Most RAM, then largest screen |
| Student | At least 8 GB RAM and a screen up to 14.5 inches | Cheapest first |

The dollar rate is a box in the window. It is saved in `config.properties`.

## Run it

Needs JDK 17 or newer, Maven and an internet connection.

```
mvn javafx:run
```

In IntelliJ, open the folder and run `Launcher`.

Run the tests with `mvn test`.

## Files

- `src/LaptopFinder.java`: loading, rules and sorting
- `src/Controller.java`: the window
- `src/Settings.java`: the saved dollar rate
- `src/specs.json`: hardware details, add new laptops here

## Limits

The store is a demo with five laptops, so prices are not real shop prices.

University team project, Delta University.
