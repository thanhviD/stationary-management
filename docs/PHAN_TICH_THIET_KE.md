# Phân tích & thiết kế hệ thống — VPP Mart (Quản lý bán văn phòng phẩm)

Tài liệu mô tả yêu cầu, thiết kế CSDL, kiến trúc 3 lớp, quy tắc nghiệp vụ và giao diện của ứng dụng **Quản lý bán văn phòng phẩm**. Các sơ đồ chi tiết nằm trong `docs/diagrams/` (xem `docs/DIAGRAMS.md`).

---

## 1. Phân tích yêu cầu

### 1.1. Bối cảnh & mục tiêu

Cửa hàng văn phòng phẩm cần quản lý hàng nghìn mặt hàng (bút, vở, giấy in, dụng cụ học tập, dụng cụ văn phòng, mực in, file, thiết bị văn phòng…), nhiều khách hàng (bán lẻ, bán buôn, trường học, doanh nghiệp), nhiều nhà cung cấp, nhân viên bán hàng và chủ cửa hàng. Hệ thống **VPP Mart** được xây dựng nhằm:

- Quản lý tập trung danh mục hàng hóa, khách hàng, nhà cung cấp, nhân viên.
- Thực hiện bán hàng nhanh tại quầy (POS), tự động trừ tồn kho và tích điểm khách hàng.
- Theo dõi nhập hàng, cập nhật tồn kho và giá nhập.
- Thống kê doanh thu, hàng bán chạy, tồn kho… và in báo cáo, xuất Excel/PDF.
- Phân quyền rõ ràng giữa **Quản lý** và **Nhân viên**.

### 1.2. Tác nhân (Actor)

| Tác nhân | Mô tả |
|----------|-------|
| **Quản lý** | Chủ cửa hàng / người quản trị: toàn quyền trên mọi chức năng (danh mục, nhân viên, nhập Excel, hủy hóa đơn / phiếu nhập…). |
| **Nhân viên** | Nhân viên bán hàng / thủ kho: bán hàng, lập phiếu nhập, xem/tìm kiếm sản phẩm & khách hàng, thêm/sửa khách hàng, xem thống kê – báo cáo, xuất Excel. |

### 1.3. Yêu cầu chức năng

| Nhóm | Chức năng cụ thể |
|------|------------------|
| **Đăng nhập & tài khoản** | Ứng dụng luôn khởi động ở màn hình đăng nhập; đăng nhập bằng tên đăng nhập/mật khẩu (băm SHA-256); tài khoản bị khóa không được đăng nhập; **đăng ký tài khoản mới** ngay từ màn hình đăng nhập (tên đăng nhập không khoảng trắng, không trùng; mật khẩu ≥ 6 ký tự; ghi qua thủ tục lưu trữ `sp_DangKyTaiKhoan` bằng `CallableStatement`; thành công hiện thông báo OK rồi quay về đăng nhập); đổi mật khẩu; đăng xuất quay lại màn hình đăng nhập; đóng cửa sổ làm việc hỏi xác nhận rồi thoát; hiển thị menu theo vai trò. |
| **Dashboard** | Thẻ tổng quan (doanh thu hôm nay, hóa đơn, sản phẩm sắp hết…), đồng hồ thời gian thực, biểu đồ doanh thu gần đây. |
| **Bán hàng (POS)** | Tìm/chọn sản phẩm theo lưới ảnh & danh mục; giỏ hàng; chọn khách hàng; giảm giá (%); phương thức thanh toán; tiền khách đưa – tiền thừa; lưu hóa đơn; in hóa đơn. |
| **Hóa đơn** | Danh sách, tìm kiếm/lọc; xem chi tiết; in lại; hủy hóa đơn (Quản lý). |
| **Nhập hàng** | Danh sách phiếu nhập; lập phiếu (chọn NCC, thêm dòng sản phẩm, số lượng, đơn giá nhập); in phiếu; hủy phiếu (Quản lý, với điều kiện tồn kho đủ). |
| **Sản phẩm** | Xem danh sách + ảnh, lọc theo cây danh mục (tất cả / đang kinh doanh / sắp hết / từng loại), thêm/sửa/xóa (Quản lý trừ xem/tìm kiếm), nhập/xuất Excel. |
| **Loại sản phẩm / Nhà cung cấp / Khách hàng / Nhân viên** | CRUD, tìm kiếm, khóa/mở trạng thái, kiểm tra ràng buộc tham chiếu. |
| **Tìm kiếm nâng cao** | Nhiều điều kiện kết hợp AND/OR, lưu/khôi phục bộ lọc trên từng màn hình danh mục. |
| **Thống kê** | 5 nhóm báo cáo thống kê (mục 4). |
| **Báo cáo & in ấn** | Xem trước A4, chuyển trang, phóng to/thu nhỏ, in trực tiếp, xuất PDF. |
| **Excel** | Nhập Excel (Sản phẩm, Khách hàng), xuất Excel (Sản phẩm, Khách hàng, các báo cáo thống kê), tạo file mẫu. |
| **Hệ thống** | Cấu hình kết nối CSDL (SQL Server / H2 Demo) ngay trong ứng dụng; xem **Cấu trúc cơ sở dữ liệu** (9 bảng, từng cột, kiểu dữ liệu, kích thước, cho phép NULL, số dòng) đọc trực tiếp bằng `ResultSetMetaData`; đổi mật khẩu; đăng xuất; thoát có xác nhận; thông báo lỗi thân thiện. |

