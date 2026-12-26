# VPP Mart — Quản lý bán văn phòng phẩm

Đồ án Java Swing quản lý cửa hàng bán văn phòng phẩm, xây dựng theo mô hình **3 lớp (UI → BUS → DAO → CSDL)** với CSDL quan hệ **SQL Server** (và chế độ **H2 Demo** chạy ngay không cần cài đặt).

> Đề tài được chuyển từ "quản lý buôn bán thực phẩm" sang **"quản lý bán văn phòng phẩm"**, vẫn bám sát đầy đủ các tiêu chí chấm trong `yeu_cau_do_an_java.docx` và bổ sung các nội dung theo phạm vi ôn tập của môn: lập trình Swing nâng cao (WindowListener, menu, JTabbedPane, JRadioButton, timer…) và JDBC (PreparedStatement, CallableStatement + thủ tục lưu trữ, ResultSetMetaData, transaction), kèm luồng đăng ký tài khoản từ màn hình đăng nhập.

---

## 1. Tính năng chính

| Nhóm | Chức năng |
|------|-----------|
| **Bán hàng (POS)** | Chọn sản phẩm theo lưới ảnh + danh mục, giỏ hàng, chọn khách hàng (tích điểm), giảm giá, tính tiền thừa, lưu hóa đơn (trừ tồn kho, cộng điểm), in hóa đơn |
| **Hóa đơn** | Xem danh sách, lọc theo trạng thái/ngày/từ khóa, xem chi tiết, in lại, hủy hóa đơn (hoàn tồn kho + trừ điểm khách) |
| **Nhập hàng** | Lập phiếu nhập từ nhà cung cấp, thêm sản phẩm vào phiếu, lưu phiếu (cộng tồn kho, cập nhật giá nhập nếu hợp lệ), hủy phiếu nhập |
| **Danh mục** | CRUD + tìm kiếm cho **Sản phẩm, Loại sản phẩm, Nhà cung cấp, Khách hàng, Nhân viên**; kiểm tra ràng buộc trước khi xóa |
| **Tìm kiếm nâng cao** | Nhiều điều kiện kết hợp **VÀ / HOẶC** (AND/OR), hỗ trợ khoảng số, ngày, chứa/không chứa… cho từng danh mục |
| **Thống kê** | 5 nhóm thống kê: Doanh thu theo thời gian (biểu đồ cột/đường), Sản phẩm bán chạy, Doanh thu theo loại hàng (biểu đồ tròn), Khách hàng thanh toán nhiều, Tồn kho; tự tổng hợp theo ngày (≤ 62 ngày) hoặc theo tháng |
| **Báo cáo — in ấn** | Xem trước báo cáo khổ A4 (phóng to/thu nhỏ, chuyển trang), in trực tiếp, xuất PDF (hóa đơn, doanh thu, tồn kho, sản phẩm bán chạy, khách hàng, …) |
| **Excel** | Nhập / xuất Excel cho Sản phẩm và Khách hàng, tải file mẫu kèm sheet hướng dẫn, báo cáo kết quả nhập theo từng dòng; xuất Excel cho tất cả báo cáo thống kê |
| **Tài khoản** | Ứng dụng mở ở màn hình **đăng nhập**; **đăng ký tài khoản mới** (vai trò Nhân viên) với kiểm tra tên đăng nhập không khoảng trắng/không trùng, mật khẩu ≥ 6 ký tự; ghi bằng thủ tục lưu trữ `sp_DangKyTaiKhoan` (`CallableStatement`), thông báo thành công rồi quay về đăng nhập; đổi mật khẩu (SHA-256); đăng xuất về màn hình đăng nhập |
| **Khác** | Dashboard tổng quan + đồng hồ, phân quyền, **Cấu trúc CSDL** (đọc 9 bảng bằng `ResultSetMetaData`), cấu hình kết nối CSDL (SQL Server / H2 Demo), nhật ký, thông báo Toast, xác nhận khi đóng cửa sổ (`WindowAdapter`), phím tắt/mnemonic, biểu mẫu bo góc hiện đại |

---

## 2. Công nghệ sử dụng

