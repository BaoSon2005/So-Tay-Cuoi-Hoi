Ứng dụng di động quản lý đám cưới phong tục Việt Nam

Một ứng dụng di động native (Android App) được thiết kế chuyên sâu dành cho gia chủ (Cô dâu & Chú rể) để quản lý, lên kế hoạch và tối ưu hóa toàn bộ quy trình tổ chức đám cưới theo phong tục truyền thống Việt Nam. Dự án giải quyết các bài toán thực tế về quản lý tiến độ, hạch toán tài chính và kiểm soát danh sách khách mời một cách khoa học.

---

## 🚀 Kiến Trúc & Tư Duy Hệ Thống

Ứng dụng được xây dựng theo mô hình **Quản lý tập trung (Centralized Wedding Management)**:
* Toàn bộ dữ liệu về công việc, ngân sách và khách mời được chuẩn hóa và quản lý đồng bộ qua hệ thống cơ sở dữ liệu.
* Thiết kế hướng tới trải nghiệm người dùng tinh tế, giúp các cặp đôi dễ dàng cộng tác, theo dõi sát sao mọi khâu chuẩn bị từ trước đám cưới cho đến ngày thành hôn mà không bị sót việc hay vỡ kế hoạch tài chính.

---

## 🛠️ Công Nghệ Sử Dụng (Tech Stack)

### 📱 Mobile App Development
* **Ngôn ngữ & Giao diện:** Android XML, Kotlin/Java (hoặc React Native tùy biến cấu trúc UI).
* **Quản lý cấu trúc:** Gradle (`build.gradle.kts`) để quản lý các thư viện và dependencies chặt chẽ.
* **Giao diện người dùng (UI/UX):** Custom Views, Bottom Sheets, và hệ thống hiệu ứng chuyển cảnh mượt mà để tối ưu hóa trải nghiệm vuốt chạm (`slide_up_fade_in.xml`, `bg_button_red_ripple.xml`).

### 🗄️ Backend & Database
* **Hệ quản trị CSDL:** SQL Server / MySQL (Cấu trúc các bảng chuẩn hóa, tối ưu hóa câu lệnh truy vấn quan hệ).
* **API kết nối:** Laravel Framework / Node.js (Xử lý các endpoint truyền tải và đồng bộ dữ liệu giữa thiết bị và server).

---

## 📋 Các Chức Năng Chính Của Ứng Dụng

Giao diện ứng dụng được phân chia khoa học theo cấu trúc **4-tab chuyên sâu** điều hành toàn bộ ngày trọng đại:

### 1. Quản Lý Lộ Trình & Tiến Độ (Tab Lộ Trình)
* **Bám sát phong tục truyền thống:** Chia rõ ràng lộ trình tổ chức thành 3 giai đoạn cốt lõi của đám cưới Việt Nam (đặc biệt theo văn hóa miền Bắc): *Lễ Dạm Ngõ ➔ Lễ Ăn Hỏi ➔ Lễ Thành Hôn*.
* **Danh sách đầu việc (Checklist):** Theo dõi chi tiết trạng thái hoàn thành của từng công việc quan trọng (Ví dụ: Đặt tráp sính lễ rồng phượng, chuẩn bị tiền nạp tài/lễ đen, thuê xe hoa Mercedes, chuẩn bị bao lì xì trả duyên cho đội đỡ tráp...).
* **Tiến độ trực quan:** Tự động tính toán và hiển thị phần trăm (%) hoàn thành công việc của từng giai đoạn giúp gia chủ kiểm soát thời gian thời gian thực.

### 2. Quản Lý Danh Sách Khách Mời (Tab Khách Mời)
* **Lưu trữ thông tin chi tiết:** Quản lý danh sách khách mời bằng họ tên cụ thể theo thời gian thực (Ví dụ: Bác Hùng, Anh Đức, Chị Thảo...) thay vì số đếm hệ thống đơn thuần, giúp cá nhân hóa dữ liệu.
* **Cập nhật trạng thái tham dự:** Ghi nhận thông tin phản hồi từ khách mời để chủ động kiểm soát số lượng cỗ tiệc, giảm thiểu chi phí phát sinh không đáng có.

### 3. Quản Lý Ngân Sách & Chi Phí (Tab Ngân Sách)
* **Hạch toán chi phí thực tế:** Liệt kê chi tiết từng hạng mục chi tiêu lớn phục vụ đám cưới (Mâm cỗ cưới, nhẫn cưới/vàng ta, trang phục váy cưới/Veston, quay phim/chụp ảnh phóng sự cưới...).
* **Cảnh báo tài chính:** So sánh trực quan giữa *Chi phí dự kiến* và *Chi phí thực tế* để gia chủ dễ dàng kiểm soát dòng tiền, quản lý ngân ngạch thông minh và tránh rủi ro vỡ kế hoạch tài chính.

### 4. Trung Tâm Điều Hành & Đồng Bộ (Tab Cài Đặt)
* **Mã liên kết cặp đôi (Couple Code):** Giải pháp đồng bộ hóa dữ liệu theo thời gian thực giữa hai thiết bị của Chú rể và Cô dâu, cho phép cả hai vợ chồng cùng song song quản lý chung một cơ sở dữ liệu duy nhất.

---

## 📈 Quy Trình Phát Triển Dự Án (Git Workflow)

Dự án được cam kết thực hiện theo quy trình chuẩn công nghiệp (Industry Standard):
* Lộ trình làm việc được chia nhỏ thành nhiều nhánh (branches) và thực hiện các lệnh `git commit`, `git push` đều đặn hàng ngày để ghi nhận tiến độ.
* **Commit Messages** tuân thủ nghiêm ngặt chuẩn `Conventional Commits` (Ví dụ: `feat:`, `chore:`, `refactor:`, `ui:`) giúp minh bạch lịch sử phát triển mã nguồn, giúp Tech Lead và HR dễ dàng đánh giá tư duy quản lý source code bài bản.

---
*Dự án được xây dựng và hoàn thiện bởi Aspiring Developer với định hướng tối ưu hóa hiệu năng ứng dụng di động và trải nghiệm người dùng thực tế.*