### 1.4. Yêu cầu phi chức năng

- Giao diện tiếng Việt, bố cục rõ ràng, hiện đại (FlatLaf), dùng được ở độ phân giải 1366×768 trở lên.
- Dữ liệu lưu trong CSDL quan hệ, thao tác nhiều bảng phải có giao dịch (transaction) để đảm bảo toàn vẹn.
- Tầng giao diện không truy cập CSDL trực tiếp (kiểm soát bằng ArchUnit).
- Có dữ liệu mẫu phong phú (8 loại hàng, 8 nhà cung cấp, 12 khách hàng, 6 nhân viên, 40 sản phẩm, 50 hóa đơn, 12 phiếu nhập) để chạy thử ngay.

---

## 2. Thiết kế cơ sở dữ liệu

CSDL quan hệ **QuanLyBanVanPhongPham** gồm **9 bảng** (xin xem `docs/diagrams/png/02_erd.png` và `03_database_schema.png`).

### 2.1. Danh sách bảng

| # | Bảng | Khóa chính | Vai trò |
|---|------|-----------|---------|
| 1 | `LoaiSanPham` | `MaLoai` (IDENTITY) | Nhóm hàng: Bút viết, Vở - Sổ tay, Giấy in…; `TenLoai` UNIQUE |
| 2 | `NhaCungCap` | `MaNCC` (IDENTITY) | Nhà cung cấp: tên, người liên hệ, điện thoại, email, địa chỉ, trạng thái |
| 3 | `KhachHang` | `MaKH` (IDENTITY) | Khách hàng: loại (`Bán lẻ`/`Bán buôn`), điểm tích lũy ≥ 0, ngày tạo |
| 4 | `NhanVien` | `MaNV` (IDENTITY) | Tài khoản: `TenDangNhap` UNIQUE, `MatKhau` (SHA-256 64 ký tự), vai trò (`Quản lý`/`Nhân viên`), trạng thái; tài khoản mới đăng ký được thêm qua thủ tục `sp_DangKyTaiKhoan` |
| 5 | `SanPham` | `MaSP` (IDENTITY) | Sản phẩm: loại (FK), NCC (FK, có thể null), ĐVT, giá nhập, giá bán, tồn kho, mức tối thiểu, vị trí kho, ảnh, mô tả, trạng thái |
| 6 | `HoaDon` | `MaHD` (IDENTITY) | Hóa đơn: nhân viên (FK), khách hàng (FK, có thể null), ngày lập, tổng tiền, giảm giá 0–100%, thành tiền, phương thức thanh toán, trạng thái (`Hoàn thành` / `Đã hủy`) |
| 7 | `ChiTietHoaDon` | `(MaHD, MaSP)` | Dòng hóa đơn: số lượng > 0, đơn giá, thành tiền; FK tới `HoaDon`, `SanPham` |
| 8 | `PhieuNhap` | `MaPN` (IDENTITY) | Phiếu nhập: NCC (FK), nhân viên (FK), ngày nhập, tổng tiền, trạng thái (`Đã nhập` / `Đã hủy`), ghi chú |
| 9 | `ChiTietPhieuNhap` | `(MaPN, MaSP)` | Dòng phiếu nhập: số lượng > 0, đơn giá nhập, thành tiền |

### 2.2. Quan hệ

