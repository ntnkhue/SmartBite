# SmartBite – Agent Rules
## 1. Tech Stack & Scope
- Language & UI: Kotlin, Jetpack Compose (Material 3), Navigation Compose, Coil Compose, Vico Charts.
- Architecture: MVVM + Repository Pattern + Room Database (Offline-First).
- Out-of-Scope: KHÔNG tạo Dark Mode, KHÔNG bật Material You `dynamicColor`, KHÔNG tạo màn hình Login/SignUp/Forgot Password, KHÔNG gọi API mạng.
- Language UI: Tiếng Việt theo đúng text trong thiết kế Figma.

## 2. Design System Tokens
- Cấm hardcode mã màu Hex hoặc font trực tiếp trong Screen/Component
- UI Rules: Luôn sử dụng màu từ `MaterialTheme.colorScheme` và font từ `MaterialTheme.typography` trong `ui/theme/`. Không hardcode mã màu Hex trong Screen.

## 3. Coding & Architecture Rules
- Tách mỗi màn hình làm 2 hàm theo chuẩn State Hoisting:
  - `XxxRoute(viewModel, onNavigate...)`: đọc `StateFlow` và truyền xuống.
  - `XxxScreen(uiState, onEvent...)`: thuần UI, dễ viết `@Preview`.
- Cấm gọi Room DAO trực tiếp từ Composable.
- Mọi Component và Screen đều phải có `@Preview(showBackground = true, backgroundColor = 0xFFFFFDF9)` bọc trong `SmartBiteTheme`.

## 4. Git & Verification Workflow
- Trước khi chỉnh sửa, luôn chạy `git status` và `git diff` để nắm thay đổi mới nhất.
- Chỉ sửa đúng các file trong phạm vi được giao, không tự ý refactor hay format các file khác.
- Sau khi hoàn thành, luôn chạy `./gradlew compileDebugKotlin` để đảm bảo biên dịch thành công không lỗi.