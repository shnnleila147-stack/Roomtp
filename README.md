Main Steps

1. Setup

- Add libraries in `build.gradle.kts`
- Create 3 main files:
    - `User.kt` (Entity)
    - `UserDao.kt` (DAO)
    - `AppDatabase.kt` (Database)

Problems & Solutions

Problem 1:

Error: `Unresolved reference: lifecycleScope`
Solution: Add `implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")`

Problem 2:

Error: `Cannot access database on main thread`
Solution: Use `suspend` and `Coroutines`

Result

We created an app that can:

-  Add users
-  Show users
-  Delete users


SAhnoun leila 
Benhenni fadwa