- `LoaiSanPham` 1 — n `SanPham`; `NhaCungCap` 1 — n `SanPham` (nullable).
- `HoaDon` 1 — n `ChiTietHoaDon` n — 1 `SanPham`.
- `PhieuNhap` 1 — n `ChiTietPhieuNhap` n — 1 `SanPham`.
- `NhanVien` 1 — n `HoaDon`; `KhachHang` 1 — n `HoaDon` (nullable).
- `NhanVien` 1 — n `PhieuNhap`; `NhaCungCap` 1 — n `PhieuNhap`.

### 2.3. Ràng buộc & chỉ mục

- **CHECK**: giá nhập/giá bán/tồn kho/mức tối thiểu ≥ 0; giảm giá 0–100; số lượng dòng > 0; `LoaiKH`, `VaiTro`, `GioiTinh`, `PhuongThucTT`, trạng thái hóa đơn/phiếu nhập thuộc tập giá trị cho phép.
- **UNIQUE**: `LoaiSanPham.TenLoai`, `NhanVien.TenDangNhap`.
- **INDEX**: tên sản phẩm, khóa ngoại sản phẩm, ngày lập hóa đơn, ngày nhập, mã nhân viên/khách hàng…
- **Tích hợp**: `SanPham.TenSP` được kiểm tra trùng ở tầng BUS; `KhachHang` chống trùng theo (tên, điện thoại) ở tầng BUS; xóa bị chặn nếu bản ghi đang được tham chiếu.
- Kiểu chữ tiếng Việt dùng `NVARCHAR` với hằng số `N'...'`; script tương thích SQL Server 2016+ và H2 (`MODE=MSSQLServer`).

### 2.4. Dữ liệu mẫu

- 8 loại sản phẩm; 8 nhà cung cấp; 12 khách hàng; 6 nhân viên (`admin` + `nv01`…`nv05`, trong đó `nv05` bị khóa).
- 40 sản phẩm (có ảnh `images/products/spXX.png`; 1 ngừng kinh doanh, 2 hết hàng, 4 sắp hết, 4 bán chậm).
- 50 hóa đơn (48 Hoàn thành, 2 Đã hủy, 6 hóa đơn trong ngày), 12 phiếu nhập (1 Đã hủy, 1 phiếu mới nhất có thể hủy để demo).
- Mật khẩu mẫu: `123456` (được băm SHA-256 khi nạp).
- 6 hóa đơn "hôm nay" dùng token `{{TODAY_MINUS_MINUTES:N}}`: bình thường là `now − N phút`; nếu nạp dữ liệu lúc rạng sáng (phép trừ vượt nửa đêm) thì mốc được co vào trong khoảng đã trôi qua của ngày hiện tại theo tỷ lệ `60/(60+N)`, bảo đảm báo cáo/dashboard hôm nay luôn có đủ 6 hóa đơn.

### 2.5. Thủ tục lưu trữ `sp_DangKyTaiKhoan`

- **SQL Server** (`src/main/resources/db/procedures_sqlserver.sql`): `CREATE PROCEDURE dbo.sp_DangKyTaiKhoan @TenNV, @TenDangNhap, @MatKhau, @VaiTro` — `INSERT INTO NhanVien` với `ChucVu = N'Nhân viên'`, `NgayVaoLam = CAST(GETDATE() AS DATE)`, `TrangThai = 1`; trả về `MaNV` mới qua giá trị `RETURN CAST(SCOPE_IDENTITY() AS INT)`. Script dùng `DROP PROCEDURE IF EXISTS` + `GO` + `CREATE PROCEDURE` nên chạy lại nhiều lần vẫn an toàn.
- **H2 Demo** (`src/main/resources/db/procedures_h2.sql`): H2 không hỗ trợ `CREATE PROCEDURE` kiểu T-SQL nên dùng `CREATE ALIAS IF NOT EXISTS sp_DangKyTaiKhoan FOR "com.vppmart.dao.StoredProcedures.sp_DangKyTaiKhoan"`; phương thức Java nhận `Connection` do H2 truyền vào, thực hiện cùng câu `INSERT` và trả về khóa tự sinh.
- **Gọi từ Java** (`NhanVienDAO.dangKyTaiKhoan`): dùng chung một câu lệnh `CallableStatement` cho cả hai CSDL:
  `{? = call sp_DangKyTaiKhoan(?, ?, ?, ?)}` với tham số 1 đăng ký `OUT INTEGER` (`registerOutParameter`) là `MaNV` trả về; các tham số 2–5 là họ tên, tên đăng nhập, mật khẩu đã băm SHA-256, vai trò.