- **Java 17** (biên dịch với `--release 17`), giao diện **Java Swing**.
- **FlatLaf 3.5.4** + FlatLaf Extras (giao diện phẳng hiện đại, icon SVG).
- **JFreeChart 1.5.4** (biểu đồ thống kê).
- **Apache POI 5.3.0** (nhập/xuất Excel `.xlsx`).
- **OpenPDF 1.3.39** + font Noto Sans (xuất PDF, in ấn).
- **LGoodDatePicker 11.2.1** (chọn ngày).
- **SQL Server JDBC 12.8.1** và **H2 2.3.232** (`MODE=MSSQLServer`, chế độ demo).
- **JUnit 5.11.3** + **ArchUnit 1.3.0** (kiểm thử nghiệp vụ và kiến trúc 3 lớp).
- **Maven** (đóng gói fat-jar bằng `maven-shade-plugin`).

---

## 3. Cấu trúc thư mục

```
WebJavaProject
├── pom.xml
├── README.md
├── yeu_cau_do_an_java.docx          # Đề cương / tiêu chí chấm
├── database/
│   └── QuanLyBanVanPhongPham_SQLServer.sql   # Script tạo CSDL + dữ liệu mẫu cho SQL Server
├── docs/
│   ├── PHAN_TICH_THIET_KE.md        # Phân tích thiết kế hệ thống
│   ├── DIAGRAMS.md                  # Danh mục 19 sơ đồ (UML, ERD, kiến trúc…)
│   ├── diagrams/                    # Nguồn + PNG + SVG của 19 sơ đồ
│   └── samples/                     # File Excel mẫu / dữ liệu mẫu / PDF mẫu
├── src/
│   ├── main/java/com/vppmart/
│   │   ├── App.java                 # Điểm khởi chạy
│   │   ├── config/                  # DatabaseConfig, DatabaseBootstrap
│   │   ├── model/                   # Entity + DTO (ImportResult, ThongKe…)
│   │   ├── dao/                     # Tầng truy xuất CSDL (JDBC)
│   │   ├── bus/                     # Tầng nghiệp vụ
│   │   ├── report/                  # Sinh báo cáo (ReportDocument, PDF)
│   │   ├── util/                    # ExcelHelper, PdfExporter, MoneyUtil, DateUtil…
│   │   ├── common/                  # BusinessException, DataAccessException
│   │   └── ui/                      # Tầng giao diện (theme, common, login, main, dialog)
│   ├── main/resources/
│   │   ├── database.properties      # Cấu hình kết nối mặc định (SQL Server)
│   │   ├── db/schema.sql            # Lược đồ 9 bảng
│   │   ├── db/data.template.sql     # Dữ liệu mẫu
│   │   ├── db/procedures_sqlserver.sql  # Thủ tục lưu trữ sp_DangKyTaiKhoan (SQL Server)
│   │   ├── db/procedures_h2.sql     # CREATE ALIAS tương đương cho H2 Demo
│   │   ├── icons/, images/products/, fonts/
│   └── test/java/com/vppmart/       # 38 kiểm thử (nghiệp vụ, kiến trúc, Excel/Report, tài khoản & metadata…)
└── target/QuanLyBanVanPhongPham.jar # Fat-jar (sau khi build)
```

---

## 4. Yêu cầu môi trường và cách chạy

### 4.1. Yêu cầu

- **JDK 17 trở lên** (đã chạy thử với JDK 21) và **Maven 3.8+**.
- (Tùy chọn) **SQL Server 2019/2022** nếu muốn dùng CSDL thật; nếu chưa cài, ứng dụng có sẵn chế độ **H2 Demo**.

### 4.2. Build

```powershell
mvn clean package
```

Sinh ra `target/QuanLyBanVanPhongPham.jar` (fat-jar đã gồm toàn bộ thư viện và tài nguyên).

### 4.3. Chạy ứng dụng

```powershell
java -jar target/QuanLyBanVanPhongPham.jar
```

Khi khởi động, ứng dụng đọc cấu hình theo thứ tự ưu tiên:

