# SmartBite – Smart Recipe & Meal Planner

![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-2.8.5%20%2B%20KSP-003B57?logo=sqlite&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20UDF-orange)
![Offline-First](https://img.shields.io/badge/Mode-Offline--First-brightgreen)

**SmartBite** là ứng dụng di động Android xây dựng theo kiến trúc **Offline-First**, hỗ trợ người dùng quản lý bữa ăn cá nhân một cách chủ động và khoa học. Ứng dụng tích hợp trọn vẹn chu trình từ gợi ý công thức theo nguyên liệu sẵn có, lưu trữ món yêu thích, lập thực đơn theo tuần, tự động tổng hợp danh sách đi chợ cho đến trực quan hóa chỉ số dinh dưỡng bằng biểu đồ.

---

## Mục lục

- [1. Tính năng chính](#1-tính-năng-chính)
- [2. Giao diện ứng dụng](#2-giao-diện-ứng-dụng)
- [3. Công nghệ sử dụng](#3-công-nghệ-sử-dụng)
- [4. Kiến trúc hệ thống](#4-kiến-trúc-hệ-thống)
- [5. Thiết kế cơ sở dữ liệu](#5-thiết-kế-cơ-sở-dữ-liệu)
- [6. Thuật toán cốt lõi](#6-thuật-toán-cốt-lõi)
- [7. Cài đặt và chạy dự án](#7-cài-đặt-và-chạy-dự-án)
- [8. Kiểm thử](#8-kiểm-thử)
- [9. Thành viên thực hiện](#9-thành-viên-thực-hiện)

---

## 1. Tính năng chính

- **Khám phá & Tìm món theo nguyên liệu sẵn có:** Tìm kiếm theo từ khóa, lọc theo danh mục (*Bữa sáng*, *Món chính*, *Healthy*, *Nấu nhanh*) và chọn nhiều nguyên liệu hiện có dạng Chip. Hệ thống tự động tính toán độ phù hợp (**Match Score**), sắp xếp kết quả tối ưu và chỉ rõ nguyên liệu đã có / còn thiếu trong trang chi tiết món.
- **Quản lý món ăn yêu thích:** Đánh dấu và lưu trữ bền vững các công thức yêu thích ngay trên thiết bị, đồng bộ trạng thái tức thì giữa các màn hình thông qua Kotlin `Flow`.
- **Lập thực đơn theo tuần (Weekly Meal Planner):** Sắp xếp lịch ăn uống 7 ngày (Thứ 2 – Chủ Nhật) với 3 khung bữa cố định (*Sáng*, *Trưa*, *Tối*), hỗ trợ điều chỉnh số khẩu phần (`servings`) và cập nhật tổng lượng Calo dự kiến theo từng ngày.
- **Danh sách đi chợ thông minh (Shopping List):** Tự động trích xuất nguyên liệu từ thực đơn tuần, nhân định lượng theo khẩu phần, cộng gộp các nguyên liệu trùng tên và đơn vị đo, phân nhóm theo khu vực mua sắm (*Rau củ*, *Thịt cá*, *Gia vị*, *Khác*), hỗ trợ đánh dấu đã mua và thêm mục thủ công.
- **Thống kê dinh dưỡng trực quan:** Hiển thị biểu đồ cột tổng lượng Calo từng ngày trong tuần kèm mục tiêu cá nhân (mặc định 2.000 kcal) và tổng hợp cơ cấu dinh dưỡng đa lượng (*Carbs*, *Protein*, *Fat*).
- **Vận hành hoàn toàn ngoại tuyến (Offline-First):** Toàn bộ dữ liệu công thức, lịch ăn và danh sách mua sắm được lưu trữ cục bộ bằng Room SQLite và tự động nạp bộ dữ liệu mẫu ngay lần khởi chạy đầu tiên.

---

## 2. Giao diện ứng dụng

| Khám phá & Lọc nguyên liệu | Chi tiết công thức | Thực đơn tuần | Đi chợ & Thống kê |
| :---: | :---: | :---: | :---: |
| *Updating...* | *Updating...* | *Updating...* | *Updating...* |

---

## 3. Công nghệ sử dụng

| Thành phần | Công nghệ / Thư viện | Phiên bản | Mục đích |
| :--- | :--- | :---: | :--- |
| **Ngôn ngữ** | Kotlin | `2.2.10` | Phát triển toàn bộ mã nguồn ứng dụng |
| **Giao diện (UI)** | Jetpack Compose & Material 3 | BOM `2026.02.01` | Xây dựng Declarative UI hiện đại theo chuẩn Material Design 3 |
| **Điều hướng** | Navigation Compose | `2.10.2` | Quản lý đồ thị màn hình, Bottom Navigation Bar và truyền tham số |
| **Kiến trúc & Vòng đời** | AndroidX Lifecycle / ViewModel | `2.11.1` | Triển khai MVVM và quan sát trạng thái an toàn theo vòng đời |
| **Cơ sở dữ liệu cục bộ** | Room Persistence Library | `2.8.5` | Lưu trữ quan hệ SQLite, hỗ trợ `Flow`, Foreign Keys và `@Transaction` |
| **Biên dịch Annotation** | KSP (Kotlin Symbol Processing) | `2.3.5` | Sinh mã nguồn Room tại thời điểm biên dịch |
| **Xử lý bất đồng bộ** | Kotlin Coroutines & Flow | `1.11.0` | Thực thi truy vấn nền trên `Dispatchers.IO` và luồng dữ liệu phản ứng |
| **Biểu đồ** | Vico (`compose-m3`) | `2.4.4` | Trực quan hóa biểu đồ Calo theo ngày đồng bộ Material 3 Theme |
| **Kiểm thử** | JUnit 4 & Coroutines Test | `4.13.2` / `1.11.0` | Kiểm thử đơn vị (Unit Test) cho các thuật toán nghiệp vụ |

---

## 4. Kiến trúc hệ thống

SmartBite áp dụng kiến trúc **MVVM (Model – View – ViewModel)** kết hợp **Unidirectional Data Flow (UDF)**, tách biệt rõ ràng giữa giao diện, logic nghiệp vụ và tầng lưu trữ dữ liệu:

```text
┌──────────────────────────────────────────────────────────────────────┐
│                       UI Layer (Jetpack Compose)                     │
│   DiscoverScreen  │  MealPlanScreen  │  ShoppingScreen  │  Stats     │
│         ▲                                                  │         │
│         │ StateFlow<UiState>                               ▼ Events  │
├─────────┴──────────────────────────────────────────────────┴─────────┤
│                       ViewModel Layer (MVVM)                         │
│   DiscoverViewModel  │  MealPlanViewModel  │  ShoppingVM │  StatsVM  │
│         ▲                                                  │         │
│         │ Flow / Domain Models                 suspend fun ▼         │
├─────────┴──────────────────────────────────────────────────┴─────────┤
│                    Domain Logic & Repository Layer                   │
│   RecipeRepository  │  MealPlanRepository  │  ShoppingRepository     │
│   IngredientMatcher │  ShoppingListAggregator │ NutritionCalculator  │
│         ▲                                                  │         │
│         │ Room Flow                           @Transaction ▼         │
├─────────┴──────────────────────────────────────────────────┴─────────┤
│                    Local Data Layer (Room + Assets)                  │
│     SmartBiteDatabase (DAOs, Entities)  ◄──  DatabaseSeeder (JSON)   │
└──────────────────────────────────────────────────────────────────────┘
```

### Cấu trúc gói mã nguồn (`com.smartbite.app`)

```text
app/src/
├── main/
│   ├── assets/
│   │   └── recipes_seed.json              # Bộ dữ liệu công thức nấu ăn chuẩn hóa nạp lần đầu
│   └── java/com/smartbite/app/
│       ├── data/
│       │   ├── local/
│       │   │   ├── database/              # SmartBiteDatabase, DatabaseSeeder
│       │   │   ├── entity/                # 5 Room Entities & các lớp quan hệ (RoomRelations)
│       │   │   └── dao/                   # RecipeDao, MealPlanDao, ShoppingDao
│       │   └── repository/                # RecipeRepository, MealPlanRepository, ShoppingRepository
│       ├── domain/
│       │   ├── model/                     # RecipeWithIngredients, MatchedRecipe, DailyNutrition, MacroSummary
│       │   └── logic/                     # IngredientMatcher, ShoppingListAggregator, NutritionCalculator
│       ├── ui/
│       │   ├── theme/                     # Color, Type, Theme (Material 3)
│       │   ├── navigation/                # Screen (6 routes), SmartBiteNavGraph
│       │   ├── components/                # RecipeCard, IngredientChip, EmptyStateView, ConfirmDialog
│       │   ├── discover/                  # DiscoverScreen, DiscoverViewModel, RecipeDetailScreen
│       │   ├── mealplan/                  # MealPlanScreen, MealPlanViewModel, PickRecipeScreen
│       │   ├── shopping/                  # ShoppingScreen, ShoppingViewModel
│       │   └── stats/                     # FavoritesAndStatsScreen, StatsViewModel, NutritionCharts
│       └── MainActivity.kt
└── test/java/com/smartbite/app/
    └── CoreLogicTest.kt                   # Unit Test cho tầng Domain Logic
```

### Đồ thị điều hướng (Navigation Graph)

| Route | Loại màn hình | Tham số | Chức năng |
| :--- | :--- | :--- | :--- |
| `discover` | Tab chính 1 | — | Tìm kiếm theo tên, lọc theo danh mục & Chip nguyên liệu |
| `meal_plan` | Tab chính 2 | — | Lịch thực đơn 7 ngày × 3 bữa, tổng Calo theo ngày |
| `shopping_list` | Tab chính 3 | — | Danh sách nguyên liệu gộp theo nhóm, đánh dấu đã mua, thêm thủ công |
| `favorites_stats` | Tab chính 4 | — | Danh sách món yêu thích và biểu đồ thống kê Calo / Macro |
| `recipe_detail/{recipeId}` | Màn hình phụ | `recipeId: Int` | Xem nguyên liệu, hướng dẫn nấu, dinh dưỡng, yêu thích & thêm vào lịch |
| `pick_recipe/{day}/{meal}` | Màn hình phụ | `day: Int`, `meal: String` | Chọn món ăn và số khẩu phần cho khung bữa chỉ định |

---

## 5. Thiết kế cơ sở dữ liệu

Cơ sở dữ liệu cục bộ (`smartbite.db`) được chuẩn hóa ở dạng quan hệ gồm **5 bảng thực thể**, giải quyết liên kết Nhiều–Nhiều giữa công thức và nguyên liệu nhằm đảm bảo độ chính xác cho thuật toán tìm kiếm và gộp định lượng:

| Bảng (`Entity`) | Khóa chính & Chỉ mục | Ràng buộc & Vai trò |
| :--- | :--- | :--- |
| **`recipes`** | PK: `recipeId`<br>Index: `category`, `isFavorite` | Lưu thông tin công thức, thời gian chế biến, chỉ số dinh dưỡng (`calories`, `protein`, `carbs`, `fat`), các bước nấu (`instructionsJson`) và trạng thái yêu thích. |
| **`ingredients`** | PK: `ingredientId`<br>Unique Index: `name` | Danh mục nguyên liệu chuẩn hóa theo 4 nhóm khu vực mua sắm (`Rau củ`, `Thịt cá`, `Gia vị`, `Khác`). |
| **`recipe_ingredients`** | Composite PK: `(recipeId, ingredientId)` | Bảng liên kết N–N lưu định lượng (`quantity`) và đơn vị đo chuẩn (`g`, `ml`, `quả`, `củ`, `nhánh`, `muỗng`). Bật `ON DELETE CASCADE`. |
| **`meal_plans`** | PK: `planId`<br>Index: `(dayOfWeek, mealType)` | Lưu kế hoạch ăn uống theo ngày (`1..7`), khung bữa (`BREAKFAST`, `LUNCH`, `DINNER`) và số khẩu phần (`servings`). FK tới `recipes` (`ON DELETE CASCADE`). |
| **`shopping_items`** | PK: `itemId`<br>Index: `category`, `isChecked` | Lưu danh sách nguyên liệu cần mua, phân biệt giữa mục tổng hợp tự động (`isManual = false`) và mục người dùng tự thêm (`isManual = true`). |

---

## 6. Thuật toán cốt lõi

### Tính độ phù hợp nguyên liệu (`IngredientMatcher`)
Gọi $S$ là tập mã nguyên liệu người dùng chọn và $R_i$ là tập mã nguyên liệu của công thức thứ $i$ (với $\vert{}R_i\vert{} > 0$). Số nguyên liệu trùng khớp là $M_i = \vert{}S \cap R_i\vert{}$:

$$\text{MatchScore}_i = \left(\frac{M_i}{\vert{}R_i\vert{}}\right) \times 100\%$$

- **Lọc:** Loại bỏ các công thức có $M_i = 0$.
- **Xếp hạng:** Sắp xếp giảm dần theo tỷ lệ khớp $\frac{M_i}{\vert{}R_i\vert{}}$; trường hợp đồng hạng sẽ ưu tiên công thức có **số nguyên liệu còn thiếu ($\vert{}R_i\vert{} - M_i$) ít hơn**, tiếp đến là **thời gian chế biến ngắn hơn**.

### Gộp định lượng danh sách đi chợ (`ShoppingListAggregator`)
1. Với mỗi mục thực đơn $p \in \text{meal\_plans}$ và từng nguyên liệu $k$ thuộc công thức đó, tính định lượng cần mua:
   $$\text{neededQty} = \text{quantity}_k \times \text{servings}_p$$
2. Chuẩn hóa khóa gom nhóm theo cặp `(ingredientName.trim().lowercase(), unit.trim().lowercase())` và cộng dồn tổng định lượng $\sum \text{neededQty}$. Các nguyên liệu có đơn vị không tương thích trực tiếp được tách riêng dòng để tránh sai lệch định lượng.
3. Thực thi cập nhật trong một `@Transaction` nguyên tử tại `ShoppingDao`: thay thế toàn bộ mục tổng hợp tự động (`isManual = false`) và bảo toàn nguyên vẹn các mục thêm thủ công (`isManual = true`).

---

## 7. Cài đặt và chạy dự án

### Yêu cầu hệ thống
- **Android Studio:** Phiên bản ổn định (Stable) hỗ trợ AGP `9.4.1` và Kotlin `2.2.10`.
- **JDK:** Java Development Kit **17**.
- **Thiết bị chạy thử:** Thiết bị Android thật hoặc Android Emulator chạy **Android 8.0 (API 26)** trở lên (khuyến nghị API 33/34).

### Các bước triển khai
1. Clone mã nguồn từ GitHub:
   ```bash
   git clone [https://github.com/ntnkhue/SmartBite.git](https://github.com/ntnkhue/SmartBite.git)
   cd SmartBite
   ```
2. Mở thư mục dự án bằng **Android Studio**.
3. Đảm bảo Gradle JDK đã được cấu hình sử dụng **JDK 17** (`Settings → Build, Execution, Deployment → Build Tools → Gradle`).
4. Đợi quá trình **Gradle Sync** tải thư viện hoàn tất.
5. Chọn thiết bị chạy thử và nhấn **Run** (`Shift + F10`) để cài đặt và khởi chạy ứng dụng.

---

## 8. Kiểm thử

### Chạy Unit Test cục bộ
Các thành phần logic nghiệp vụ thuần (`IngredientMatcher`, `ShoppingListAggregator`, `NutritionCalculator`) được tách độc lập khỏi Android Framework và kiểm thử tự động qua JUnit:

```bash
./gradlew testDebugUnitTest
```

### Bộ kịch bản kiểm thử nghiệm thu (Acceptance Test Cases)

| Mã TC | Kịch bản kiểm thử | Kết quả kỳ vọng |
| :---: | :--- | :--- |
| **TC-01** | Chọn các nguyên liệu sẵn có tại màn hình Khám phá | Chỉ hiển thị công thức có ít nhất 1 nguyên liệu khớp; xếp hạng giảm dần theo `Match Score` và hiển thị rõ tỷ lệ khớp. |
| **TC-02** | Đánh dấu yêu thích món ăn, tắt hẳn ứng dụng (Force Stop) rồi mở lại | Trạng thái yêu thích được bảo toàn và món ăn hiển thị đầy đủ tại tab Yêu thích. |
| **TC-03** | Thêm 2 món dùng chung nguyên liệu vào lịch tuần với các số khẩu phần khác nhau, sau đó tạo Shopping List | Nguyên liệu cùng tên và cùng đơn vị được nhân khẩu phần và cộng gộp thành một dòng duy nhất. |
| **TC-04** | Thêm nguyên liệu thủ công vào Shopping List, đổi thực đơn tuần rồi tạo lại Shopping List | Nguyên liệu từ thực đơn được cập nhật lại chính xác; mục thêm thủ công vẫn được giữ nguyên. |
| **TC-05** | Đánh dấu đã mua nguyên liệu trong danh sách đi chợ | Nguyên liệu hiển thị gạch ngang, tự động di chuyển xuống cuối danh sách và lưu bền vững trạng thái. |
| **TC-06** | Thay đổi danh sách bữa ăn trong tuần và kiểm tra màn hình Thống kê | Biểu đồ cột Calo 7 ngày và cơ cấu Macro cập nhật chính xác tức thì theo dữ liệu thực đơn. |

---

## 9. Thành viên thực hiện