- `DatabaseInitializer.ensureSchema()` luôn chạy script thủ tục theo chế độ CSDL hiện tại sau bước kiểm tra/tạo lược đồ, nên CSDL đã tồn tại từ trước cũng được bổ sung thủ tục khi khởi động ứng dụng.
- Script tổng hợp `database/QuanLyBanVanPhongPham_SQLServer.sql` (sinh bởi `database/build_sql.py`) cũng chứa sẵn thủ tục này.

---

## 3. Kiến trúc hệ thống (mô hình 3 lớp)

```
┌──────────────────────────── UI (Swing) ────────────────────────────┐
│ LoginFrame · RegisterFrame · MainFrame · DashboardPanel · BanHangPanel│
│ HoaDonPanel · NhapHangPanel · SanPhamPanel · LoaiSanPhamPanel        │
│ NhaCungCapPanel · KhachHangPanel · NhanVienPanel · ThongKePanel      │
│ BaoCaoPanel · ui.common (FormDialog, ConfirmDialog, Toast,          │
│ DatabaseStructureDialog, ConnectionSettingsDialog, AdvancedSearch*,…)│
│ ui.theme (UITheme, Icons)                                           │
└───────────────────────────────┬────────────────────────────────────┘
                                │ chỉ gọi BUS (và DatabaseBootstrap)
┌───────────────────────────────▼────────────────────────────────────┐
│ BUS: AuthBus, SanPhamBus, LoaiSanPhamBus, NhaCungCapBus,            │
│ KhachHangBus, NhanVienBus, HoaDonBus, PhieuNhapBus, ThongKeBus,     │
│ ReportBus, SchemaInfoBus, AdvancedSearchBus…  (quy tắc nghiệp vụ)  │
└───────────────────────────────┬────────────────────────────────────┘
                                │
┌───────────────────────────────▼────────────────────────────────────┐
│ DAO: SanPhamDAO, LoaiSanPhamDAO, NhaCungCapDAO, KhachHangDAO,       │
│ NhanVienDAO, HoaDonDAO, ChiTietHoaDonDAO, PhieuNhapDAO,             │
│ ChiTietPhieuNhapDAO, ThongKeDAO, SchemaInfoDAO, AdvancedSearch*DAO… │
│ (JDBC: PreparedStatement, CallableStatement, ResultSetMetaData,     │
│ transaction; StoredProcedures là alias H2 của thủ tục đăng ký)      │
└───────────────────────────────┬────────────────────────────────────┘
                                ▼
                     SQL Server / H2 (MODE=MSSQLServer)
```

- **UI** chỉ hiển thị và thu thập dữ liệu; thao tác nặng chạy nền bằng `SwingWorker` (`Components.run`), lỗi nghiệp vụ hiển thị qua `BusinessException`.
- **BUS** kiểm tra dữ liệu đầu vào, thực hiện quy tắc nghiệp vụ, điều phối nhiều DAO trong cùng giao dịch.
- **DAO** dùng `PreparedStatement` cho truy vấn/cập nhật, `CallableStatement` cho thủ tục `sp_DangKyTaiKhoan`, `ResultSetMetaData` trong `SchemaInfoDAO` để đọc cấu trúc bảng, transaction (`setAutoCommit(false)/commit/rollback`) trong `HoaDonDAO`/`PhieuNhapDAO`; ánh xạ `ResultSet` sang model; không chứa logic giao diện.
- **Hỗ trợ**: `model` (entity + DTO), `util` (ExcelHelper, PdfExporter, MoneyUtil, DateUtil, PasswordUtil, ValidateUtil…), `report` (ReportDocument, ReportRenderer, PdfExporter), `config` (DatabaseConfig, DatabaseBootstrap), `common` (ngoại lệ).
- **Cưỡng chế kiến trúc**: `ArchitectureTest` (ArchUnit) kiểm tra UI không được phụ thuộc DAO/DBConnection (trừ `AdvancedSearch*` và `DatabaseBootstrap`), BUS không phụ thuộc UI, DAO không phụ thuộc UI/BUS…

