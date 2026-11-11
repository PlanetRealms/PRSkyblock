# PlanetRealms PRSkyblock — AI Coding Conventions

Read this file before editing Java code in this repository. These conventions reflect the
project owner's preferences. **Match the surrounding code and preserve behavior.**
Do not introduce broad unrelated formatting or architecture changes.

## Java formatting

### One-line calls or fully multiline calls

If a call is short and readable, keep it on one line:

```java
this.getGson().fromJson(reader, this.getTypeFromFileName(relative));
```

If it needs multiple lines, put **each argument on its own line**, with the opening
parenthesis on the first line and the closing parenthesis on a line by itself:

```java
this.getGson().fromJson(
        reader,
        this.getTypeFromFileName(relative)
);

this.reelPane.addItem(
        new GuiItem(item),
        Slot.fromIndex(rows.get(rowIndex) * 9 + column)
);
```

**Do not** mix the two styles by wrapping after the first argument or leaving
the closing `) / );` attached to the last argument.

### Lambda and nested-call closing parentheses

When a lambda expression spans multiple lines, put the closing `)` (or
`);`) of its enclosing call on its own line. Align it with that call:

```java
final boolean hasGuaranteed = rewards.stream().anyMatch(reward ->
        reward.isGuaranteed()
                && (!reward.isUniqueUntilComplete() || !collected.contains(reward.getId()))
);

final int winner = crate.rollRewardIndex(reward ->
        (!reward.isUniqueUntilComplete() || !collected.contains(reward.getId()))
                && (!guaranteed || !hasGuaranteed || reward.isGuaranteed())
);
```

For calls with lambda arguments and other parameters, use the fully multiline
form when needed; close the lambda block and then the enclosing call clearly:

```java
this.setButton(
        this.controlsPane,
        this.guiConfig.getOpenButton(),
        resolvers,
        event -> {
            if (event.getWhoClicked() instanceof Player player)
                this.startPreview(player);
        }
);
```

### Multiline ternaries

Keep short expressions on one line. When a ternary wraps, place `?` and `:`
on separate lines:

```java
return path.startsWith("crates/")
        ? CrateGUIConfig.class
        : DEFAULT_FILES.getOrDefault(path, GUIConfig.class);
```

Avoid placing the `?` at the end of the condition line or attaching `:`
to the preceding value in a multiline ternary.

### Instance and static method calls

**Use `this.` when invoking methods or referring to fields of the current
instance.** Do not leave unqualified calls to local instance methods:

```java
this.refreshShardTitle(player);
this.drawReels();
```

In a static context (including Lombok `@UtilityClass`), there is no `this`.
Qualify calls using the class name instead:

```java
CrateOpeningService.runRewardActions(prPlayer, crate, reward);
CrateKey.matches(stack, crateId);
```

Use Java imports instead of fully qualified class names inline. Prefer
`Map.Entry.comparingByKey()` with an import, not `java.util.Map.Entry...`.

### Logging

Use the project's `DEBUG_LOGGER` and a suitable `DebugSourceImpl`.
For longer logger calls, put **each argument on its own line**, including the exception:

```java
DEBUG_LOGGER.error(
        DebugSourceImpl.PLAYER_DATA,
        player,
        "Player data unavailable while granting crate reward"
);

DEBUG_LOGGER.error(
        DebugSourceImpl.RABBITMQ,
        "Failed to register/start backend communication",
        exception
);
```

A genuinely short call can stay on one line. For missing `PRPlayer` data,
prefer a debug/error log with the affected `Player` argument and an early
return, rather than sending an internal error message to the player.

### Spacing and general layout

- Indent Java with **4 spaces**, no tabs.
- Keep consistent blank lines between logical sections and methods.
- For long constructors, records, method signatures and nested invocations,
  prefer one parameter/argument per line, with the closing parenthesis alone.
- Retain the surrounding project's convention for braces, small guard clauses,
  annotations, and import order.
- After making changes, review **all touched lines** for mixed-style wrapping,
  parentheses and indentation, not just the lines mentioned in the task.

## Related code-style conventions

- Prefer Lombok `@Getter`, `@Setter`, `@RequiredArgsConstructor`, and
  `@UtilityClass` where appropriate instead of hand-writing boilerplate.
  Update method usages when changing accessors.
- Records are inherently shallowly immutable; **do not add `@Unmodifiable`
  merely because a type is a record**. Annotate collection views or other
  mutable components when useful. Use defensive copies where necessary.
- For persistent item metadata, use the project's `IPDCKey` interface and
  existing item-builder `.pdcKey(...)` APIs, not ad hoc
  `new NamespacedKey(...)` declarations.
- Prefer the existing shared utilities (`PlayerItemDelivery`,
  `CustomActionManager`, and scheduling helpers) over duplicate code.
- Do not introduce new `synchronized` blocks on the server main thread
  when the shared collection already supports safe concurrent operations.
  Assess atomicity and race conditions before removing a lock.
- Avoid unnecessary validation, abstraction, backwards-compatibility code,
  and unrelated refactors unless needed for correctness or safety.

## Editing and review workflow

1. Inspect the **current PR branch and current `main`** before editing.
2. Preserve newer implementations and intentional behavior, especially when
   resolving merge conflicts; do not restore outdated code just to resolve a diff.
3. Make targeted, reviewable changes. Check imports and call sites when changing
   a signature, accessor or static/instance qualifier.
4. Verify the resulting diff and run compilation/tests when available; clearly
   state when a build or in-game test could not be run.