1. File `config/database.properties` trong thư mục chạy (nếu có).
2. File mặc định `database.properties` trong jar.

Mặc định là **SQL Server** tại `localhost:1433`, CSDL `QuanLyBanVanPhongPham`, tài khoản `sa / 123456`.

#### Cách A — Dùng SQL Server (khuyến nghị khi chấm CSDL)

1. Mở **SQL Server Management Studio** (hoặc `sqlcmd`) và chạy script:
   `database/QuanLyBanVanPhongPham_SQLServer.sql`
   (script tạo database `QuanLyBanVanPhongPham`, 9 bảng, khóa ngoại, dữ liệu mẫu và thủ tục lưu trữ `dbo.sp_DangKyTaiKhoan`).
2. Nếu tài khoản `sa`/mật khẩu khác, sửa trong hộp thoại **Cấu hình kết nối** khi ứng dụng báo chưa kết nối được, hoặc tạo file `config/database.properties`, ví dụ:

```properties
app.db.mode=SQL_SERVER
app.db.host=localhost
app.db.port=1433
app.db.name=QuanLyBanVanPhongPham
app.db.user=sa
app.db.password=123456
app.db.auth=SQL
app.db.encrypt=true
app.db.trustServerCertificate=true
```

3. Nếu CSDL còn trống, ứng dụng tự tạo bảng và nạp dữ liệu mẫu (chỉ chạy khi bảng chưa tồn tại).
4. Mỗi lần khởi động, ứng dụng tự cài/đặt lại thủ tục `dbo.sp_DangKyTaiKhoan` theo script `db/procedures_sqlserver.sql` (idempotent), kể cả khi CSDL đã có dữ liệu trước đó.

#### Cách B — Chạy ngay bằng H2 Demo (không cần cài SQL Server)

- Tại hộp thoại **"Chưa kết nối được cơ sở dữ liệu"**, chọn chế độ **H2 Demo** rồi bấm **Lưu và kết nối** (cấu hình sẽ được ghi vào `config/database.properties`). Ứng dụng tự tạo file `data/vppmart.mv.db` trong thư mục chạy, nạp dữ liệu mẫu và tạo alias `sp_DangKyTaiKhoan` (ánh xạ tới lớp Java `StoredProcedures`) để dùng chung câu gọi `CallableStatement` với SQL Server.
- Hoặc tạo sẵn `config/database.properties`:

```properties
app.db.mode=H2_DEMO
app.db.h2Path=./data/vppmart
```

### 4.4. Tài khoản đăng nhập mẫu

| Tên đăng nhập | Mật khẩu | Vai trò | Ghi chú |
|---------------|----------|---------|---------|
| `admin` | `123456` | Quản lý | Toàn quyền |
| `nv01`, `nv02`, `nv03`, `nv04` | `123456` | Nhân viên | Đang làm việc |
| `nv05` | `123456` | Nhân viên | Bị khóa (dùng để thử chặn đăng nhập) |

Màn hình đăng nhập có sẵn nút điền nhanh tài khoản demo và nút **Đăng ký tài khoản mới** để tự tạo tài khoản Nhân viên đang hoạt động (ví dụ `demo.user01` / `123456`).

---

## 5. Phân quyền

| Chức năng | Quản lý | Nhân viên |
|-----------|:------:|:---------:|
| Dashboard, xem/tìm kiếm sản phẩm, khách hàng | ✔ | ✔ |
| Bán hàng (lập hóa đơn), lập phiếu nhập | ✔ | ✔ |
| Thêm / sửa khách hàng | ✔ | ✔ |
| Thống kê, báo cáo, in ấn, xuất Excel | ✔ | ✔ |
| Thêm / sửa / xóa sản phẩm | ✔ | ✘ |
| Quản lý Loại sản phẩm, Nhà cung cấp, Nhân viên | ✔ | ✘ (ẩn menu) |
| Nhập Excel sản phẩm / khách hàng, tải file mẫu | ✔ | ✘ |
| Hủy hóa đơn / hủy phiếu nhập | ✔ | ✘ |
| Tự đăng ký tài khoản mới từ màn hình đăng nhập (vai trò Nhân viên) | ✔ | ✔ |