`DatabaseBootstrap` là lớp cầu duy nhất giữ cấu hình kết nối hiện tại và gọi `DatabaseInitializer` khi cần tạo lược đồ; `DatabaseInitializer` cũng chạy script thủ tục lưu trữ theo chế độ CSDL (`procedures_sqlserver.sql` hoặc `procedures_h2.sql`).

---

## 4. Quy tắc nghiệp vụ

### 4.1. Bán hàng — hóa đơn

- Mỗi dòng hóa đơn: số lượng > 0 và không vượt tồn kho hiện tại; sản phẩm phải đang kinh doanh.
- `TongTien = Σ(Số lượng × Đơn giá)`; `ThanhTien = TongTien × (1 − GiảmGiá/100)` (làm tròn theo `MoneyUtil`).
- Lưu hóa đơn trong **một giao dịch**: thêm `HoaDon` + các dòng `ChiTietHoaDon` + trừ `SanPham.SoLuongTon`.
- Nếu có khách hàng: cộng điểm `floor(ThanhTien / 10.000)` vào `KhachHang.DiemTichLuy`.
- Hủy hóa đơn: chỉ **Quản lý**, chỉ với hóa đơn đang `Hoàn thành`; trong một giao dịch: đổi trạng thái → `Đã hủy`, hoàn tồn kho từng dòng, trừ lại điểm đã cộng (không âm).

### 4.2. Nhập hàng — phiếu nhập

- Chỉ chọn nhà cung cấp đang hoạt động; mỗi dòng số lượng > 0, đơn giá nhập ≥ 0; không trùng sản phẩm trong cùng phiếu.
- Lưu phiếu trong một giao dịch: thêm `PhieuNhap` + `ChiTietPhieuNhap` + cộng tồn kho.
- Cập nhật `SanPham.GiaNhap = DonGiaNhap` của dòng nhập **chỉ khi** `GiaBan >= DonGiaNhap` (đảm bảo giá bán không thấp hơn giá nhập).
- Hủy phiếu nhập: chỉ **Quản lý**, chỉ với phiếu `Đã nhập`; kiểm tra tồn kho hiện tại đủ để trừ lại từng dòng, sau đó trừ tồn kho và đổi trạng thái → `Đã hủy`.

### 4.3. Danh mục

- **Sản phẩm**: tên không trùng, `GiaBan ≥ GiaNhap ≥ 0`, tồn kho và mức tối thiểu ≥ 0; xóa bị chặn nếu sản phẩm đã có trong hóa đơn hoặc phiếu nhập.
- **Loại sản phẩm / Nhà cung cấp**: tên không trùng; xóa bị chặn nếu đang được sản phẩm tham chiếu.
- **Khách hàng**: chống trùng (tên + điện thoại); email hợp lệ nếu có; xóa bị chặn nếu đã có hóa đơn.
- **Nhân viên**: tên đăng nhập không trùng; mật khẩu tối thiểu 6 ký tự, lưu SHA-256; không thể tự hạ quyền / tự khóa / tự xóa chính mình; luôn còn ít nhất 1 Quản lý đang hoạt động; xóa bị chặn nếu đã lập hóa đơn / phiếu nhập.
- **Tự đăng ký tài khoản** (từ màn hình đăng nhập): xem mục 4.6.

### 4.4. Phân quyền

- Quản lý: toàn quyền.
- Nhân viên: ẩn menu `Nhân viên`, `Loại sản phẩm`, `Nhà cung cấp`; khóa nút Thêm/Sửa/Xóa sản phẩm; không thấy nút Nhập Excel / Tải file mẫu; không thể hủy hóa đơn hay phiếu nhập. Giao diện hiển thị gợi ý rõ ràng và BUS vẫn kiểm tra quyền (phòng trường hợp gọi trực tiếp).

### 4.5. Tìm kiếm nâng cao (AND/OR)

- Người dùng thêm nhiều dòng điều kiện (trường, toán tử, giá trị), chọn liên kết **VÀ** hoặc **HOẶC** cho từng dòng; hỗ trợ toán tử: chứa, không chứa, bằng, khác, lớn hơn, nhỏ hơn, trong khoảng, trống/không trống…
- `AdvancedSearchBus` dựng câu `WHERE` động với `PreparedStatement` (an toàn SQL Injection), nhóm điều kiện theo liên kết; danh sách trường và kiểu dữ liệu lấy từ metadata `AdvancedSearchFields`.
- Áp dụng cho Sản phẩm, Khách hàng, Hóa đơn, Nhân viên… thông qua `AdvancedSearchBar` / `AdvancedSearchDialog`.

