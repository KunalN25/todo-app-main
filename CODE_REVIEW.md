# Code Review — Android Todo App

## High-Level Assessment

**Overall Quality:** Good ✅

The codebase is clean, functional, and follows Android best practices. The structure is logical, naming is clear, and the app works as intended. The code is maintainable for a single developer.

**Strengths:**
- Clean separation between data layer (Room) and UI layer (Compose)
- All database operations are properly suspended
- Clear, descriptive naming throughout
- Simple, focused composables
- Good error handling with user feedback

**Areas for Improvement:**
- Database lifecycle management (potential memory leak)
- Redundant code patterns (toast functions, refresh mechanism)
- Could leverage Room Flow for reactive updates instead of manual refresh
- Some state management could be simplified

---

## Concrete Improvement Suggestions

### 1. Correctness & Safety

#### Issue: Database Not Closed
**File:** `MainActivity.kt`

The database is created in `onCreate()` but never closed. While Android will clean it up when the activity is destroyed, it's better practice to explicitly close it.

**Fix:**
```kotlin
override fun onDestroy() {
    super.onDestroy()
    if (::database.isInitialized) {
        database.close()
    }
}
```

#### Issue: Manual Refresh Pattern
**File:** `MainActivity.kt`, `TodoListScreen.kt`

Using `refreshKey` to trigger reloads is a workaround. Room supports `Flow` which provides automatic updates when data changes.

**Current approach:**
- `refreshKey` is incremented to trigger `LaunchedEffect`
- Manual `loadTodos()` calls after mutations

**Better approach:**
- Use Room's Flow support to observe data changes automatically
- This eliminates the need for manual refresh triggers

---

### 2. Readability & Maintainability

#### Issue: Nested Functions in Composable
**File:** `TodoListScreen.kt` (lines 67-109)

Functions like `showToast()`, `loadTodos()`, `toggleTodoCompletion()`, and `deleteTodo()` are defined inside the composable. While this works, it can make the composable harder to read.

**Suggestion:** Extract these to a separate class or move them outside the composable. However, since they use `scope` and `context`, keeping them inside is acceptable. Consider adding a comment explaining why they're nested.

#### Issue: Duplicate Toast Functions
**Files:** `TodoListScreen.kt` (line 67), `AddEditTodoSheet.kt` (line 57)

Both screens define identical `showToast()` functions.

**Fix:** Extract to a utility function or extension:
```kotlin
// In a utils file or at package level
fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
```

Then use: `context.showToast("message")`

---

### 3. Redundancy & Simplification

#### Issue: Repository is Mostly Pass-Through
**File:** `TodoRepository.kt`

The repository currently just wraps DAO calls. For this simple app, this is fine, but `toggleTodoCompletion()` adds value. The other methods could be removed if you want to call the DAO directly, but keeping the repository is reasonable for future extensibility.

**Verdict:** Keep as-is. The repository provides a clean abstraction even if it's thin.

#### Issue: Repeated Error Handling Pattern
**Files:** `TodoListScreen.kt`, `AddEditTodoSheet.kt`

The try-catch pattern with toast messages is repeated:
```kotlin
try {
    // operation
    showToast("Success message")
} catch (e: Exception) {
    showToast("Error: ${e.message}")
}
```

**Suggestion:** Create a helper extension:
```kotlin
suspend fun <T> CoroutineScope.safeCall(
    onSuccess: suspend () -> T,
    onError: (Exception) -> Unit = { /* default error handling */ }
): T? {
    return try {
        onSuccess()
    } catch (e: Exception) {
        onError(e)
        null
    }
}
```

**Note:** This is optional. The current pattern is clear and explicit.

---

### 4. Compose Best Practices

#### Issue: Using Flow Instead of Manual Refresh
**Files:** `TodoDao.kt`, `TodoRepository.kt`, `TodoListScreen.kt`

Room supports `Flow<List<T>>` which automatically emits when data changes. This eliminates the need for `refreshKey` and manual reloads.

**Current:**
```kotlin
@Query("SELECT * FROM todos WHERE completed = 0 ORDER BY created_at DESC")
suspend fun getPendingTodos(): List<TodoEntity>
```

**Better:**
```kotlin
@Query("SELECT * FROM todos WHERE completed = 0 ORDER BY created_at DESC")
fun getPendingTodos(): Flow<List<TodoEntity>>
```

Then in the composable:
```kotlin
val pendingTodos by repository.getPendingTodos()
    .collectAsState(initial = emptyList())
```

