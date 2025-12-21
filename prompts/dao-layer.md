# Cursor Task — Room Entity, DAO, Repository (Minimal)

## Context
This is an Android app written in Kotlin using Jetpack Compose.
The app is offline-only and uses SQLite via Room.
Room dependencies are already added.

The app is intentionally simple.
Do NOT over-architect.

---

## Requirements

### Data Model
Create a Room entity for a Todo with the following fields:

- id: Long (Primary Key, auto-generated)
- title: String (non-null)
- description: String? (nullable)
- completed: Boolean (default false)
- created_at: timestamp
- updated_at: timestamp
- completed_at: timestamp


---

## Tasks

### 1. Entity
Create a `Todo` Room entity:
- Table name: `todos`
- Use proper Room annotations

---

### 2. DAO
Create `TodoDao` with the following suspend functions:

- insert(todo: TodoEntity): Long
- update(todo: TodoEntity)
- delete(todo: TodoEntity)

Queries:
- getPendingTodos():
  - completed = false
  - order by created_at DESC

- getCompletedTodos():
  - completed = true
  - order by completed_at DESC



---

### 3. Database
In `AppDatabase`:
- Abstract class extending RoomDatabase
- Register `Todo`
- Expose `TodoDao`
- Database name: `todo_app_db`
- Version: 1

---

## Constraints (Important)

- Do NOT add ViewModels
- Do NOT modify UI
- Do NOT add test code
- Do NOT add relations (no categories, no subtasks yet)
- Keep everything explicit and boring

---

## Output Expectations

- Show all new files and where they should live
- Use idiomatic Kotlin
- Keep code readable and minimal

The goal is only to set up Room cleanly so it can be used by the UI later.