### 4.6. Đăng ký tài khoản (thủ tục lưu trữ + `CallableStatement`)

- Người dùng bấm **Đăng ký tài khoản mới** ở `LoginFrame` → mở `RegisterFrame` (nhãn/branding dùng chung `AuthBrandingPanel`).
- Kiểm tra phía giao diện (báo lỗi đỏ ngay dưới ô nhập và đưa con trỏ về ô lỗi) và kiểm tra lại ở `AuthBus.dangKy`:
  - Họ tên bắt buộc, 2–100 ký tự.
  - Tên đăng nhập bắt buộc, 3–30 ký tự chữ không dấu/số/`.`/`_`, **không chứa khoảng trắng**, **không trùng** (so sánh không phân biệt hoa thường bằng `UPPER(TenDangNhap)`).
  - Mật khẩu tối thiểu **6 ký tự**, xác nhận mật khẩu phải khớp.
  - Mật khẩu được băm **SHA-256** trước khi ghi CSDL.
- Ghi tài khoản bằng `NhanVienDAO.dangKyTaiKhoan(...)` → `CallableStatement` gọi thủ tục `sp_DangKyTaiKhoan`; tài khoản mới có vai trò **Nhân viên**, `TrangThai = 1`, `ChucVu = 'Nhân viên'`, `NgayVaoLam = hôm nay`; thủ tục trả về `MaNV` vừa tạo để đọc lại nhân viên.
- Sau khi thành công: hiện `JOptionPane` thông báo **Đăng ký thành công** (nút OK), đóng `RegisterFrame` và mở lại `LoginFrame` với tên đăng nhập được điền sẵn, con trỏ ở ô mật khẩu. Nút **Đã có tài khoản? Quay lại đăng nhập** cũng quay về `LoginFrame` (giữ tên đăng nhập đang nhập dở).
- Mọi lỗi nghiệp vụ/CSDL đều không làm mất dữ liệu đã nhập; các lần đăng ký lỗi không ghi thêm dòng nào vào `NhanVien`.

---

## 5. Thống kê & báo cáo

### 5.1. Năm nhóm thống kê (`ThongKeBus` + `ThongKePanel`)

| Nhóm | Nội dung | Biểu đồ |
|------|----------|---------|
| **Doanh thu** | Doanh thu theo kỳ (chọn Từ ngày – Đến ngày); ≤ 62 ngày thống kê theo ngày, trên 62 ngày gộp theo tháng; tổng doanh thu, số hóa đơn, trung bình mỗi hóa đơn | Cột (doanh thu) + đường (số hóa đơn) |
| **Sản phẩm bán chạy** | Top sản phẩm theo số lượng bán / doanh thu trong kỳ | Biểu đồ cột ngang |
| **Doanh thu theo loại hàng** | Tỷ trọng doanh thu từng loại sản phẩm | Biểu đồ tròn |
| **Khách hàng thanh toán nhiều** | Top khách hàng theo tổng chi tiêu, số hóa đơn, điểm tích lũy | Bảng |
| **Tồn kho** | Tồn kho hiện tại, giá trị tồn, trạng thái (Hết hàng / Sắp hết / Còn hàng / Ngừng bán) | Thẻ tổng quan + bảng |

- Dữ liệu thống kê lấy từ `HoaDon` có `TrangThai = N'Hoàn thành'` (không tính hóa đơn đã hủy).
- Mỗi báo cáo có nút **Xuất Excel** (`ThongKeBus.xuatExcelDoanhThu / SanPhamBanChay / DoanhThuTheoLoai / KhachHang / TonKho`).

### 5.2. Báo cáo & in ấn (`BaoCaoPanel`, `ReportBus`, `ReportPreviewDialog`)

- Các báo cáo: hóa đơn bán hàng, phiếu nhập hàng, báo cáo doanh thu theo kỳ, báo cáo tồn kho, top sản phẩm bán chạy, top khách hàng…
- `ReportPreviewDialog`: xem trước trang A4 nhiều trang, điều hướng trang, zoom, in (`PrinterJob`) và xuất PDF (`PdfExporter` dùng OpenPDF + font Noto Sans hiển thị tiếng Việt).
- File mẫu: `docs/samples/MauHoaDon_HD000050.pdf`, `MauBaoCaoDoanhThu.pdf`, `MauBaoCaoTonKho.pdf`.

