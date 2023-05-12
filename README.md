<div align="center">

<img src="app/src/main/res/drawable/logo.png" alt="Logo Gà Trà Ngon" width="220">

# App nghe nhạc

Ứng dụng nghe nhạc có sẵn trong máy, dành cho Android.<br>
Đồ án cho bộ môn Lập trình trên thiết bị di động.<br>
<sub>Nhóm Gà Trà Ngon</sub>

![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84)
![Java 8](https://img.shields.io/badge/Java-8-E76F00)
![Gradle 8.2](https://img.shields.io/badge/Gradle-8.2-02303A)
![Database: SQLite](https://img.shields.io/badge/Database-SQLite-003B57)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Realtime%20Database-DD2C00)
[![License: MIT](https://img.shields.io/badge/License-MIT-2E7D32)](LICENSE)

[Tính năng](#tính-năng) •
[Cài đặt](#cài-đặt) •
[Sử dụng](#sử-dụng) •
[Cấu trúc dự án](#cấu-trúc-dự-án) •
[Cơ sở dữ liệu](#cấu-trúc-cơ-sở-dữ-liệu) •
[Xử lý sự cố](#xử-lý-sự-cố)

</div>

---

## Ảnh minh họa

| Trang chủ | Phát nhạc | Album | Chi tiết album |
|:---:|:---:|:---:|:---:|
| ![Trang chủ](documents/images/trang-chu.png) | ![Phát nhạc](documents/images/phat-nhac.png) | ![Album](documents/images/album.png) | ![Chi tiết album](documents/images/chi-tiet-album.png) |
| **Yêu thích** | **Menu** | **Đăng nhập** | **Giới thiệu** |
| ![Yêu thích](documents/images/yeu-thich.png) | ![Menu](documents/images/menu.png) | ![Đăng nhập](documents/images/dang-nhap.png) | ![Giới thiệu](documents/images/gioi-thieu.png) |

## Tính năng

### Không cần đăng nhập

- Nghe nhạc có sẵn trong máy, xem nhạc theo album
- Phát, tạm dừng, chuyển bài, tua, lặp lại một bài, phát ngẫu nhiên
- Điều khiển nhạc từ thanh thông báo và thanh phát nhạc thu nhỏ
- Hiệu ứng sóng nhạc, màu nền đổi theo ảnh bìa của bài hát
- Tìm bài hát theo tên hoặc nghệ sĩ, tìm album theo tên
- Sắp xếp theo tên, tác giả, ngày cài hoặc độ dài, tăng dần hoặc giảm dần
- Xóa bài hát khỏi máy

### Khi đã đăng nhập

- Lưu danh sách bài hát yêu thích
- Mở trang tải nhạc ngay trong ứng dụng
- Xem và chỉnh sửa thông tin cá nhân

Ứng dụng có chức năng đăng ký bằng email, xác minh email và đặt lại mật khẩu. Giao diện sáng/tối đổi theo cài đặt của máy.

## Công nghệ

| Thành phần | Sử dụng |
|---|---|
| Ngôn ngữ | Java 8, XML |
| Nền tảng | Android 8.0 (API 26) trở lên, biên dịch với API 33 |
| Build | Gradle 8.2, Android Gradle Plugin 7.4.2 |
| Tài khoản | Firebase Authentication |
| Cơ sở dữ liệu | Firebase Realtime Database, SQLite |
| Giao diện | Material Components, Glide, Palette, CircleImageView, android-gif-drawable |
| Sóng nhạc | [audio-visualizer-android](https://github.com/gauravk95/audio-visualizer-android) |

## Cài đặt

### Yêu cầu

- [Android Studio](https://developer.android.com/studio)
- JDK 17 (có thể tải ngay trong Android Studio, xem bước 4)
- Điện thoại Android 8.0 trở lên hoặc máy ảo
- Tài khoản [Firebase](https://firebase.google.com) nếu muốn dùng chức năng đăng nhập

### Bước 1: Tải mã nguồn

Cài [Git](https://git-scm.com/downloads), mở Command Prompt tại thư mục muốn lưu rồi chạy:

```bat
git clone https://github.com/phathung2003/app-nghe-nhac.git
```

Nếu không dùng Git, nhấn **Code > Download ZIP** trên trang GitHub của dự án rồi giải nén.

### Bước 2: Tạo file cấu hình Firebase

Ứng dụng cần file `app/google-services.json` để build. File này không có trong repo, chọn một trong hai cách sau để tạo.

**Cách 1: Chỉ nghe nhạc.** Trong thư mục `app`, chép `google-services.example.json` thành `google-services.json`. Ứng dụng chạy bình thường nhưng không đăng nhập được.

**Cách 2: Dùng đủ chức năng đăng nhập.** Làm theo bước 3.

### Bước 3: Kết nối Firebase

Bỏ qua bước này nếu đã chọn cách 1. Các chức năng dùng ở đây đều có trong gói miễn phí của Firebase.

#### 3.1. Tạo project

1. Mở [Firebase Console](https://console.firebase.google.com) và đăng nhập bằng tài khoản Google.
2. Tạo project mới, đặt tên tùy ý. Có thể tắt Google Analytics vì ứng dụng không cần.

#### 3.2. Bật đăng nhập bằng email

1. Vào **Security > Authentication**, nhấn **Get started** nếu có.
2. Ở tab **Sign-in method**, chọn **Email/Password**, bật lên rồi nhấn **Save**.

#### 3.3. Tạo Realtime Database

1. Vào **Databases & Storage > Realtime Database**, nhấn **Create database**.
2. Chọn vị trí đặt database, ví dụ Singapore (`asia-southeast1`).
3. Chọn **Locked mode** rồi hoàn tất.
4. Mở tab **Rules**, thay toàn bộ nội dung bằng đoạn sau rồi nhấn **Publish**:

   ```json
   {
     "rules": {
       "Users": {
         "$uid": {
           ".read": "auth != null && auth.uid === $uid",
           ".write": "auth != null && auth.uid === $uid"
         }
       }
     }
   }
   ```

   Quy tắc này chỉ cho mỗi người đọc và sửa thông tin của chính mình.

> [!WARNING]
> Không dùng **Test mode** cho ứng dụng thật. Ở chế độ này, ai cũng đọc và sửa được dữ liệu của mọi người dùng.

#### 3.4. Lấy file cấu hình

1. Ở trang tổng quan của project, nhấn **Add app** rồi chọn biểu tượng Android.
2. Nhập **Android package name** là `com.example.gatrangon`, nhấn **Register app**.
3. Nhấn **Download google-services.json**, rồi chép file vào thư mục `app`.
4. Mở file và kiểm tra trong `project_info` có dòng `firebase_url` trùng với địa chỉ ở tab **Data** của Realtime Database:

   ```json
   "project_info": {
     "project_number": "000000000000",
     "firebase_url": "https://your-project-default-rtdb.asia-southeast1.firebasedatabase.app",
     "project_id": "your-project",
     "storage_bucket": "your-project.appspot.com"
   }
   ```

   Nếu thiếu, tải lại file hoặc tự thêm dòng này. Ứng dụng lấy địa chỉ database từ đây.

#### 3.5. Kiểm tra

Sau khi chạy ứng dụng ở bước 4:

1. Mở menu, chọn **Đăng ký** và tạo một tài khoản.
2. Trong Firebase Console, tài khoản mới xuất hiện ở tab **Users** của Authentication, thông tin cá nhân nằm ở `Users/{UID}` của Realtime Database.
3. Mở email và nhấn vào liên kết xác minh, kiểm tra cả mục thư rác. Chưa xác minh thì chưa đăng nhập được.

### Bước 4: Chạy ứng dụng

1. Trong Android Studio, chọn **File > Open** và mở thư mục `app-nghe-nhac`.
2. Vào **File > Settings > Build, Execution, Deployment > Build Tools > Gradle**, chọn **Gradle JDK** là bản 17. Nếu chưa có, chọn **Download JDK** để tải.
3. Chờ Gradle tải thư viện. Lần đầu cần có mạng.
4. Kết nối điện thoại đã bật **Gỡ lỗi USB** hoặc mở máy ảo, rồi nhấn **Run** (<kbd>Shift</kbd> + <kbd>F10</kbd>).

Để build bằng dòng lệnh, chạy lệnh sau rồi lấy file cài đặt ở `app/build/outputs/apk/debug/app-debug.apk`:

```bat
gradlew.bat assembleDebug
```

## Sử dụng

### Lần đầu mở ứng dụng

1. Chép vài file nhạc vào máy, ví dụ thư mục `Music`.
2. Mở ứng dụng, xem phần giới thiệu rồi nhấn **GOT IT** hoặc dấu **X**.
3. Cấp các quyền ứng dụng yêu cầu:

   | Quyền | Dùng để |
   |---|---|
   | Truy cập tất cả tệp | Đọc và xóa bài hát |
   | Ghi âm | Vẽ hiệu ứng sóng nhạc |

### Các trang chính

| Trang | Nội dung | Quyền |
|---|---|---|
| Bài hát | Danh sách nhạc trong máy. Nhấn vào bài để phát, nhấn **⋮** để xóa hoặc thêm yêu thích | Mọi người |
| Album | Danh sách album. Nhấn vào album để xem các bài hát bên trong | Mọi người |
| Yêu thích | Danh sách bài hát yêu thích của tài khoản | Đã đăng nhập |
| Tải nhạc | Trang tải nhạc y2mate | Đã đăng nhập |

Vuốt từ cạnh trái màn hình để mở menu đăng nhập, đăng ký, đăng xuất và chỉnh sửa thông tin cá nhân.

> [!WARNING]
> Chức năng **Xóa** sẽ xóa hẳn file nhạc khỏi máy và không khôi phục được.

## Cấu trúc dự án

```text
.
├── app/
│   ├── build.gradle                     # Thư viện và cấu hình build
│   ├── google-services.example.json     # Cấu hình Firebase mẫu
│   └── src/main/
│       ├── AndroidManifest.xml          # Quyền và danh sách màn hình
│       ├── java/com/example/gatrangon/  # Mã nguồn
│       │   ├── MainActivity.java        # Trang chính, menu, tìm kiếm, sắp xếp
│       │   ├── introSlider/             # Lưu trạng thái đã xem giới thiệu
│       │   ├── Login_Register/          # Đăng nhập, đăng ký, đặt lại mật khẩu
│       │   │   └── Data/                # Firebase, SQLite, trình phát nhạc, album, yêu thích
│       │   └── ui/                      # Các màn hình và danh sách bài hát
│       └── res/                         # Giao diện, hình ảnh, phông chữ, chuỗi
├── documents/images/                    # Ảnh dùng trong README
├── build.gradle
└── settings.gradle
```

| Lớp | Nhiệm vụ |
|---|---|
| `IntroActivity`, `WelcomeActivity` | Màn hình mở đầu và phần giới thiệu |
| `MainActivity` | Trang chính, chứa bốn trang con |
| `PlayerActivity` | Màn hình phát nhạc |
| `MusicService` | Phát nhạc nền và thanh thông báo |
| `LoadMusicFile` | Đọc danh sách nhạc trong máy, sắp xếp |
| `MusicDBHelper`, `MusicDataQuery` | Tạo bảng và truy vấn danh sách yêu thích |
| `CreateAccount`, `FirebaseDBHelper` | Tạo tài khoản, đọc và cập nhật thông tin người dùng |

## Cấu trúc cơ sở dữ liệu

Tài khoản và mật khẩu do Firebase Authentication quản lý. Mỗi tài khoản có một mã `UID`, dùng để nối với hai nơi lưu dữ liệu sau:

| Nơi lưu | Bảng | Nội dung |
|---|---|---|
| Firebase Realtime Database | `Users/{UID}` | Tên (`name`), ngày sinh (`birthday`), số điện thoại (`phone`), email (`email`), giới tính (`sex`: 1 là nam, 0 là nữ) |
| SQLite trong máy | `Favorite` | Mã người dùng (`UserUID`), mã bài hát (`SongID`), tên (`Title`), nghệ sĩ (`Artist`), album (`Album`), ngày thêm (`DateAdd`), độ dài (`Duration`) và đường dẫn file (`Path`) |

Danh sách yêu thích chỉ lưu trong máy, không đồng bộ sang máy khác.

## Xử lý sự cố

| Hiện tượng | Cách xử lý |
|---|---|
| Build báo `File google-services.json is missing` | Tạo file theo bước 2. |
| Build báo `Unsupported class file major version` | Android Studio đang dùng JDK quá mới. Chọn **Gradle JDK** là bản 17 như bước 4. |
| Build báo `SDK location not found` | Mở dự án bằng Android Studio để tự tạo `local.properties`, hoặc đặt biến môi trường `ANDROID_HOME` trỏ tới Android SDK. |
| Đăng nhập luôn báo sai email hoặc mật khẩu | Ứng dụng báo chung một câu cho mọi lỗi đăng nhập. Kiểm tra mạng, và kiểm tra `google-services.json` không phải file mẫu. |
| Đăng nhập được nhưng menu không hiện thông tin cá nhân | Kiểm tra `firebase_url` ở bước 3.4 và phần **Rules** ở bước 3.3. Nếu Firebase Console báo database đã bị tắt, bật lại hoặc tạo database mới. |
| Trang Tải nhạc không hiện | Trang y2mate do bên thứ ba vận hành, có thể bị chặn hoặc ngừng hoạt động. |

## Tác giả

**Nguyễn Phát Hưng**

Đồ án hoàn thành ngày 13/05/2023. 

## Giấy phép

Mã nguồn được phát hành theo [giấy phép MIT](LICENSE).