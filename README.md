# ToDoListOOPProject
#  Smart To-Do List — Java Swing Desktop Application

A full-featured, object-oriented **To-Do List Desktop Application** built with **Java Swing** and **Core Java**. Designed in a clean single-file architecture (`ToDoSwingApp.java`), it combines an event-driven graphical user interface, custom list cell rendering, live search and filtering, priority management, keyboard shortcuts, and automatic local file persistence.


# Key Features

-   Add Tasks with Priority:** Create tasks with `HIGH`, `MEDIUM`, or `LOW` priority levels via the input field (`Enter` key or `+ Add Task` button).
-   Custom Styled Task Rows:** Color-coded priority badges (`HIGH` red, `MEDIUM` orange, `LOW` blue), completion tags (`[Todo]` / `[Done]`), creation timestamps, and automatic **strikethrough** styling on completed tasks.
-  Live Search & Status Filtering:** Instant real-time search using `DocumentListener` combined with `All`, `Pending`, and `Completed` filters.
-  Edit Tasks:** Update both task description and priority through an interactive edit modal dialog.
-  Toggle Completion:** Mark tasks Done/Undone via button click or by **double-clicking** any task row.
- Safe Deletion & Cleanup:** Delete individual tasks (with confirmation dialog) via button or the **`Delete` key**, and bulk-clear all completed tasks.
-   Automatic Local Persistence:** Automatically saves and loads all tasks from `todo_tasks.txt` in UTF-8 format—tasks persist across application restarts.
-  Live Statistics Bar:** Real-time counter showing `Total`, `Completed`, `Pending`, and currently `Showing` tasks.

---

#  Project Structure

```text
todo-list-swing-app/
├── README.md
├── todo_tasks.txt                         # Auto-generated at runtime for task persistence
└── src/
    └── miniProjects/
        └── todoListApp/
            └── ToDoSwingApp.java          # Complete single-file OOP + Swing application