**Benefits:**
- Automatic updates when data changes
- No need for `refreshKey`
- No manual `loadTodos()` calls
- More reactive and idiomatic

#### Issue: State Hoisting
**File:** `MainActivity.kt` (lines 48-50)

The `showAddEditSheet` and `editingTodo` state are managed in `TodoApp` composable, which is good. However, the `refreshKey` state could be eliminated with Flow (see above).

#### Issue: Unnecessary State in AddEditTodoSheet
**File:** `AddEditTodoSheet.kt` (line 45)

`titleText` is initialized from `todo?.title` but also has a `LaunchedEffect` to update it. The `LaunchedEffect` is necessary because the composable might recompose with a different `todo` value, so this is correct.

---

### 5. Room / Data Layer Practices

#### Issue: Query Could Use Boolean Directly
**File:** `TodoDao.kt` (lines 20, 23)

The queries use `completed = 0` and `completed = 1` instead of `completed = :value`. While this works, using a parameter is more explicit:

```kotlin
@Query("SELECT * FROM todos WHERE completed = :isCompleted ORDER BY created_at DESC")
suspend fun getTodosByCompletion(isCompleted: Boolean): List<TodoEntity>
```

However, having separate methods (`getPendingTodos`, `getCompletedTodos`) is clearer for this use case, so the current approach is fine.

#### Issue: Entity Field Naming
**File:** `TodoEntity.kt` (lines 13-15)

Using `snake_case` for `created_at`, `updated_at`, `completed_at` is consistent with SQL conventions, which is fine. However, Kotlin convention is `camelCase`. Room supports both, so this is a style choice.

**Verdict:** Keep as-is. The naming is clear and consistent.

---

## Specific Code-Level Suggestions

### Priority 1: Use Room Flow (High Impact)

**Files to modify:**
1. `TodoDao.kt` - Change return types to `Flow<List<TodoEntity>>`
2. `TodoRepository.kt` - Change return types to `Flow<List<TodoEntity>>`
3. `TodoListScreen.kt` - Use `collectAsState()` instead of manual state + `LaunchedEffect`
4. `MainActivity.kt` - Remove `refreshKey` state

**Benefits:**
- Eliminates manual refresh logic
- Automatic UI updates when data changes
- More idiomatic Compose + Room pattern
- Reduces code complexity

### Priority 2: Close Database (Safety)

**File:** `MainActivity.kt`

Add `onDestroy()` to close the database:
```kotlin
override fun onDestroy() {
    super.onDestroy()
    if (::database.isInitialized) {
        database.close()
    }
}
```

### Priority 3: Extract Toast Helper (Code Deduplication)

**Files:** `TodoListScreen.kt`, `AddEditTodoSheet.kt`

Create a utility file or extension:
```kotlin
// Utils.kt
fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
```

Replace `showToast("message")` with `context.showToast("message")` in both files.

---

## Optional Cleanups

### 1. Remove Unused Imports
**File:** `TodoListScreen.kt` (line 51)

`ButtonDefaults` is imported but never used. Remove this import.

### 2. Simplify Error Messages
Consider a more user-friendly error message format:
```kotlin
showToast("Unable to load todos. Please try again.")
```
Instead of exposing exception messages to users.

### 3. Add Input Validation Helper
**File:** `AddEditTodoSheet.kt`

The validation logic (lines 49-51, 122-130) could be extracted:
```kotlin
fun validateTitle(title: String): ValidationResult {
    return when {
        title.isBlank() -> ValidationResult.Error("Title cannot be empty")
        title.length > 50 -> ValidationResult.Error("Title cannot exceed 50 characters")
        else -> ValidationResult.Success
    }
}
```

This is optional - the current inline validation is clear.

### 4. Consider Using `rememberSaveable` for Tab State
**File:** `TodoListScreen.kt` (line 61)

If you want the selected tab to persist across configuration changes:
```kotlin
var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
```

This is optional - losing tab state on rotation might be acceptable.

---

## Summary

The codebase is in good shape. The main improvements are:

1. **Use Room Flow** - This is the biggest win. It will simplify the code significantly and make it more reactive.
2. **Close the database** - Good practice for resource management.
3. **Extract toast helper** - Small cleanup to reduce duplication.

All other suggestions are optional and can be done incrementally. The app is functional and maintainable as-is.

---

## Implementation Priority

1. ✅ **High Priority:** Use Room Flow (simplifies architecture)
2. ✅ **High Priority:** Close database in `onDestroy()`
3. ⚠️ **Medium Priority:** Extract toast helper
4. ⚪ **Low Priority:** All optional cleanups

