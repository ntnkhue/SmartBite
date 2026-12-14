# SmartBite – Smart Recipe & Meal Planner

**SmartBite** là ứng dụng Android lập thực đơn và gợi ý món ăn theo kiến trúc **Offline-First**, hoạt động hoàn toàn cục bộ trên thiết bị (không yêu cầu đăng nhập, không phụ thuộc kết nối mạng). Giao diện sử dụng **Material 3 Light Mode** cố định cùng bộ dữ liệu **40 công thức nấu ăn nạp sẵn**, hỗ trợ trọn vẹn chu trình: tìm món theo nguyên liệu sẵn có → lập thực đơn tuần → tự động tổng hợp danh sách đi chợ → theo dõi dinh dưỡng bằng biểu đồ.

---

## 1. Tính năng chính

- **40 công thức nấu ăn sẵn có (Offline-First):** Tự động khởi tạo dữ liệu vào Room SQLite từ `recipes_seed.json` ở lần mở đầu tiên, gồm **4 danh mục**: *Bữa sáng* (9 món), *Món chính* (12 món), *Healthy* (10 món) và *Nấu nhanh* (9 món).
- **Khám phá & Gợi ý theo nguyên liệu (`Match Score`):** Tìm kiếm theo tên, lọc theo danh mục và chọn nhiều nguyên liệu sẵn có dạng Chip (`SelectedIngredientsStore`). Hệ thống tính tỷ lệ khớp, ưu tiên món thiếu ít nguyên liệu và nấu nhanh hơn, đồng thời đánh dấu rõ nguyên liệu đã có / còn thiếu ở màn hình chi tiết.
- **Lập thực đơn tuần (Weekly Meal Planner):** Quản lý lịch ăn 7 ngày (Thứ 2 – Chủ Nhật) × 3 bữa (*Sáng*, *Trưa*, *Tối*), hỗ trợ thêm mới, đổi món (`replacePlanId`), tùy chỉnh số khẩu phần (`servings`) và cập nhật tổng Calo từng ngày tức thì.
- **Danh sách đi chợ thông minh (Shopping List):** Tự động trích xuất nguyên liệu từ thực đơn tuần, nhân theo số khẩu phần, chuẩn hóa tên/đơn vị để cộng gộp và phân nhóm theo 4 khu vực mua sắm (*Rau củ*, *Thịt cá*, *Gia vị*, *Khác*). Hỗ trợ đánh dấu đã mua, thêm mục thủ công và bảo toàn mục thủ công khi tạo lại danh sách.
- **Yêu thích & Thống kê dinh dưỡng:** Lưu danh sách món yêu thích đồng bộ qua Kotlin `Flow`; trực quan hóa biểu đồ cột Calo 7 ngày (**Vico**) kèm đường mục tiêu ngày tùy chỉnh (`UserPreferences`, mặc định 2.000 kcal) và biểu đồ Donut cơ cấu đa lượng (*Carbs*, *Protein*, *Fat*).
- **Giao diện Light Mode nhất quán:** Thiết kế theo chuẩn Material 3 Light Mode (`#FFFDF9` nền sáng, `#FD5D69` màu chủ đạo, font *Roboto* & *Montserrat*), tắt Dark Mode và Dynamic Color để giữ đồng nhất bộ nhận diện.

---

## 2. Giao diện ứng dụng (4 tab chính)

> Đặt ảnh chụp màn hình vào thư mục `docs/screenshots/` theo đúng tên tệp bên dưới (hoặc thay đường dẫn ảnh trực tiếp).

| 1. Khám phá (`Discover`) | 2. Thực đơn (`Meal Plan`) | 3. Đi chợ (`Shopping`) | 4. Yêu thích & Thống kê (`Stats`) |
| :---: | :---: | :---: | :---: |
| ![Khám phá](docs/screenshots/tab_1_discover.png) | ![Thực đơn](docs/screenshots/tab_2_meal_plan.png) | ![Đi chợ](docs/screenshots/tab_3_shopping.png) | ![Yêu thích & Thống kê](docs/screenshots/tab_4_favorites_stats.png) |
| *Tìm kiếm, lọc danh mục & chọn Chip nguyên liệu* | *Lịch ăn 7 ngày × 3 bữa & tổng Calo ngày* | *Gộp định lượng theo nhóm & thêm thủ công* | *Món yêu thích, biểu đồ Calo Vico & Macro* |

