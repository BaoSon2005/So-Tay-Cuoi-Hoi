# Sổ Tay Cưới Hỏi Việt Nam

> Ứng dụng Android native hỗ trợ các cặp đôi lên kế hoạch, theo dõi tiến độ, quản lý ngân sách, kiểm soát danh sách khách mời và đồng bộ dữ liệu thời gian thực giữa hai thiết bị thông qua mã kết nối bạn đời (Couple Code). 

Dự án được thiết kế chuyên biệt như một trợ lý quản lý đám cưới, bám sát các bài toán thực tế và phong tục cưới hỏi truyền thống (đặc biệt tại miền Bắc), hướng tới mô hình **Centralized Wedding Management**.

---

## 💻 Công Nghệ Sử Dụng

**Mobile App (Android Native)**
* **Ngôn ngữ:** Java
* **Giao diện:** Android XML, Material Components, Material 3 Theme.
* **Kiến trúc:** Single-Activity + Multi-Fragment.
* **UI/UX & View:** Bottom Navigation, RecyclerView, ViewBinding.
* **Biểu đồ:** MPAndroidChart (Pie Chart cho Ngân sách).
* **Lưu trữ & Dữ liệu:** SharedPreferences (kết hợp JSON), FileProvider (xuất CSV).
* **Xử lý bất đồng bộ:** Retrofit Callback Enqueue, Android Handler, CountDownTimer.

**Backend & API**
* **Network & Parsing:** Retrofit 2 + Gson Converter.
* **Hệ thống Backend:** RESTful API phát triển bằng Laravel.
* **Cơ sở dữ liệu:** SQL Server / MySQL.
* **3rd Party API:** OpenWeatherMap Forecast API (kèm Mock Fallback).

---

## ✨ Các Chức Năng Chính

### 1. Tổng Quan Ngày Cưới (Dashboard)
* **Đếm ngược thời gian thực:** Hiển thị số ngày, giờ, phút đến ngày trọng đại. Tích hợp `DatePickerDialog` để tùy chỉnh ngày cưới và tự động đồng bộ lên backend.
* **Timeline nghi lễ:** Tự động dựng mốc thời gian (Dạm ngõ, Ăn hỏi, Rước dâu, Thành hôn) với trạng thái tương ứng.
* **Tiện ích thời tiết:** Tích hợp API dự báo thời tiết trực quan cho ngày cưới dự kiến.

### 2. Lộ Trình & Checklist
* Quản lý danh sách công việc chuẩn bị cưới theo từng giai đoạn chuẩn phong tục.
* Tự động tính toán và cập nhật phần trăm tiến độ tổng thể.
* Lưu trạng thái hoàn thành theo thời gian thực và đồng bộ hai chiều.

### 3. Ngân Sách & Chi Phí (Budget)
* Hạch toán chi tiết các khoản chi (Tiệc cưới, Trang phục, Quay chụp, Sính lễ...).
* **Trực quan hóa:** Vẽ biểu đồ cơ cấu chi tiêu (Pie Chart) bằng `MPAndroidChart`.
* **Cảnh báo thông minh:** Tự động đối chiếu ngân sách dự kiến và thực tế để đưa ra cảnh báo vượt mức an toàn.

### 4. Quản Lý Khách Mời (Guests)
* Lưu trữ chi tiết: Họ tên, số điện thoại, số lượng người đi cùng, trạng thái tham dự.
* **Trích xuất dữ liệu:** Hỗ trợ xuất toàn bộ danh sách ra định dạng **CSV (UTF-8)** và chia sẻ an toàn thông qua hệ thống `Android FileProvider`.

### 5. Đồng Bộ Hóa (Couple Code)
* Sinh mã kết nối bảo mật độc nhất cho từng thiết bị (`SecureRandom`).
* Liên kết hai tài khoản, cho phép thiết bị của Cô dâu và Chú rể dùng chung một hệ cơ sở dữ liệu.
* Quản lý trạng thái kết nối thông qua hệ thống API riêng biệt.

## 📂 Cấu Trúc Mã Nguồn

app/src/main/
├── java/com/example/traditionalwedding/
│   ├── activities/      # Splash, Role Selection, MainActivity
│   ├── fragments/       # Dashboard, Checklist, Budget, Guests, Settings
│   ├── adapters/        # RecyclerView Adapters
│   ├── models/          # Task, WeddingEvent, BudgetItem, Guest
│   ├── network/         # Retrofit Service, DTO, Repository
│   ├── utils/           # LocalDataStore, CountdownHelper, Constants
│   └── viewmodel/       # UI Data handling
└── res/
    ├── layout/          # XML Layouts
    ├── drawable/        # Vectors, Shapes, Custom Backgrounds
    ├── menu/            # Bottom Navigation Config
    ├── values/          # Themes, Colors, Strings, Dimens
    └── xml/             # FileProvider, Network Security Config

🌐 API & Đồng Bộ Dữ Liệu
Dự án sử dụng kiến trúc Network Layer tách biệt, bao gồm WeddingApiService, RetrofitClient và WeddingRepository xử lý gọi API bất đồng bộ.

Các Endpoint cốt lõi:

POST /couples/register-code - Khởi tạo mã bảo mật.

POST /couples/link - Liên kết tài khoản.

POST /couples/disconnect - Hủy liên kết.

POST /checklists/sync, /guests/sync, /budgets/sync - Đồng bộ dữ liệu các phân hệ.

🚀 Hướng Dẫn Cài Đặt
1. Clone dự án & Mở bằng Android Studio

Bash
git clone <repository-url>
Mở Android Studio -> Chọn Open -> Trỏ đến thư mục chứa settings.gradle.kts.

Đợi Gradle Sync hoàn tất và nhấn Run (Shift + F10).

2. Build & Test qua Terminal

Bash
# Build file APK Debug
.\gradlew.bat assembleDebug

# Chạy Unit Test
.\gradlew.bat testDebugUnitTest
3. Cấu hình Backend Local (Tùy chọn)
Nếu chạy Laravel Backend tại local máy tính:

Bash
php artisan serve --host=0.0.0.0 --port=8000
Vào file Constants.java trong app, cập nhật API_BASE_URL:

Cho Android Emulator: http://10.0.2.2:8000/api/

Cho thiết bị thật: http://<IP_LAN_CUA_BAN>:8000/api/

💡 Điểm Nổi Bật Kỹ Thuật (Technical Highlights)
Clean Code & Architecture: Cấu trúc mã nguồn module hóa; UI/UX đồng nhất quản lý qua resources tập trung.

ViewBinding: Áp dụng triệt để cho toàn bộ Activity, Fragment, và RecyclerView Items, loại bỏ hoàn toàn boilerplate code findViewById và NullPointerException.

Lifecycle Awareness: Xử lý bộ nhớ an toàn (Memory Leak Prevention) bằng cách hủy binding, adapter và CountDownTimer chuẩn xác trong onDestroyView.

RecyclerView Optimization: Xử lý triệt để lỗi "nhảy trạng thái" Checkbox khi cuộn danh sách bằng cách reset listener nội bộ.

Bảo mật: Áp dụng FileProvider chuẩn Android để cấp quyền chia sẻ file an toàn ra bên ngoài ứng dụng; thiết lập Network Security Config.