Ràng buộc nghiệp vụ khác: không thể tự hạ quyền / khóa / xóa chính mình; luôn phải còn ít nhất 1 Quản lý đang hoạt động; mật khẩu lưu dạng băm **SHA-256**; giá bán ≥ giá nhập. Tài khoản tự đăng ký luôn có vai trò **Nhân viên** và đang hoạt động (Quản lý có thể khóa/đổi vai trò sau trong mục Nhân viên).

---

## 6. Kiến trúc 3 lớp và CSDL

```
UI (Swing)  ──►  BUS (nghiệp vụ, kiểm tra dữ liệu)  ──►  DAO (JDBC)  ──►  SQL Server / H2
```

- **UI** chỉ gọi **BUS**; không được import DAO hay tự mở kết nối (trừ lớp cầu `config.DatabaseBootstrap` và tìm kiếm nâng cao dùng chung). Điều này được kiểm tra tự động bằng **ArchUnit** (`ArchitectureTest`).
- **DAO** chỉ làm việc với CSDL, không chứa giao diện: dùng `PreparedStatement` cho truy vấn/cập nhật, **`CallableStatement`** (`{? = call sp_DangKyTaiKhoan(?, ?, ?, ?)}`) cho thủ tục lưu trữ đăng ký, **`ResultSetMetaData`** trong `SchemaInfoDAO` để đọc cấu trúc bảng, và **transaction** (`setAutoCommit(false)`, `commit`, `rollback`) khi lưu/hủy hóa đơn và phiếu nhập.
- **BUS** chứa toàn bộ quy tắc nghiệp vụ: lập/hủy hóa đơn, lập/hủy phiếu nhập, tích điểm, cập nhật tồn kho & giá nhập, kiểm tra trùng, ràng buộc xóa, phân quyền, đăng ký tài khoản…
- **CSDL gồm 9 bảng**: `LoaiSanPham`, `NhaCungCap`, `KhachHang`, `NhanVien`, `SanPham`, `HoaDon`, `ChiTietHoaDon`, `PhieuNhap`, `ChiTietPhieuNhap` (chi tiết xem `docs/diagrams/png/02_erd.png` và `03_database_schema.png`) và **01 thủ tục lưu trữ** `sp_DangKyTaiKhoan` (SQL Server: `db/procedures_sqlserver.sql`; H2 Demo: alias trong `db/procedures_h2.sql`).

---

## 7. Đối chiếu tiêu chí chấm (`yeu_cau_do_an_java.docx`)