---

## 3. Công nghệ sử dụng

| Thành phần | Công nghệ / Thư viện | Phiên bản | Vai trò |
| :--- | :--- | :---: | :--- |
| **Ngôn ngữ** | Kotlin | `2.2.10` | Toàn bộ mã nguồn ứng dụng & Unit Test |
| **Giao diện (UI)** | Jetpack Compose & Material 3 (Light Mode) | BOM `2026.02.01` | Declarative UI, State Hoisting (`Route` / `Screen`) |
| **Điều hướng** | Navigation Compose | `2.10.2` | Quản lý 4 tab chính & 2 màn hình phụ |
| **Kiến trúc & Vòng đời** | AndroidX Lifecycle / ViewModel | `2.11.1` | Triển khai MVVM & `StateFlow` an toàn vòng đời |
| **Cơ sở dữ liệu** | Room Persistence Library + KSP | `2.8.5` / `2.3.5` | Lưu trữ SQLite cục bộ, `Flow`, Foreign Keys & `@Transaction` |
| **Bất đồng bộ** | Kotlin Coroutines & Flow | `1.11.0` | Xử lý tác vụ nền & luồng dữ liệu phản ứng |
| **Biểu đồ** | Vico (`compose-m3`) | `2.4.4` | Biểu đồ cột Calo theo ngày kèm đường mục tiêu |
| **Kiểm thử** | JUnit 4 & `kotlinx-coroutines-test` | `4.13.2` / `1.11.0` | Unit Test cho tầng Domain Logic & Repository |

---

## 4. Kiến trúc hệ thống & Cấu trúc dự án

SmartBite áp dụng **MVVM + Repository Pattern + Manual DI (`AppContainer`)** theo luồng dữ liệu một chiều (**Unidirectional Data Flow**), tách mỗi màn hình thành `XxxRoute` (đọc `StateFlow`) và `XxxScreen` (thuần UI, hỗ trợ `@Preview`).

```text
UI Layer (Compose Screens - Light Mode)
   ▲ StateFlow<UiState>          │ User Events ▼
ViewModel Layer (6 ViewModels qua SmartBiteViewModelFactory)
   ▲ Flow / Domain Models        │ suspend fun ▼
Domain Logic & Repository Layer
   • Repositories: RecipeRepository, MealPlanRepository, ShoppingRepository
   • Domain Logic: IngredientMatcher, ShoppingListAggregator, NutritionCalculator
   ▲ Room Flow / StateFlow       │ @Transaction / Prefs ▼
Local Data Layer
   • SmartBiteDatabase (Room v2: 5 Entities, 3 DAOs) ◄── DatabaseSeeder (40 món JSON)
   • UserPreferences (SharedPreferences) & SelectedIngredientsStore
```

### Cấu trúc mã nguồn (`app/src/`)

