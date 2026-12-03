# Project architecture guideline

The app currently uses the base package `com.kbzbank.internshipproj`. Add data-layer code under `app/src/main/java/com/kbzbank/internshipproj/data/` as features are implemented. The directories below describe responsibilities; create a package when it has code to hold.

```text
app/src/main/java/com/kbzbank/internshipproj/
├── data/
│   ├── remote/       # Network clients and remote data sources
│   ├── local/        # On-device storage and local data sources
│   ├── dto/          # Shapes used at the network/storage boundary
│   ├── mapper/       # Conversion between data shapes and app models
│   └── repository/   # Implementations that coordinate data sources
└── ui/               # Compose screens and presentation state
```

## Package responsibilities

| Package | Put here | Keep out |
| --- | --- | --- |
| `data/remote` | API interfaces, HTTP client configuration, request execution, remote data sources | Compose state and UI formatting |
| `data/local` | Database entities and DAOs, preferences, file storage, local data sources | Network calls and screen logic |
| `data/dto` | Request/response models and other serialized transport shapes | Business rules and UI models |
| `data/mapper` | Explicit conversions such as `UserDto.toUser()` and `UserEntity.toUser()` | Network calls, database access, and hidden I/O |
| `data/repository` | Repository implementations that select and coordinate remote/local sources, caching, and refresh behavior | Compose components and direct UI state management |

Use feature subpackages if a package becomes crowded, for example `data/remote/user/` and `data/local/user/`. Name classes for their role (`UserRemoteDataSource`, `UserDao`, `UserDto`, `UserMapper`, `UserRepositoryImpl`), not just their layer.

## Dependency and data flow

```text
UI / ViewModel → repository → remote or local source
                            ↓
                       DTO / entity → mapper → app model
```

- UI code calls a repository and works with app models; it does not access API clients, DAOs, DTOs, or entities directly.
- A repository owns the source-of-truth decision: when to fetch, what to cache, and what to return when offline. Keep that policy in one place per feature.
- Remote and local sources only read or write their own source. They do not call each other.
- Map at the boundary before returning data to the UI. Keep API and database schemas free to change without forcing screen changes.
- When a separate `domain/` layer is added, put repository contracts and app models there. Keep concrete repository implementations in `data/repository/`. Until then, use a dedicated model package outside `data/dto` for models consumed by the UI.

## Example feature path

For a user profile, `UserApi` and `UserRemoteDataSource` fetch a `UserDto`; `UserDao` stores a `UserEntity`; mappers convert each to a `User` app model. `UserRepositoryImpl` coordinates refresh and cache reads, then exposes `User` to the ViewModel. The ViewModel turns that result into screen state for Compose.

Keep data operations off the main thread using the concurrency support of the chosen network/database libraries. Represent loading, empty, and failure states at the presentation boundary; do not make a DTO double as a UI state. Add tests for mapping rules and repository source-selection behavior when those features are implemented.
