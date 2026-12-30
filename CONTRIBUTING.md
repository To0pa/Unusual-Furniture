# Unusual Furniture contributing guidelines

Refer to this when contributing; it can change at any time. These aren't hard rules. They describe how a maintainer thinks about a contribution during design, implementation and review.

Old code doesn't always follow these guidelines. Follow them when you touch old code, but don't reformat legacy code just to match.

> **The mod is released.** Players have worlds with these blocks, items and entities in them, so a change must not lose or break what is already placed (see [existing worlds](#existing-worlds)).

## Scope

Unusual Furniture is a vanilla-styled furniture mod: furniture, building blocks and props, most of them interactive, for Fabric, Forge and NeoForge on Minecraft 1.20.1, 1.21.1 and 26.1.2. To keep the mod maintainable and discoverable, it only takes features that fit that purpose. Whether an addition fits is a balance between its

- usefulness,
- complexity,
- inherent necessity for compatibility,
- performance impact,
- continued support by the authors or other interested parties.

Open an issue to discuss whether a feature is in scope before designing or implementing it. Some design choices warrant discussion too, to avoid wasted work. This includes anything with new art, since blocks should look at home next to vanilla ones.

## Structure of the guidelines

- [**Building and project layout**](#building-and-project-layout): how to build and run the mod, and how the repository is organized.
- [**Multiloader architecture**](#multiloader-architecture): how code is shared across loaders and versions, and the rules that come with it.
- [**Content and data**](#content-and-data): registering blocks and items, data generation and existing worlds.
- [**General design considerations**](#general-design-considerations): broad guidelines to keep in mind when designing features.
- [**Coding rules**](#coding-rules): house rules for all Java code.
- [**Implementation guidelines**](#implementation-guidelines): guidelines for implementation code.
- [**Mixins**](#mixins): when and how to use mixins.
- [**Documentation**](#documentation): guidelines for javadoc.
- [**Code formatting**](#code-formatting): specific Java code formatting standards.
- [**Testing**](#testing): how to verify your changes.
- [**Adding a new Minecraft version or loader**](#adding-a-new-minecraft-version-or-loader): maintainer steps for expanding the version matrix.
- [**Checklist before submitting a pull request**](#checklist-before-submitting-a-pull-request)

## Building and project layout

- **Java 25+ to run Gradle itself** (Stonecutter 0.10 requires it). Compile toolchains (Java 17 for 1.20.1, Java 21 for 1.21.1, Java 25 for 26.1.2) are auto-provisioned by the foojay resolver.
- `./gradlew buildAll` builds every Minecraft version and loader and collects the jars into `build/libs/<mod version>/`.
- `./gradlew :1.21.1-fabric:runClient`, `:1.20.1-forge:runServer` etc. run the game for a given version and loader. All of them share the `run/` directory.
- `./gradlew :1.21.1-fabric:runDatagen`, `:1.20.1-fabric:runDatagen` and `:26.1.2-fabric:runDatagen` generate data (see [data generation](#data-generation)).
- CI (`.github/workflows/build.yml`) runs `buildAll` on pushes and pull requests to `main`.

```
settings.gradle.kts          plugins and the version + loader matrix
stonecutter.gradle.kts       active version, constants, replacements, GitHub release, buildAll task
stonecutter.properties.toml  mod.*, deps.* and publish.*, plus per-version and per-loader sections
build.fabric.gradle.kts      per-loader build scripts
build.forge.gradle.kts
build.neoforge.gradle.kts
src/main/java/net/to0pa/unusual_furniture/
    common/                  blocks, items, entities, registration, networking, backports
    fabric/ forge/ neoforge/ loader entrypoints and platform implementations
    mixin/                   common mixins
src/client/java/net/to0pa/unusual_furniture/
    client/                  client-only code: renderers, models, particles, creative tab
    client/mixin/            client mixins
    fabric/ forge/ neoforge/ client platform implementations (datagen is in fabric/datagen/)
src/main/resources/          mod metadata, mixin config, textures, hand-made models, sounds
src/client/resources/        client mixin config
versions/<mc>-<loader>/      one Stonecutter subproject per version and loader
versions/<mc>-fabric/src/main/generated/   generated assets and data, committed
```

Metadata files use placeholders such as `${id}`, `${version}`, `${loader_range}`, `${minecraft}` and `${java}`, expanded by `processResources` in each `build.<loader>.gradle.kts` from `stonecutter.properties.toml`. Put versions and metadata there instead of repeating them.

### Stonecutter

The project is maintained with [Stonecutter](https://stonecutter.kikugie.dev/wiki/): one `src/` tree, preprocessed into a subproject per Minecraft version and loader under `versions/`. `src/` itself is never compiled directly; it's written in the **active version's** comment state (currently `1.21.1-fabric`). Change the active version only via the *Set active project to …* Gradle tasks (group "stonecutter"), never by hand, so the comment state in `src/` always matches. See the [Stonecutter wiki](https://stonecutter.kikugie.dev/wiki/) for the comment syntax, swaps and structured properties.

## Multiloader architecture

Common code must never call loader-specific APIs directly. Instead:

- The shared contract lives on two interfaces: `CommonAbstraction` for what both sides use and `ClientAbstraction` (in `src/client/`) for client-only calls. The implementation of each is picked at build time as its `INSTANCE`.
- Implementations live in `fabric/`, `forge/` and `neoforge/`, each whole file wrapped in a loader conditional block so only one loader compiles.
- Fabric entrypoints are annotated `@Entrypoint`, `@Entrypoint("client")` or `@Entrypoint("fabric-datagen")`; [Fletching Table](https://stonecutter.kikugie.dev/wiki/v2/reference/fletching-table/) adds them to `fabric.mod.json` at build time, so don't add an `entrypoints` block there. Forge and NeoForge entrypoints are `@Mod` classes.
- Shared setup goes in `UnusualFurniture.init()`; client setup goes in `UnusualFurnitureClient`.

### Version differences

Write the vanilla name of the **active version** (1.21.1) and let the build handle the others: the replacements in `stonecutter.gradle.kts` rewrite it for 1.20.1, for some APIs to a backport in `common/backport/`, and for 26.1.2. You don't need conditional blocks around those. When a version really does need different behaviour, use a localized conditional block.

Backports are **locked to their modern vanilla counterpart**: don't add or remove features, only fix breakage or re-sync changes vanilla made (check the vanilla sources of the target version rather than guessing).

### Client vs server classloading

Client code lives in `src/client/`, common code in `src/main/`. On Fabric these are separate source sets (`splitEnvironmentSourceSets()`), so common code that uses a client class does not compile. Forge and NeoForge compile both together, so there only Fabric's build catches the mistake: build a Fabric target before you push. Reach client code only from client entrypoints.

## Content and data

### Registration

Blocks and items are registered in `common/reg/UFObjects`, sorted into `RegistryGroup`s. The groups drive the creative tab, tags, loot tables and models, so put new content in the right group rather than listing it again elsewhere. Other registries have their own `UF*` class in the same package.

### Data generation

Block states, block and item models, the `en_us` language file, recipes, loot tables and tags are generated by the providers in `src/client/java/.../fabric/datagen/`.

- **Never edit generated files by hand.** Change the provider, then run `runDatagen` on **every** Fabric version and commit the output with your change. Forge and NeoForge read what Fabric generates.
- The providers have to compile and give the same data on every version. Check the diff of all the `generated/` folders.
- Name shared (`c:`) tags explicitly: Fabric API's convention tags have different ids on 1.20.1.
- Give a recipe saved under a custom name a namespaced id (`UnusualFurniture.id(...).toString()`), or 1.20.1 puts it under `minecraft:`.
- Pale oak only exists in vanilla since 1.21.4 and poplar since 26.3. On 1.20.1 and 1.21.1 their furniture is still registered, and Vanilla Backport adds the woods (poplar since its version 1.2): without it the optional item tags in the recipes are empty, so nothing can be crafted, and `common/reg/BackportedWoods` leaves the furniture out of the creative tab. Birch stands in for these woods in `UFObjects.WOODS`, and `BackportedWoodProvider` puts the right wood in the generated models and recipes. A recipe that needs another block of these woods needs a tag for it in `UFItemTagProvider`.
- NeoForge oxidizes and waxes copper through the data maps in `src/main/resources/data/neoforge/`, which are written by hand.

### Existing worlds

- Never remove or rename a registry id without a way forward. Add the old id to `common/reg/UFRegistryAliases`, or keep the block registered as a legacy block (not craftable, not in the creative tab).
- Keep block state properties, block entity data, entity data and saved data (cloths, frost) readable by newer versions of the mod.

## General design considerations

When designing a feature, keep these goals in mind:

- Simplicity: features should be
    - easy to use,
    - hard to misuse, or protected against misuse,
    - reasonably self contained,
    - sufficiently capable, yet not loaded with niche features,
    - not overly abstract.
- Familiarity: reuse or extend existing designs and patterns in the mod or vanilla.
- Extensibility: open for future expansion without needing to break anything.
- Portability across loaders: put loader-specific code behind `CommonAbstraction`.
- Performance: additions should be fast to initialize and execute, have low or zero allocation rate, and keep extreme uses in mind (a room full of furniture).

## Coding rules

These house rules apply to all Java code in the mod:

- **No reflection.** Never use `java.lang.reflect.*` or introspect classes at runtime; pass values explicitly (constructors, builders, records) or use Mojang's `Codec` system. The only allowed `.class` uses are the ones the frameworks require: `@Mixin(TargetClass.class)`, event class tokens passed to a loader's event bus, and `Class<T>` parameters of class-keyed registration APIs.
- **Mojang codecs for JSON/NBT (de)serialization** where a codec fits; don't walk JSON trees by hand or round-trip through strings.
- **No `null` returns.** Express a missing value in the type system with `Optional<T>`. Only when that's impossible (e.g. an override of a fixed signature), annotate the method `@Nullable` (JSpecify). For fields and parameters, prefer `@Nullable`; anything not marked can be assumed non-null, as every package is `@NullMarked`: give a new package a `package-info.java` like the others.
- **No boolean flag parameters.** Don't write methods whose `boolean` parameter changes what the method does; use separate well-named methods or an enum. Booleans as *data* are fine.
- **No inline big -qualified names.** Add an `import` and use the simple name. Exceptions: two types sharing a simple name, and javadoc links to classes that aren't imported.
- **Readable variable names.** `packet`, not `p`; `graphics`, not `g`. Well-known abbreviations are fine: `mc`, `ctx`, `buf`, `id`, `pos`, coordinates `x`/`y`/`z`/`w`/`h`/`u`/`v`, catch parameter `e`, loop counters in tiny obvious loops.
- **Prefer method references over forwarding lambdas.**
- Always make constructors `private` in utility classes.

## Implementation guidelines

### Simplicity

- Prefer simple code that's easy to debug and reason about over the shortest possible implementation.
- Limited duplication can be better than indirection, unless the code is complex or used several times.
- Indirections (lambdas, method splitting, recursion, complex class hierarchies) can make code harder to read; weigh them against their benefits.

### Code quality

- Validate inputs to detect misuse, and throw in the first method that can reasonably detect it.
- Move non-trivial reused constants to `static final` fields.
- Don't introduce new javac warnings.

### Thread safety

Minecraft has two primary threads, the render and server threads. Code dealing with state shared between them needs to consider thread safety case by case. Read-only access from multiple threads does not need synchronization.

## Mixins

When a feature needs to touch vanilla code, decide in this order:

1. **Loader API first**: if Fabric API or the NeoForge/Forge equivalents can do it, use those, behind `CommonAbstraction`.
2. **Subclass**: if your code creates the object itself, prefer a plain subclass.
3. **MixinExtras**: if a mixin is truly needed, wrap or modify **one** call or value (`@WrapOperation`, `@ModifyExpressionValue`, `@ModifyReturnValue` and friends) instead of `@Inject` + `ci.cancel()`. See the [MixinExtras wiki](https://github.com/LlamaLad7/MixinExtras/wiki).

House style:

- Name mixins **Target**Mixin and accessors **Target**Accessor. Mixins are package-private unless something outside needs them.
- Keep mixins small, and prefix injected members with the mod id: `unusual_furniture$...`.
- Registration is automatic: Fletching Table adds every `@Mixin` class to the mixin configs at build time, so never list mixins in the `*.mixins.json` files. Client-only ones go in `client/mixin/` and are annotated `@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)`, the rest go in `mixin/`.

## Documentation

- A class or method that other code relies on should say what it is for, and where it helps, why it exists and what it is not suitable for.
- Tricky implementation details deserve a comment.
- A brief description goes in the first paragraph; further paragraphs are separated by blank lines and start with `<p>`.

## Code formatting

Follow `.editorconfig` and the surrounding code:

- Tabs for Java indentation, two tabs for continued lines.
- Imports in the `.editorconfig` order, without wildcards in place of single classes.
- New line after `{` unless the block is empty, never before.
- No blank lines at the start or end of a block.
- Line length usually below 120 columns, sometimes more if it reads better.
- Use the block form, except for single-line `if` statements with a short condition and nothing else.
- Ternaries only on a single line.

## Testing

Verify your changes before submitting:

- `./gradlew buildAll` must pass.
- Run the game for each affected version and loader, and a dedicated server too.
- For new blocks, check placing, breaking, drops, the recipe and the creative tab.
- For renamed or changed content, open a world saved with the previous release.

## Adding a new Minecraft version or loader

Ask the maintainers first.

1. `settings.gradle.kts`: add a `match("1.x.y", "fabric", ...)` line.
2. `stonecutter.properties.toml`: add a `["1.x.y"]` section (`mod.mc_releases`, `mod.pack_format` where needed) and a `[<loader>."1.x.y"]` section (`mod.mc_compat`, `mod.loader_range`, `deps.*`).
3. Run `runDatagen` for the new Fabric version and commit its output.
4. Build with `./gradlew :1.x.y-<loader>:build`, then launch the game.

## Checklist before submitting a pull request

- `./gradlew buildAll` passes.
- Generated data is up to date for every version.
- You tested in the development environment (client and dedicated server) and described how in the PR body.
- User-facing changes have a line in `CHANGELOG-latest.md`.
- The diff is focused: no bulk reformatting of legacy code, no unrelated changes.