| Tiêu chí | Điểm | Minh chứng trong đồ án |
|----------|:---:|-------------------------|
| Thiết kế Database đúng | Bắt buộc (sai → 0đ) | 9 bảng chuẩn hóa, khóa chính/khóa ngoại, ràng buộc CHECK/UNIQUE; `database/QuanLyBanVanPhongPham_SQLServer.sql`, `src/main/resources/db/schema.sql`, sơ đồ `02_erd.png`, `03_database_schema.png` |
| Mô hình 3 lớp có truy xuất CSDL | Bắt buộc (sai → 0đ) | Package `ui → bus → dao`; `ArchitectureTest` (ArchUnit) chặn vi phạm; sơ đồ `05_class_diagram_3layer.png`, `06_architecture_3layer.png` |
| Đầy đủ xem, thêm, sửa, xóa, tìm kiếm | 5đ | Các panel `SanPhamPanel`, `LoaiSanPhamPanel`, `NhaCungCapPanel`, `KhachHangPanel`, `NhanVienPanel`, `HoaDonPanel`, `NhapHangPanel`; CRUD + tìm kiếm từng danh mục |
| Form đẹp, hợp lý, dùng control hay/mới lạ | 1đ | Giao diện FlatLaf bo góc; **menu bên** + phân quyền, **tree view** lọc sản phẩm, **tab** thống kê, **timer** đồng hồ Dashboard, **hình ảnh** sản phẩm, biểu đồ JFreeChart, DatePicker, Toast, Dashboard… |
| Tìm kiếm nâng cao (AND, OR…) | 1đ | `AdvancedSearchDialog`, `AdvancedSearchBar`, `AdvancedSearchBus` — nhiều điều kiện kết hợp VÀ/HOẶC cho Sản phẩm, Khách hàng, Hóa đơn, Nhân viên… (`TimKiemNangCaoTest`) |
| Thống kê (tối thiểu 3 hàm) | 2đ | `ThongKeBus` + `ThongKePanel` với **5 nhóm thống kê**: doanh thu theo kỳ, sản phẩm bán chạy, doanh thu theo loại hàng (biểu đồ tròn), khách hàng thanh toán nhiều, tồn kho |
| Report (in ấn) | 1đ | `ReportPreviewDialog` xem trước A4 + in + xuất PDF; hóa đơn, phiếu nhập, báo cáo doanh thu, tồn kho, sản phẩm bán chạy, khách hàng… (`docs/samples/*.pdf`) |
| Import / Export Excel | 1đ | `SanPhamBus`, `KhachHangBus` (nhập + xuất + file mẫu), `ThongKeBus` (xuất Excel từng báo cáo), `ExcelHelper`, `ImportResultDialog`; mẫu tại `docs/samples/` |
| Sáng tạo | 1đ | Dashboard trực quan + đồng hồ; POS chọn hàng theo lưới ảnh; tìm kiếm nâng cao trực quan; báo cáo A4 có xem trước; Toast; phân quyền hiển thị theo vai trò; cấu hình kết nối trong ứng dụng; chế độ H2 Demo; tự đăng ký tài khoản qua thủ tục lưu trữ chạy chung SQL Server/H2; xem cấu trúc CSDL bằng ResultSetMetaData; kiểm thử tự động (38 test + ArchUnit) |

### 7.1. Đối chiếu phạm vi ôn tập (4 PDF: Ôn tập OOP, Lập trình Winform/Swing, Kết nối CSDL)

| Nhóm nội dung trong slide | Nội dung đã áp dụng trong ứng dụng |
|---------------------------|-------------------------------------|
| Java Swing cơ bản (AWT vs Swing, `JFrame`, `JButton`, xử lý sự kiện) | `LoginFrame`, `RegisterFrame`, `MainFrame`, các panel/hộp thoại kế thừa `JFrame`/`JDialog`; sự kiện `ActionListener`, `ListSelectionListener`, `MouseAdapter`, `WindowAdapter`… |
| Lập trình Winform/Swing nâng cao (PDF "Lap trinh Winform" là slide Java Swing): `try/catch/finally/throw`, `WindowListener`/`WindowAdapter` + xác nhận đóng, `JPanel/JLabel/JTextField/JButton` (icon, mnemonic, tooltip), `JOptionPane`, `JCheckBox`, `JRadioButton` + `ButtonGroup`, `JComboBox`, `JTable/DefaultTableModel` + `JScrollPane`, `JMenuBar/JMenu/JMenuItem` (accelerator, mnemonic)/`JPopupMenu`, `BorderLayout/FlowLayout/GridLayout/CardLayout`, `JTabbedPane`, `Timer` | Đóng cửa sổ chính bắt bằng `WindowAdapter.windowClosing` → xác nhận thoát (`MainFrame`); menu đầy đủ **mnemonic** + **accelerator** (Alt+F4, F1, Ctrl+Shift+D/P/L); `JPopupMenu` trên nút người dùng; `JRadioButton` + `ButtonGroup` trong `ConnectionSettingsDialog`; `JTabbedPane` trong `ThongKePanel`; `Timer` đồng hồ Dashboard; `CardLayout` vùng nội dung; nút có icon + tooltip; ô nhập có placeholder/icon; `JOptionPane` thông báo đăng ký thành công; ngoại lệ `BusinessException`/`DataAccessException` được bắt và hiển thị thân thiện |
| JDBC (`KetNoiCSDL`): `DriverManager`, `Statement`, `PreparedStatement`, `CallableStatement` + stored procedure, `ResultSetMetaData`, transaction | `DBConnection` dùng `DriverManager`; DAO dùng `PreparedStatement`; đăng ký tài khoản gọi thủ tục `sp_DangKyTaiKhoan` bằng `CallableStatement` (`{? = call ...}`) trên cả SQL Server và H2 Demo; **Hệ thống → Cấu trúc cơ sở dữ liệu** (`SchemaInfoDAO` → `SchemaInfoBus` → `DatabaseStructureDialog`) đọc 9 bảng/73 cột bằng `ResultSetMetaData`; lưu/hủy hóa đơn & phiếu nhập dùng transaction `setAutoCommit(false)` + `commit`/`rollback` |
| Bài tập đăng nhập — đăng ký (`KetNoiCSDL`) | Khởi động vào `LoginFrame`; đăng xuất quay lại `LoginFrame`; nút **Đăng ký tài khoản mới** mở `RegisterFrame`; kiểm tra tên đăng nhập không khoảng trắng, không trùng (không phân biệt hoa thường), 3–30 ký tự; mật khẩu ≥ 6 ký tự, xác nhận khớp, họ tên bắt buộc; băm SHA-256 trước khi lưu; gọi thủ tục lưu trữ bằng `CallableStatement`; thành công hiện thông báo **OK** rồi quay về `LoginFrame` với tên đăng nhập điền sẵn; đóng cửa sổ làm việc chính hỏi xác nhận rồi thoát |

