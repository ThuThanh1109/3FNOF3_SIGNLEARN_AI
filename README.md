# SignLearn AI V9 — Hướng dẫn cài đặt và sử dụng

Ứng dụng Android học ngôn ngữ ký hiệu, luyện tập qua camera và hỗ trợ giao tiếp. Bản V9 dựa trên source V8 người dùng cung cấp, chỉ thay đổi luồng xác thực và dọn dự án, không thay thế mô hình nhận diện hay nội dung bài học.

## 1. Yêu cầu môi trường

- Android Studio hỗ trợ Android Gradle Plugin (AGP) 9.3.3; Gradle wrapper 9.5.0 đã đi kèm.
- Gradle JDK tương thích với cấu hình gốc (nên chọn JDK 17 hoặc JBR tương thích đi kèm Android Studio).
- Android SDK Platform 37 (`compileSdk` / `targetSdk` 37), Android SDK Platform-Tools. Điện thoại Android 7.0 (API 24) trở lên.
- Internet cho lần đồng bộ Gradle đầu tiên và xác thực Firebase. Camera, micro, dịch vụ giọng nói tiếng Việt tùy chức năng.
- Giữ nguyên cấu hình SDK/AGP của bản V8 đã nhận; nếu máy thiếu SDK, cài trong Tools > SDK Manager thay vì tự đổi phiên bản ngẫu nhiên.

## 2. Cài đặt dự án trên Android Studio

1. Giải nén ZIP vào một thư mục mới; không ghi đè bản cũ đang dùng.
2. Android Studio > File > Open > chọn thư mục `signlearnai` chứa `settings.gradle.kts`.
3. Chờ Gradle Sync. Nếu cần, chọn File > Sync Project with Gradle Files. Android Studio sẽ tạo lại `.gradle`, `.idea`, `build` và `local.properties` phù hợp máy hiện tại.
4. Nếu thiếu SDK, mở Tools > SDK Manager để cài SDK 37. Kiểm tra Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK nếu Sync báo lỗi JDK.
5. Trên điện thoại thật, bật Tùy chọn nhà phát triển và Gỡ lỗi USB; kết nối bằng cáp dữ liệu, mở khóa và chấp nhận thông báo RSA. Chọn đúng điện thoại trên thanh công cụ rồi nhấn Run (Shift+F10).

## 3. Firebase và đăng nhập bắt buộc

`app/google-services.json` được giữ nguyên từ bản V8; applicationId là `com.ute.signlearnai`. Không tạo dự án Firebase mới nếu muốn tiếp tục dùng tài khoản và dữ liệu cũ.

1. Mở https://console.firebase.google.com/, chọn dự án có `project_id` khớp với `app/google-services.json`.
2. Authentication > Sign-in method: bật Email/Password. Không cần bật Anonymous.
3. Firestore Database: kiểm tra cơ sở dữ liệu đang hoạt động. Tệp `firestore.rules` đi kèm là quy tắc đề xuất cho các collection của app, đã sửa để không cho phiên ẩn danh hoặc khách đọc kho ký hiệu công khai. Nếu dự án Firebase có ứng dụng khác, rà soát và ghép quy tắc trước khi Publish trong Firestore > Rules; không ghi đè mù quáng. Không mở quyền đọc/ghi toàn bộ. Thay đổi tệp trong source không tự cập nhật quy tắc trên máy chủ.
4. Mở app > giới thiệu > chọn Người học hoặc Người khiếm thính > đăng nhập hoặc đăng ký. Đăng ký tạo tài khoản Authentication và hồ sơ `users/{uid}`. Quên mật khẩu: dùng liên kết Quên mật khẩu trên màn hình đăng nhập.
5. Phiên đăng nhập hợp lệ được ghi nhớ; không yêu cầu nhập lại mật khẩu mỗi lần mở. Sau khi đăng nhập, các tài nguyên đóng gói và luyện camera có thể dùng ngoại tuyến khi phiên còn lưu; lúc khởi động app vẫn kiểm tra hồ sơ Firebase, có thể cần kết nối. Firebase, đăng ký và đặt lại mật khẩu cần mạng.
6. Khi đăng xuất, app xóa ngăn xếp màn chức năng và trở về màn chọn vai trò/đăng nhập. Không còn chế độ dùng thử, không có đường lưu tiến độ mới cho khách. Điểm, từ điển và các thiết lập của tài khoản thật vẫn dùng khóa UID cũ; không tự xóa dữ liệu đã lưu trên điện thoại.