```text
app/src/
├── main/
│   ├── assets/
│   │   └── recipes_seed.json                  # Bộ dữ liệu 40 công thức nạp sẵn lần đầu
│   └── java/com/smartbite/app/
│       ├── MainActivity.kt                    # Khởi chạy DatabaseSeeder & SmartBiteNavGraph
│       ├── SmartBiteApplication.kt            # Khởi tạo AppContainer toàn ứng dụng
│       ├── data/
│       │   ├── local/
│       │   │   ├── UserPreferences.kt         # Lưu mục tiêu Calo ngày (mặc định 2.000 kcal)
│       │   │   ├── dao/                       # RecipeDao, MealPlanDao, ShoppingDao
│       │   │   ├── database/                  # SmartBiteDatabase (v2), DatabaseSeeder
│       │   │   └── entity/                    # 5 Entities & RoomRelations
│       │   └── repository/                    # RecipeRepository, MealPlanRepository, ShoppingRepository
│       ├── di/
│       │   ├── AppContainer.kt                # Manual Dependency Injection container
│       │   ├── SmartBiteViewModelFactory.kt   # Factory khởi tạo 6 ViewModel
│       │   └── SelectedIngredientsStore.kt    # Chia sẻ tập nguyên liệu đang chọn giữa các màn hình
│       ├── domain/
│       │   ├── logic/                         # IngredientMatcher, ShoppingListAggregator, NutritionCalculator
│       │   └── model/                         # DomainModels, RecipeWithIngredients
│       ├── ui/
│       │   ├── theme/                         # Color, Type, Theme (Light Mode cố định), ThemePreview
│       │   ├── components/                    # SmartBiteBottomBar, RecipeCards, Buttons, Inputs, Dialog, EmptyState
│       │   ├── navigation/                    # Screen (6 routes), SmartBiteNavGraph
│       │   ├── discover/                      # DiscoverScreen/VM, RecipeDetailScreen/VM
│       │   ├── mealplan/                      # MealPlanScreen/VM, PickRecipeScreen/VM
│       │   ├── shopping/                      # ShoppingScreen/VM
│       │   └── stats/                         # FavoritesAndStatsScreen, StatsViewModel, NutritionCharts
│       └── util/
│           └── SmartBiteFormatters.kt         # Định dạng ngày, định lượng, tỷ lệ Macro
└── test/java/com/smartbite/app/
    ├── IngredientMatcherTest.kt               # Unit Test chấm điểm & xếp hạng Match Score
    ├── NutritionCalculatorTest.kt             # Unit Test tính Calo 7 ngày & tổng hợp Macro
    └── ShoppingListAggregatorTest.kt          # Unit Test gộp nguyên liệu & bảo toàn mục thủ công
```

### Đồ thị điều hướng (Navigation Graph)

| Route | Loại | Tham số | Chức năng |
| :--- | :--- | :--- | :--- |
| `discover` | Tab chính 1 | — | Tìm kiếm món, lọc danh mục & chọn Chip nguyên liệu |
| `meal_plan` | Tab chính 2 | — | Thực đơn 7 ngày × 3 bữa, điều chỉnh khẩu phần & tạo danh sách đi chợ |
| `shopping_list` | Tab chính 3 | — | Danh sách nguyên liệu theo nhóm mua sắm, đánh dấu đã mua, thêm thủ công |
| `favorites_stats` | Tab chính 4 | — | Danh sách món yêu thích, biểu đồ Calo 7 ngày & cơ cấu Macro |
| `recipe_detail/{recipeId}` | Màn hình phụ | `recipeId: Int` | Chi tiết nguyên liệu (đã có / còn thiếu), bước nấu, dinh dưỡng & thêm vào lịch |
| `pick_recipe/{day}/{meal}?replacePlanId={replacePlanId}` | Màn hình phụ | `day: Int`, `meal: String`, `replacePlanId: Int?` | Chọn món & số khẩu phần để thêm mới hoặc thay thế bữa ăn |

---

## 5. Cơ sở dữ liệu & Thuật toán cốt lõi

### Cơ sở dữ liệu Room (`smartbite.db`, version `2`)
Gồm **5 bảng quan hệ**:
- `recipes` (*PK: `recipeId`*, index `category`, `isFavorite`): thông tin món, thời gian nấu, Calo/Macro, bước nấu JSON và trạng thái yêu thích.
- `ingredients` (*PK: `ingredientId`*, unique index `name`): danh mục nguyên liệu phân theo 4 nhóm mua sắm (*Rau củ*, *Thịt cá*, *Gia vị*, *Khác*).
- `recipe_ingredients` (*Composite PK: `(recipeId, ingredientId)`*, `ON DELETE CASCADE`): bảng liên kết N–N lưu định lượng và đơn vị đo.
- `meal_plans` (*PK: `planId`*, index `(dayOfWeek, mealType)`, `ON DELETE CASCADE`): kế hoạch bữa ăn theo ngày (`1..7`), khung bữa (`BREAKFAST`, `LUNCH`, `DINNER`) và `servings`.
- `shopping_items` (*PK: `itemId`*, index `category`, `isChecked`): nguyên liệu cần mua, phân biệt mục tự động (`isManual = false`) và mục thủ công (`isManual = true`).

