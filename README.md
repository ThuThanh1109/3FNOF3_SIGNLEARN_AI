<h1 align="center">SignLearn AI</h1>
<p align="center"><em>Hiểu cử chỉ. Kết nối yêu thương.</em></p>
<p align="center"><strong>Android 7.0+</strong> · Kotlin · Android Views &amp; XML · CameraX · MediaPipe · Firebase</p>

SignLearn AI là ứng dụng Android giúp người dùng học ngôn ngữ ký hiệu Việt Nam và hỗ trợ người khiếm thính trong giao tiếp hằng ngày. Người học có thể xem từng bước của một ký hiệu, thực hành trước camera và xem lại kết quả. Khi trò chuyện, hai người có thể dùng phụ đề để đọc lời nói và dùng giọng đọc để phát câu trả lời đã nhập.

[Trải nghiệm thử](#trải-nghiệm-thử) · [Cài đặt](#cài-đặt) · [Mã nguồn](#mã-nguồn) · [Thành viên](#thành-viên)

## Một bài học trong SignLearn AI

Bài **Xin chào** thuộc chủ đề **Giao tiếp cơ bản**. Hai hình dưới đây minh họa vị trí bắt đầu và hướng di chuyển của bàn tay.

| 1. Đặt tay ngang trán | 2. Đưa tay ra ngoài |
| :---: | :---: |
| ![Bàn tay khép, cạnh ngón trỏ ở gần thái dương](app/src/main/res/drawable-nodpi/pose_greet_hello_1.webp) | ![Bàn tay di chuyển từ thái dương ra phía trước](app/src/main/res/drawable-nodpi/pose_greet_hello_2.webp) |

Ứng dụng có **44 bài học** thuộc **8 chủ đề** gồm Bảng chữ cái, Số đếm, Giao tiếp cơ bản, Gia đình, Cảm xúc, Công việc, Đời sống và Luyện câu.

## Chức năng theo vai trò

| Vai trò | Chức năng |
| --- | --- |
| **Người học** | Xem hướng dẫn, luyện ký hiệu bằng camera, làm bài kiểm tra, lưu bài yêu thích và theo dõi tiến độ. |
| **Người khiếm thính** | Xem phụ đề từ lời nói, đọc văn bản thành tiếng, hiển thị chữ lớn, dùng câu nói nhanh, tra cứu ký hiệu và lưu từ điển cá nhân. |
| **Quản trị viên** | Xem tổng quan, quản lý người dùng và nội dung, duyệt đề xuất từ vựng và xem báo cáo. |

### Camera chấm điểm như thế nào?

CameraX cung cấp hình ảnh cho MediaPipe để xác định các điểm trên bàn tay. Khi người học chọn một bài, ứng dụng đối chiếu dáng tay, vị trí và chuyển động với các mốc của bài đó. Hình ảnh được phân tích trên thiết bị.

- **Luyện theo bài** có hỗ trợ chấm điểm ở 42 trong số 44 bài. Điểm số giúp người học tham khảo và điều chỉnh động tác.
- **Nhận diện tự do** hỗ trợ bốn chữ cái A, B, C và D. Ứng dụng chưa dịch liên tục một cuộc hội thoại bằng ngôn ngữ ký hiệu.

## Cài đặt

### Môi trường

| Thành phần | Yêu cầu |
| --- | --- |
| Android Studio | Tương thích với Android Gradle Plugin 9.3.3. Dùng Gradle Wrapper 9.5.0 có sẵn trong dự án. |
| Android SDK | Cài Android SDK Platform 37 trong **Tools → SDK Manager**. |
| Thiết bị | Android 7.0 (API 24) trở lên. Nên dùng điện thoại có camera và micro để thử các tính năng giao tiếp. |
| Kết nối mạng | Cần cho lần tải thư viện đầu tiên, đăng nhập và truy cập dữ liệu Firebase. |

### 1. Tải mã nguồn

```bash
git clone https://github.com/ThuThanh1109/3FNOF3_SIGNLEARN_AI.git
cd 3FNOF3_SIGNLEARN_AI
```

Nếu tải bằng **Code → Download ZIP**, hãy giải nén rồi mở thư mục chứa `settings.gradle.kts`.

### 2. Kết nối Firebase

Ứng dụng dùng **Firebase Authentication** để đăng nhập và **Cloud Firestore** để lưu hồ sơ, phân quyền và đồng bộ dữ liệu.

- **Thành viên nhóm** dùng tệp cấu hình do người quản lý dự án Firebase cung cấp. Đặt tệp tại `app/google-services.json`.
- **Người muốn chạy thử độc lập** có thể thiết lập môi trường riêng theo các bước dưới đây.

<details>
<summary>Thiết lập một dự án Firebase riêng</summary>

1. Mở [Firebase Console](https://console.firebase.google.com/), tạo dự án và đăng ký ứng dụng Android với tên gói `com.ute.signlearnai`.
2. Tải `google-services.json` của ứng dụng vừa đăng ký và đặt trong thư mục `app/`, cùng cấp với `build.gradle.kts` của mô-đun.
3. Trong **Authentication**, bật phương thức đăng nhập **Email/Password**.
4. Tạo cơ sở dữ liệu **Cloud Firestore**. Đọc và áp dụng [quy tắc truy cập của dự án](firestore.rules) cho cơ sở dữ liệu mới.
5. Đăng ký tài khoản trong ứng dụng. Dự án Firebase mới có dữ liệu riêng, nên tài khoản của nhóm không dùng được ở môi trường này.

</details>

### 3. Chạy ứng dụng

1. Trong Android Studio, chọn **File → Open** và mở thư mục chứa `settings.gradle.kts`.
2. Chờ Gradle đồng bộ. Kết nối điện thoại đã bật gỡ lỗi USB hoặc khởi động máy ảo trong **Device Manager**.
3. Chọn cấu hình **app**, chọn thiết bị và nhấn **Run ▶**.
4. Chọn vai trò, nhấn **Tiếp tục** rồi đăng ký hoặc đăng nhập bằng email. Cấp quyền camera hoặc micro khi dùng tính năng tương ứng.

## Trải nghiệm thử

| Mục tiêu | Thao tác | Kết quả có thể quan sát |
| --- | --- | --- |
| Học một ký hiệu | Chọn **Người học → Chủ đề → Giao tiếp cơ bản → Xin chào**. | Xem các mốc của động tác và hướng dẫn thực hiện. |
| Luyện bằng camera | Mở một bài có chấm điểm, chọn luyện tập và đặt bàn tay vào khung hình. | Quan sát các điểm trên bàn tay và phản hồi khi thực hiện động tác. |
| Giao tiếp hai chiều | Ở vai trò **Người khiếm thính**, mở phụ đề và nói một câu. Sau đó nhập câu trả lời trong công cụ đọc chữ. | Lời nói hiện thành văn bản. Thiết bị đọc câu trả lời thành tiếng khi có dịch vụ giọng đọc phù hợp. |

Để xem trang quản trị, chọn **Đăng nhập dành cho quản trị viên** trên màn hình chọn vai trò. Tài khoản cần được cấp quyền quản trị trong dự án Firebase đang sử dụng.

## Mã nguồn

Giao diện được xây dựng bằng Android Views và XML. Mã Kotlin xử lý sự kiện, điều hướng, dữ liệu và nhận diện bàn tay.

| Thành phần | Giao diện XML | Xử lý Kotlin |
| --- | --- | --- |
| Người học | `nghoc_*.xml` | [nguoihoc](app/src/main/java/com/ute/signlearnai/nguoihoc) |
| Hỗ trợ giao tiếp | `khiemthinh_*.xml` | [khiemthinh](app/src/main/java/com/ute/signlearnai/khiemthinh) |
| Quản trị | `admin_*.xml` | [admin](app/src/main/java/com/ute/signlearnai/admin) |
| Màn hình dùng chung | `chung_*.xml` | [chung](app/src/main/java/com/ute/signlearnai/chung) và các lớp màn hình trong [gói chính](app/src/main/java/com/ute/signlearnai) |

Ví dụ, để chỉnh trang chủ của người học, mở [nghoc_trangchu.xml](app/src/main/res/layout/nghoc_trangchu.xml) để sửa bố cục và [NguoiHocTrangChu.kt](app/src/main/java/com/ute/signlearnai/nguoihoc/NguoiHocTrangChu.kt) để xem cách các nút hoạt động.

### Kiểm thử và tạo APK

Chạy từ thư mục gốc của dự án trong PowerShell trên Windows.

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

Trên macOS hoặc Linux, dùng lệnh sau.

```bash
bash gradlew :app:testDebugUnitTest :app:assembleDebug
```

[Bộ kiểm thử](app/src/test/java/com/ute/signlearnai) kiểm tra danh mục bài học, ngưỡng điểm, vị trí tay và thứ tự động tác bằng dữ liệu mô phỏng. Sau khi build thành công, APK nằm tại `app/build/outputs/apk/debug/app-debug.apk`. Cần thử thêm camera, micro và đăng nhập trên thiết bị để đánh giá trải nghiệm thực tế.

## Thành viên

| Thành viên | Phần phụ trách |
| --- | --- |
| Thu Thanh | Bài học, giao diện người học, nhận diện bàn tay, chấm điểm và theo dõi tiến độ. |
| Thu Hiền | Công cụ giao tiếp, phụ đề, đọc văn bản, chữ lớn, câu nói nhanh, SOS và từ điển cá nhân. |
| Thái Uyên | Xác thực tài khoản, tích hợp Firebase, phân quyền và các màn hình quản trị. |

## Hướng phát triển

- Mở rộng số ký hiệu có thể nhận diện tự do và bổ sung bài luyện theo câu.
- Đánh giá độ chính xác của phản hồi trong các điều kiện ánh sáng, góc quay và khoảng cách khác nhau.
- Thu thập góp ý từ người khiếm thính và người dạy ngôn ngữ ký hiệu để cải thiện hướng dẫn từng động tác.