### Đăng nhập quản trị viên

- Chọn đúng dự án Firebase, Authentication > Users để tìm email và UID tài khoản Admin cũ. Không tạo lại nếu đã có tài khoản.
- Firestore Database > Data > `users` > document có ID bằng UID. Kiểm tra trường `userRole` kiểu **string** có giá trị **ADMIN** (viết hoa); giữ nguyên các trường khác. Nếu chưa có hồ sơ, dùng Firebase Console tạo document đúng UID, gồm `uid`, `email`, `fullName`, `experienceRole` (`LEARNER` hoặc `DEAF`) và `userRole` (`ADMIN`). Chỉ quản trị viên Firebase có thẩm quyền mới thực hiện thao tác này.
- Trên app chọn Đăng nhập dành cho quản trị viên. Chọn vai trò không tự cấp quyền Admin. Tài khoản thường phải bị từ chối ở luồng Admin.
- Quên mật khẩu: dùng chức năng đặt lại mật khẩu; Firebase không cung cấp mật khẩu cũ.

## 4. Tính năng giữ nguyên từ V8

- 44 bài, 8 chủ đề: Bảng chữ cái (12), Số đếm (5), Gia đình (5), Giao tiếp (5), Cảm xúc (5), Công việc/Học tập (5), Đời sống (5), Luyện câu (2). 42 bài có đường dẫn luyện camera; 2 bài câu chỉ xem nội dung.
- 73 sơ đồ mốc động tác, ảnh chủ đề, 4 video A–D gốc, mô hình MediaPipe `hand_landmarker.task`.
- Luyện theo bài, kiểm tra nhanh, tiến độ, yêu thích; công cụ phụ đề, đọc văn bản, chữ lớn, SOS, từ điển cá nhân, đề xuất cộng đồng; quản lý người dùng và nội dung của Admin.
- Luyện camera: Khám phá > chọn chủ đề > chọn bài > Luyện ký hiệu này > cấp quyền Camera > Bắt đầu nhận diện > làm theo mốc > Chốt kết quả. Với từ vựng, giữ mặt, thân trên và tay trong khung hình đủ sáng.
- Điểm A–D là điểm so khớp hình học; bài mới chấm theo mốc hình dạng/vị trí/chuyển động. Đây là bộ quy tắc thử nghiệm, KHÔNG phải mô hình VSL đã huấn luyện, chưa kiểm định đầy đủ; có thể nhận sai hoặc bỏ sót, chưa đánh giá toàn bộ nét mặt/thân thể/biến thể vùng miền. Sơ đồ không thay thế người hướng dẫn. Nguồn tham khảo, biến thể của các mục từ mới nằm trong `V8Catalog.kt` và hiển thị ở bài học. Dịch tự do vẫn chỉ thử nhận A–D; không dịch toàn bộ câu VSL.
- Camera nhận diện xử lý trên máy, không tự ghi video. Chỉ video từ điển được người dùng chủ động quay mới được lưu; micro/vị trí dùng khi cần và có quyền. Điểm cục bộ lưu riêng theo UID; không phải toàn bộ dữ liệu đều được đồng bộ Firebase.

## 5. Xuất AAB để nộp

1. Chạy thử trên điện thoại thật. Nếu cần APK cài thử: `gradlew.bat assembleDebug` từ Terminal Windows (PowerShell: `.\gradlew.bat assembleDebug`). APK thường ở `app/build/outputs/apk/debug/app-debug.apk`.
2. Android Studio > Build > Generate Signed Bundle / APK > Android App Bundle > Next.
3. Chọn module app, dùng keystore hiện có nếu cần cập nhật bản đã ký trước đó, hoặc Create new để tạo khóa. Giữ riêng keystore và mật khẩu, không đưa chúng vào ZIP/source nộp thầy.
4. Chọn release > Create/Finish. Xem thông báo build để biết đường dẫn AAB, thường là `app/release/app-release.aab` hoặc `app/build/outputs/bundle/release/app-release.aab`.
5. Nộp file `.aab` theo yêu cầu giảng viên. AAB không cài trực tiếp như APK.

