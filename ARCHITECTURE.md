# Project architecture guideline

The app uses the base package `com.kbzbank.internshipproj`. Add feature code to the packages below as it is implemented. Empty packages are kept with `.gitkeep` files until they contain Kotlin code.

```text
app/src/main/java/com/kbzbank/internshipproj/
├── data/
│   ├── remote/       # Network clients and remote data sources
│   ├── local/        # On-device storage and local data sources
│   ├── dto/          # Shapes used at the network/storage boundary
│   ├── mapper/       # Conversion between data shapes and app models
│   └── repository/   # Implementations that coordinate data sources
├── domain/
│   ├── model/        # App models independent of data sources and UI
│   ├── repository/   # Repository contracts used by use cases
│   └── usecase/      # Individual app actions and business rules
├── presentation/     # Compose screens, ViewModels, and theme
└── di/               # Dependency wiring at the app boundary
```

## Package responsibilities

| Package | Put here | Keep out |
| --- | --- | --- |
| `data/remote` | API interfaces, HTTP client configuration, request execution, remote data sources | Compose state and UI formatting |
| `data/local` | Database entities and DAOs, preferences, file storage, local data sources | Network calls and screen logic |
| `data/dto` | Request/response models and other serialized transport shapes | Business rules and UI models |
| `data/mapper` | Explicit conversions such as `UserDto.toUser()` and `UserEntity.toUser()` | Network calls, database access, and hidden I/O |
| `data/repository` | Repository implementations that select and coordinate remote/local sources, caching, and refresh behavior | Compose components and direct UI state management |
| `domain/model` | Models and value types used by app features | DTOs, database entities, Compose state, and Android framework types |
| `domain/repository` | Repository interfaces expressed in domain models | API, database, and caching implementation details |
| `domain/usecase` | One focused action per use case, using domain repository contracts and models | Android framework, Compose state, DTOs, and storage details |
| `presentation` | Compose screens, ViewModels, screen state, navigation, and theme | Direct API or database access and DTOs |
| `di` | Construction and binding of data implementations, domain use cases, and presentation dependencies | Business rules and screen behavior |

Use feature subpackages if a package becomes crowded, for example `data/remote/user/` and `data/local/user/`. Name classes for their role (`UserRemoteDataSource`, `UserDao`, `UserDto`, `UserMapper`, `UserRepositoryImpl`), not just their layer.

## Dependency and data flow

```text
presentation/ViewModel → domain/usecase → domain/repository contract
                                         ↑ implemented by
                                  data/repository → remote or local source
                                                       ↓
                                                DTO / entity → mapper → domain/model
```

- Presentation code calls use cases and works with `domain/model` types; it does not access API clients, DAOs, DTOs, or entities directly.
- A use case coordinates one app action and its business rules through `domain/repository` contracts. Keep presentation state and data-source decisions out of it.
- `domain/` has no dependency on `data/`, `presentation/`, or `di/`. Data implementations depend on domain contracts and models.
- `di/` assembles concrete dependencies at the app boundary. Add a DI framework only when the app needs one; the package does not require a specific library.
- A repository owns the source-of-truth decision: when to fetch, what to cache, and what to return when offline. Keep that policy in one place per feature.
- Remote and local sources only read or write their own source. They do not call each other.
- Map at the boundary before returning data to the UI. Keep API and database schemas free to change without forcing screen changes.
- Keep concrete repository implementations in `data/repository/` and their contracts in `domain/repository/`.

## Example feature path

For a user profile, `UserApi` and `UserRemoteDataSource` fetch a `UserDto`; `UserDao` stores a `UserEntity`; mappers convert each to a `User` in `domain/model`. `UserRepository` in `domain/repository` defines the available operations. `UserRepositoryImpl` in `data/repository` implements that contract, coordinates refresh and cache reads, and returns `User`. `GetUserProfileUseCase` calls the contract and applies any profile-specific rules. The ViewModel calls the use case and turns its result into screen state for Compose.

Keep data operations off the main thread using the concurrency support of the chosen network/database libraries. Represent loading, empty, and failure states at the presentation boundary; do not make a DTO double as a UI state. Add tests for mapping rules and repository source-selection behavior when those features are implemented.
