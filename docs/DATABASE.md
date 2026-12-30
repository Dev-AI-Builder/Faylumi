# Database Schema Overview

- **Engine:** Room / SQLite (`faylumi.db`, `version = 1`, `exportSchema = true`).
- **Primary Keys:** `String` UUIDs for collision-free backup merge and local sharing.
- **Dates & Money:** UTC epoch ms (`Long`) for instants, ISO-8601 `yyyy-MM-dd` (`String`) for calendar dates, and minor integer units (`amountMinor: Long`) for money.
- **Media:** Stored as relative filenames inside app-private storage (validated against path traversal), never as large BLOBs.
- **Entities (32):** Categories, Tags, LifeCards, LifeCardSections, ChecklistItems, LifeCardTagCrossRef, Notes, NoteTagCrossRef, Tasks, Reminders, Routines, RoutineSteps, HouseholdItems, Warranties, MaintenanceTasks, ShoppingLists, ShoppingListItems, Expenses, Income, Budgets, SavingsGoals, Flashcards, Quizzes, QuizQuestions, Vocabulary, StudySessions, TravelPlans, TravelChecklistItems, SafetyContacts, SafetyInfo, Templates, TemplateBlocks.
- **No destructive fallback:** Production database updates must ship tested Room `Migration` objects.
