# MakeMyOwnCafe
Run your own cafe! Take customers' orders, build their drinks, and earn money by getting every recipe just right.

## How to Play
1. Run `cafe.gui.CafeApp` (its `main` method starts the game).
2. Pick a difficulty:
   - **Cozy** – close counts; nearly-right drinks earn partial credit.
   - **Barista** – every ingredient amount has to be exactly right.
3. For each customer, choose a cup (Latte, Cappuccino or Mocha) and a temperature (Hot or Iced), add ingredients, then serve.
4. Each drink is scored out of 100: 40 points for the drink type, 20 for the temperature and 40 for the ingredients. Adding an ingredient the customer did not order costs points.
5. The customer pays the menu price of the drink they ordered, scaled by your score.
6. At the end of the day you see your totals and a 1–3 star rating. Each new day brings more customers (up to 7), unlocks more ingredients (all six by day 4) and adds new kinds of orders.

## Project Structure
| Package | Responsibility |
|---|---|
| `cafe.drinks` | The `Drink` interface, base drinks, ingredient decorators, `Order` and `Temperature` |
| `cafe.customer` | `Customer` and the `CustomerSource` interface |
| `cafe.factory` | Factories that turn names into customers, drinks and ingredients |
| `cafe.scoring` | Scoring strategies and difficulty levels |
| `cafe.game` | Game state and rules: `CafeShift`, `CafeDayManager`, listener interface and results (no Swing code) |
| `cafe.gui` | The Swing user interface: window, screens, panels and theme |

Unit tests live in `src/test/java` and mirror the main packages.

## Design Patterns
- **Decorator Pattern:** A drink starts as a base drink (`Latte`, `Cappuccino`, `Mocha`) and is wrapped in ingredient decorators (`Espresso`, `Milk`, `Vanilla`, `Chocolate`, `Caramel`, `Foam`). Each wrapper adds one unit of its ingredient, so wrapping twice gives a double (e.g. a double espresso shot). `AddedIngredientDecorator` holds the shared "add one unit" logic, so each ingredient class only names its ingredient.

- **Strategy Pattern:** Scoring is behind the `ScoringStrategy` interface. `RecipeScoringStrategy` (Barista) requires exact amounts; `PartialCreditScoringStrategy` (Cozy) gives partial credit for close amounts. The `Difficulty` enum chooses which strategy a game uses.

- **Factory Pattern (simple factories):** `CustomerFactory`, `DrinkFactory` and `IngredientFactory` create objects from a type name, so the game and the GUI never construct concrete classes directly. `CustomerFactory` creates customers with different orders (regular, vanilla, mocha, caramel, sweet, double).

- **Observer Pattern:** `CafeShift` is the subject. It notifies every registered `GameListener` when a customer arrives, the drink changes, a drink is served or the shift ends. The GUI panels are listeners and update themselves from these events.

- **Model–View–Controller:** `CafeShift` is the model, the GUI panels are the views, and `CafeController` turns button clicks into calls on the model.

## Object-Oriented Design
- **Coding to abstractions:** The game depends on `ScoringStrategy` and `CustomerSource` rather than concrete classes. `Drink` variables can hold base drinks or decorated drinks.

- **Polymorphism:** Calling `ingredients()` on a `Drink` runs the implementation of its actual object, whether that is a `Latte` or a stack of decorators such as `Vanilla` around `Milk` around `Espresso`.

- **Dependency injection:** `CafeGame` receives its scoring strategy through its constructor, and `CafeShift` receives its game and customer source. This lets tests supply a fixed list of customers or a seeded `Random` for predictable results.

- **Immutability:** `Order`, `ServeResult` and `ShiftSummary` are records, and ingredient maps and lists are copied defensively so they cannot be changed from outside.

## Optional: Custom Font
To use a rounder font, place `Fredoka-Medium.ttf` at `src/main/resources/fonts/Fredoka-Medium.ttf`. If the file is missing, the game falls back to the standard sans-serif font.