---

## 8. Kiểm thử

```powershell
mvn test "-Djava.awt.headless=true" "-Dfile.encoding=UTF-8"
```

Kết quả hiện tại: **38/38 test đạt**:

- `ArchitectureTest` (10 test): kiểm tra quy tắc phụ thuộc 3 lớp bằng ArchUnit.
- `NghiepVuTest` (9): hóa đơn (trừ tồn, tích điểm), hủy hóa đơn, phiếu nhập, hủy phiếu nhập, xóa bị chặn khi có tham chiếu, phân quyền nhân viên.
- `TimKiemNangCaoTest` (4): tìm kiếm AND/OR.
- `ExcelAndReportTest` (8): đọc/ghi Excel, xuất PDF, nội dung báo cáo.
- `SeedDataSmokeTest` (3): dữ liệu mẫu và kết nối (6 hóa đơn "hôm nay" luôn nằm trong ngày hiện tại kể cả khi nạp dữ liệu lúc rạng sáng).
- `TaiKhoanVaSchemaTest` (4): đăng ký tài khoản qua thủ tục `sp_DangKyTaiKhoan` (`CallableStatement`), kiểm tra dữ liệu đăng ký (trùng, khoảng trắng, mật khẩu ngắn, xác nhận lệch…), đọc cấu trúc 9 bảng bằng `ResultSetMetaData` (số cột, kiểu, kích thước, cho phép NULL, số dòng).

---

## 9. Tài liệu và file mẫu

- `docs/PHAN_TICH_THIET_KE.md` — phân tích yêu cầu, thiết kế CSDL, kiến trúc, nghiệp vụ, giao diện.
- `docs/DIAGRAMS.md` — mô tả 19 sơ đồ trong `docs/diagrams/` (Use Case, ERD, Class, Sequence, Activity, State, Deployment…).
- `docs/samples/`:
  - `MauNhapSanPham.xlsx`, `MauNhapKhachHang.xlsx` — file mẫu do ứng dụng tạo (kèm sheet hướng dẫn).
  - `DuLieuMau_SanPham.xlsx` (6 dòng hợp lệ + 1 dòng trùng tên để minh họa báo lỗi), `DuLieuMau_KhachHang.xlsx` (4 dòng hợp lệ + 1 dòng email sai).
  - `MauHoaDon_HD000050.pdf`, `MauBaoCaoDoanhThu.pdf`, `MauBaoCaoTonKho.pdf` — PDF xuất từ ứng dụng.

> Gợi ý demo: mở **Sản phẩm → Nhập Excel**, chọn `docs/samples/DuLieuMau_SanPham.xlsx` để xem bảng kết quả nhập (dòng hợp lệ được thêm, dòng lỗi được báo rõ lý do).