---

## 6. Nhập / xuất Excel

- `ExcelHelper`: ghi file có tiêu đề, dòng tiêu đề cột, định dạng cột tiền/số, tự động độ rộng; `readRows` tìm dòng tiêu đề theo tên cột nên đọc được cả file mẫu (có tiêu đề) lẫn file dữ liệu.
- **Nhập sản phẩm / khách hàng**: `ExcelImportResult` ghi nhận tổng số dòng, số dòng thành công, danh sách lỗi kèm số dòng; dòng lỗi không chặn các dòng hợp lệ khác. `ImportResultDialog` hiển thị kết quả.
- **File mẫu**: `SanPhamBus.xuatFileMau`, `KhachHangBus.xuatFileMau` tạo workbook gồm sheet dữ liệu (tiêu đề cột) và sheet **Hướng dẫn**.
- Thư mục `docs/samples/` chứa sẵn file mẫu và dữ liệu mẫu để demo.

---

## 7. Thiết kế giao diện

### 7.1. Cấu trúc màn hình

- **LoginFrame**: bố cục 2 cột (thương hiệu + form đăng nhập), nút điền nhanh tài khoản demo, nút **Đăng ký tài khoản mới**, liên kết cấu hình kết nối; là màn hình đầu tiên khi khởi động và là nơi quay về khi đăng xuất/đăng ký thành công.
- **RegisterFrame**: cùng bố cục 2 cột với `AuthBrandingPanel`; các ô Họ và tên, Tên đăng nhập, Mật khẩu, Xác nhận mật khẩu (có placeholder, icon, con trỏ lỗi); nút Đăng ký và liên kết quay lại đăng nhập.
- **MainFrame**: thanh bên (logo, menu theo vai trò, thông tin người dùng, đổi mật khẩu/đăng xuất), thanh tiêu đề trang, vùng nội dung `CardLayout` chứa các panel; `JMenuBar` có mnemonic và phím tắt (Alt+F4 thoát, F1 hướng dẫn, Ctrl+Shift+D cấu trúc CSDL, Ctrl+Shift+P đổi mật khẩu, Ctrl+Shift+L đăng xuất); menu người dùng là `JPopupMenu`; đóng cửa sổ bằng `WindowAdapter.windowClosing` hiện hộp thoại xác nhận trước khi thoát (`setDefaultCloseOperation(DO_NOTHING_ON_CLOSE)`).

| Màn hình | Điểm nhấn |
|----------|-----------|
| `DashboardPanel` | Thẻ KPI, đồng hồ cập nhật mỗi giây (Timer), biểu đồ doanh thu gần đây, danh sách sản phẩm sắp hết |
| `BanHangPanel` | Lưới sản phẩm có ảnh, chip danh mục (WrapLayout nhiều dòng), ô tìm kiếm, giỏ hàng, khách hàng, tính tiền |
| `HoaDonPanel`, `NhapHangPanel` | Bộ lọc ngày (DatePicker), trạng thái, bảng danh sách, nút xem/in/hủy, phân trang dữ liệu gọn |
| `SanPhamPanel` | **Tree view** lọc nhanh bên trái (Tất cả / Đang kinh doanh / Sắp hết / Loại hàng), bảng có ảnh, tìm kiếm nâng cao, nhập/xuất Excel |
| `KhachHangPanel`, `NhanVienPanel`, `LoaiSanPhamPanel`, `NhaCungCapPanel` | CRUD + tìm kiếm + tìm kiếm nâng cao, badge trạng thái, ràng buộc phân quyền |
| `ThongKePanel` | Thanh lọc dùng chung (khoảng ngày, preset 7/30/90 ngày) + **JTabbedPane** 5 tab thống kê |
| `BaoCaoPanel` | Danh sách báo cáo + xem trước/in/PDF/Excel |

### 7.2. Thành phần giao diện dùng chung (`ui.common`, `ui.theme`)

