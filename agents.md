Project Rules


 Where to Write Code

 com.example.pet.screens — all app screens (each screen in a separate .kt file).
 com.example.pet.components — all smaller and reusable UI elements (buttons, cards, input fields, dialogs, bars).
 MainActivity.kt — only app entry point (onCreate), theme setup, and navigation. Writing screens or UI components here is prohibited.

 Code Requirements

 No duplicates: before creating a new UI component, check the components folder and reuse existing elements.
 Navigation: always connect every new screen from screens to the navigation in MainActivity.kt.
 File size: avoid large files (over 300–400 lines) — split them into smaller components inside components.
 Style: maintain the current design, colors, and typography of the project.