### Thuật toán nghiệp vụ (`domain/logic/`)
- **`IngredientMatcher`:** Tính độ khớp $\text{MatchScore}_i = \left(\frac{\vert S \cap R_i \vert}{\vert R_i \vert}\right) \times 100\%$, loại bỏ công thức không khớp nguyên liệu nào, sau đó xếp hạng giảm dần theo tỷ lệ khớp → ưu tiên số nguyên liệu còn thiếu ít hơn → thời gian nấu ngắn hơn.
- **`ShoppingListAggregator`:** Nhân định lượng theo số khẩu phần (`quantity × servings`), chuẩn hóa khóa `(name.trim().lowercase(), unit.trim().lowercase())` để cộng gộp cùng đơn vị và giữ tách dòng khi khác đơn vị; cập nhật qua `@Transaction` để thay thế mục tự động nhưng bảo toàn mục thủ công.
- **`NutritionCalculator`:** Luôn trả về đủ 7 ngày trong tuần (Thứ 2 – Chủ Nhật), cộng dồn Calo và Macro nhân theo `servings` từng bữa.

---

## 6. Hướng dẫn Build & Chạy Unit Test

### Yêu cầu môi trường
- **Android Studio** (Stable) hỗ trợ **AGP `9.4.1`** và **Kotlin `2.2.10`**.
- **JDK 17** (`Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK`).
- **Android SDK:** `minSdk = 26` (Android 8.0+), `compileSdk = 37`, `targetSdk = 37`.

### Clone & Chạy bằng Android Studio
```bash
git clone https://github.com/ntnkhue/SmartBite.git
cd SmartBite
```
1. Mở thư mục `SmartBite` bằng **Android Studio** và chờ **Gradle Sync** hoàn tất.
2. Chọn Android Emulator hoặc thiết bị thật (Android 8.0 trở lên) rồi nhấn **Run** (`Shift + F10`).

### Build & Kiểm thử bằng dòng lệnh (Gradle)

> Trên **Windows (PowerShell / CMD)**, thay `./gradlew` bằng `.\gradlew.bat`.

- **Kiểm tra biên dịch Kotlin (Debug):**
  ```bash
  ./gradlew compileDebugKotlin
  ```
- **Build tệp APK Debug:**
  ```bash
  ./gradlew assembleDebug
  ```
  APK đầu ra được lưu tại `app/build/outputs/apk/debug/app-debug.apk`.
- **Chạy toàn bộ Unit Test cục bộ (JVM):**
  ```bash
  ./gradlew testDebugUnitTest
  ```
  Bao gồm 3 bộ kiểm thử chính:
  - `IngredientMatcherTest`: kiểm tra lọc, tính `Match Score` và quy tắc phá đồng hạng (thiếu ít nguyên liệu hơn, nấu nhanh hơn).
  - `NutritionCalculatorTest`: kiểm tra chuẩn hóa 7 ngày, nhân khẩu phần và tổng hợp Macro tuần.
  - `ShoppingListAggregatorTest`: kiểm tra cộng gộp nguyên liệu (TC-03), tách khác đơn vị và tái tạo danh sách bảo toàn mục thủ công (TC-04).

---

## 7. Thành viên nhóm

| STT | Họ và tên | GitHub / Git | MSSV | Vai trò phụ trách |
| :-: | :--- | :--- | :---: | :--- |
| 1 | **Nguyễn Thế Ngọc Khuê** | `@ntnkhue` | *Cập nhật* | Kiến trúc MVVM & DI, Domain Logic, Repositories, ViewModels, Wiring & Unit Test |
| 2 | **Phạm Thu Quỳnh** | `ptquynh0811` | *Cập nhật* | Thiết kế UI/UX, Material 3 Theme, Components, 6 màn hình Compose & Biểu đồ Vico |
| 3 | **Lê Hồng Hải** | `hailee` | *Cập nhật* | Khởi tạo dự án, cấu hình Gradle/KSP, Room Entities, DAOs, `DatabaseSeeder` & dữ liệu công thức |
