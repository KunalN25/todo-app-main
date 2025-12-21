# Code Review Request — Android (Kotlin, Compose, Room)

## Context
This is a personal Android todo app built with:
- Kotlin
- Jetpack Compose
- Room (SQLite)
- Offline-only
- Single-user
- Minimal feature set

The app is intentionally simple and already functionally complete.

---

## Review Goals

Please review the code with the following priorities **in this order**:

1. **Correctness & Safety**
   - Proper use of coroutines
   - No main-thread database access
   - Correct state handling in Compose
   - Lifecycle-safe code

2. **Readability & Maintainability**
   - Clear naming (functions, variables, files)
   - Logical file and package structure
   - Small, focused composables
   - Minimal cognitive load when reading

3. **Redundancy & Simplification**
   - Identify duplicated logic
   - Suggest simple extractions where repetition exists
   - Remove unnecessary indirection or boilerplate

4. **Compose Best Practices**
   - Proper state hoisting
   - Correct use of `remember`, `rememberSaveable`
   - Avoid unnecessary recomposition
   - Stateless composables where possible

5. **Room / Data Layer Practices**
   - Clean DAO usage
   - Correct query definitions
   - Clear entity modeling
   - No premature abstraction

---

## Constraints (Very Important)

- ❌ Do NOT add new features
- ❌ Do NOT introduce new architectural layers
- ❌ Do NOT add repositories if they don’t already exist
- ❌ Do NOT suggest Clean Architecture, MVI, DI frameworks, etc.
- ❌ Do NOT rewrite large portions of code unless clearly necessary

This is a **review**, not a redesign.

---

## Output Format

Please structure the review as:

1. **High-level assessment** (what’s good / overall quality)
2. **Concrete improvement suggestions**, grouped by:
   - Readability
   - Redundancy
   - Compose usage
   - Data layer
3. **Specific code-level suggestions**
   - Reference file names and functions
   - Provide small, targeted changes only
4. **Optional cleanups**
   - Mark clearly as optional
   - Low risk / low effort improvements

---

## Success Criteria

A successful review:
- Improves clarity without changing behavior
- Reduces unnecessary complexity
- Keeps the app simple and usable
- Does not expand scope

Assume the app will be maintained by **one developer** and used daily.

Please proceed with the review.