## 6. Xử lý lỗi thường gặp

- `Couldn't terminate previous instance of app`: buộc dừng SignLearn AI trên điện thoại, rút/cắm cáp, mở khóa, kiểm tra ADB. Terminal Windows PowerShell (đường dẫn SDK mặc định):
  ```powershell
  $adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
  & $adb kill-server
  & $adb start-server
  & $adb devices
  ```
  Nếu `unauthorized`, xác nhận gỡ lỗi USB; `offline`, thử kết nối lại; nếu không thấy thiết bị, kiểm tra cáp và USB debugging. Chỉ gỡ app cũ khi cần vì sẽ mất dữ liệu học cục bộ.
- `INSTALL_FAILED_UPDATE_INCOMPATIBLE`: APK cũ và mới có chữ ký khác; dùng cùng khóa ký hoặc sao lưu dữ liệu cần giữ trước khi gỡ app cũ.
- Admin không vào được: kiểm tra đúng Firebase, email/UID, trường `userRole` và Firestore Rules. `PERMISSION_DENIED`: rà soát rules, không chuyển sang chế độ mở toàn bộ.
- Không đọc được tiếng Việt trên Samsung: kiểm tra Cài đặt > Quản lý chung > Văn bản thành giọng nói (tên mục tùy máy), chọn bộ máy có tiếng Việt, tải dữ liệu giọng Việt nếu cần; tăng âm lượng Media. Nếu không có dịch vụ giọng nói, cài/đổi sang dịch vụ hỗ trợ tiếng Việt.

## 7. Cấu trúc source đã dọn

```text
signlearnai/
  app/
    src/main/             # Kotlin, AndroidManifest, ảnh, video, model
    src/test/             # Kiểm thử lõi nhận diện V8 (không đóng vào APK)
    build.gradle.kts
    google-services.json  # Cấu hình Firebase gốc
  gradle/                 # Wrapper và danh mục phiên bản thư viện
  gradlew, gradlew.bat
  build.gradle.kts, settings.gradle.kts, gradle.properties
  firestore.rules         # Quy tắc máy chủ cần rà soát trước khi publish
  README.md
```

Đã bỏ cache Gradle, cấu hình IDE và SDK riêng của máy, APK/build trung gian, 9 file Kotlin màn hình/luồng cũ không còn được gọi, 9 layout cũ, drawable XML không còn tham chiếu, các tài liệu trùng, log build, script tạo ảnh đã hoàn thành và test mẫu. Giữ file kiểm thử lõi có ý nghĩa để bảo trì. Tất cả video, ảnh bài học, model và cấu hình Firebase gốc vẫn giữ.

## 8. Kiểm thử trước khi nộp

- Cài mới/đăng xuất: không có nút dùng thử; không vào được trang học, camera, phụ đề, giọng đọc hoặc Admin khi không đăng nhập. Bấm Back sau đăng xuất không trở lại app cũ.
- Đăng ký người học, đăng nhập lại, quên mật khẩu; thử tài khoản sai mật khẩu; đổi vai trò Người học/Người khiếm thính. Mở lại app kiểm tra phiên đã đăng nhập.
- Luyện chữ A–D, Bố, Mẹ, một bài hai tay; kiểm tra lưu điểm. Thử chuyển tài khoản để bảo đảm tiến độ không lẫn.
- Kiểm tra Admin đúng quyền và tài khoản thường bị từ chối, thử Firebase Rules sau khi publish.
- Kiểm tra phụ đề, TTS, từ điển và các tính năng khác trên điện thoại thật.

**Trạng thái bàn giao:** mã nguồn V9, không phải APK/AAB đã build. Kiểm tra tĩnh và kiểm thử lõi Kotlin không thay thế Gradle build hoặc kiểm thử điện thoại. Môi trường chỉnh sửa không có Android SDK, chưa xác nhận build Android/Firebase hoặc luồng xác thực thực tế. Không có thay đổi trực tiếp trên Firebase Console của bạn.