- `UITheme`: bảng màu thương hiệu (xanh lá), font Segoe UI, bo góc FlatLaf.
- `Icons`: icon SVG theo tên và kích thước.
- `FormDialog`: khung hộp thoại thêm/sửa thống nhất (header gradient, footer Hủy/Lưu, dòng lỗi); các form: `SanPhamFormDialog`, `LoaiSanPhamFormDialog`, `NhaCungCapFormDialog`, `KhachHangFormDialog`, `NhanVienFormDialog`, `PhieuNhapFormDialog`, `ProductPickerDialog`.
- `ConfirmDialog` (xác nhận nguy hiểm/xóa/thoát), `Toast` (thông báo góc màn hình), `ReportPreviewDialog`, `AdvancedSearchDialog/Bar`, `DatePickerField` (LGoodDatePicker + lịch), `ImportResultDialog`, `ConnectionSettingsDialog` (`JRadioButton` + `ButtonGroup` chọn SQL Server / H2 Demo), `DatabaseStructureDialog` (danh sách 9 bảng bên trái + bảng cột bên phải, đọc bằng `ResultSetMetaData`), `DoiMatKhauDialog`.
- `Components`: factory tạo nút, ô nhập, bảng, badge, tiện ích bất đồng bộ (`run`).
- Bố cục biểu mẫu: `Components.fieldGroup` + `Components.formRow` (GridBagLayout chia đều cột, giãn hết chiều ngang) đảm bảo nhãn luôn căn trái và các ô nhập rộng bằng nhau.

### 7.3. Quy ước màu trạng thái

| Trạng thái | Màu badge |
|-----------|-----------|
| Còn hàng / Đang hoạt động / Hoàn thành / Đã nhập | Xanh lá |
| Sắp hết | Cam |
| Hết hàng / Đã hủy / Ngừng bán / Ngừng hoạt động | Đỏ |
| Thông tin / Khác | Xám |

---

## 8. Kiểm thử & đảm bảo chất lượng

- **Kiểm thử tự động**: 38 test JUnit 5 (chạy trên H2 riêng của `TestDb`, không ảnh hưởng dữ liệu thật), gồm:
  - `ArchitectureTest` (10 test, ArchUnit): quy tắc phụ thuộc 3 lớp.
  - `NghiepVuTest` (9): hóa đơn, hủy hóa đơn, phiếu nhập, hủy phiếu nhập, xóa có tham chiếu, tự hạ quyền/khóa, còn ít nhất 1 quản lý.
  - `TimKiemNangCaoTest` (4): AND/OR trên nhiều trường.
  - `ExcelAndReportTest` (8): nhập/xuất Excel, tạo PDF, nội dung báo cáo.
  - `SeedDataSmokeTest` (3): dữ liệu mẫu, đăng nhập, số lượng bản ghi, 6 hóa đơn hôm nay kể cả khi nạp lúc rạng sáng.
  - `TaiKhoanVaSchemaTest` (4): đăng ký tài khoản qua thủ tục lưu trữ `sp_DangKyTaiKhoan` (`CallableStatement`), các trường hợp dữ liệu không hợp lệ (trùng, khoảng trắng, tên quá ngắn, mật khẩu yếu, xác nhận lệch, họ tên rỗng), đọc cấu trúc 9 bảng / 73 cột bằng `ResultSetMetaData` (tên cột chuẩn, kiểu, kích thước, cho phép NULL, số dòng).
- **Kiểm thử giao diện thủ công**: đã chụp và rà soát toàn bộ màn hình chính, các hộp thoại (thêm/sửa sản phẩm, nhân viên, khách hàng, phiếu nhập, chọn sản phẩm, đổi mật khẩu, tìm kiếm nâng cao, xác nhận, xem trước báo cáo, cấu hình kết nối, **đăng ký tài khoản**, **cấu trúc CSDL**, **xác nhận thoát**) và giao diện nhân viên ở cả hai vai trò; không có lỗi hiển thị runtime.
- **Dữ liệu demo**: script `database/QuanLyBanVanPhongPham_SQLServer.sql` và `src/main/resources/db/data.template.sql` được tạo tự động bởi bộ sinh dữ liệu, đảm bảo nhất quán tồn kho – hóa đơn – phiếu nhập – điểm tích lũy.

---

## 9. Hướng phát triển

- Xuất/nhập phiếu nhập, hóa đơn từ Excel; gửi hóa đơn qua email.
- Mã vạch sản phẩm (barcode) cho POS; in tem kệ.
- Đăng nhập bằng mã PIN / vân tay cho máy POS; phân quyền chi tiết theo từng chức năng.
- Đồng bộ nhiều chi nhánh qua SQL Server; sao lưu và phục hồi CSDL trong ứng dụng.
- Tối ưu báo cáo lớn bằng truy vấn tổng hợp và phân trang.
