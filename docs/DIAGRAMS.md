# Danh mục sơ đồ — VPP Mart

Thư mục `docs/diagrams/` gồm **19 sơ đồ** phục vụ phân tích – thiết kế đồ án:

- `src/` — mã nguồn PlantUML (`.puml`) / Mermaid (`.mmd`)
- `png/` — ảnh PNG độ phân giải cao (dùng chèn vào báo cáo Word)
- `svg/` — ảnh vector SVG
- `render_diagrams.py` — script kết xuất lại toàn bộ sơ đồ

## 1. Sơ đồ tổng quan & dữ liệu

| # | Tệp | Nội dung |
|---|-----|----------|
| 01 | `01_use_case.png` | Sơ đồ Use Case tổng thể: các tác nhân **Quản lý**, **Nhân viên** và các nhóm chức năng (đăng nhập, bán hàng, hóa đơn, nhập hàng, danh mục, tìm kiếm nâng cao, thống kê, báo cáo, Excel…) |
| 02 | `02_erd.png` | Sơ đồ quan hệ thực thể (ERD) 9 bảng: `LoaiSanPham`, `NhaCungCap`, `KhachHang`, `NhanVien`, `SanPham`, `HoaDon`, `ChiTietHoaDon`, `PhieuNhap`, `ChiTietPhieuNhap` cùng khóa chính/khóa ngoại |
| 03 | `03_database_schema.png` | Lược đồ CSDL chi tiết: cột, kiểu dữ liệu, ràng buộc NOT NULL / UNIQUE / CHECK / DEFAULT |

## 2. Sơ đồ lớp & kiến trúc

| # | Tệp | Nội dung |
|---|-----|----------|
| 04 | `04_class_diagram_domain.png` | Sơ đồ lớp miền (Domain model): các entity `SanPham`, `LoaiSanPham`, `NhaCungCap`, `KhachHang`, `NhanVien`, `HoaDon`, `ChiTietHoaDon`, `PhieuNhap`, `ChiTietPhieuNhap`, enum `VaiTro`, `LoaiKhachHang`, DTO thống kê… |
| 05 | `05_class_diagram_3layer.png` | Sơ đồ lớp theo mô hình 3 lớp: `ui` → `bus` → `dao` → CSDL, các lớp tiêu biểu (`SanPhamPanel`, `SanPhamBus`, `SanPhamDAO`, `DBConnection`…) |
| 06 | `06_architecture_3layer.png` | Sơ đồ kiến trúc tổng thể 3 lớp và các package hỗ trợ (`model`, `util`, `report`, `config`, `common`) |

## 3. Sơ đồ tuần tự (Sequence)

| # | Tệp | Nội dung |
|---|-----|----------|
| 07 | `07_sequence_dang_nhap.png` | Đăng nhập: `LoginFrame` → `AuthBus` → `NhanVienDAO`; kiểm tra trạng thái tài khoản, băm SHA-256, mở `MainFrame` theo vai trò |
| 08 | `08_sequence_lap_hoa_don.png` | Lập hóa đơn: `BanHangPanel` → `HoaDonBus` → `HoaDonDAO`/`SanPhamDAO`/`KhachHangDAO`; trừ tồn kho, cộng điểm, in hóa đơn |
| 09 | `09_sequence_huy_hoa_don.png` | Hủy hóa đơn: kiểm tra quyền Quản lý + trạng thái Hoàn thành; hoàn tồn kho, trừ điểm tích lũy |
| 10 | `10_sequence_tim_kiem_nang_cao.png` | Tìm kiếm nâng cao: `AdvancedSearchBar/Dialog` → `AdvancedSearchBus` → DAO dựng câu SQL động với nhóm điều kiện AND/OR |
| 11 | `11_sequence_nhap_hang.png` | Lập phiếu nhập: `PhieuNhapFormDialog` → `PhieuNhapBus` → cộng tồn kho, cập nhật giá nhập gần nhất |
| 12 | `12_sequence_thong_ke_bao_cao.png` | Thống kê & báo cáo: `ThongKePanel`/`BaoCaoPanel` → `ThongKeBus`/`ReportBus` → xuất Excel/PDF, xem trước A4 |

## 4. Sơ đồ hoạt động (Activity)

| # | Tệp | Nội dung |
|---|-----|----------|
| 13 | `13_activity_dang_nhap.png` | Luồng đăng nhập và phân quyền hiển thị menu |
| 14 | `14_activity_lap_hoa_don.png` | Luồng bán hàng: chọn sản phẩm → giỏ hàng → khách hàng → thanh toán → lưu/in hóa đơn |
| 15 | `15_activity_nhap_hang.png` | Luồng nhập hàng: chọn NCC → thêm dòng sản phẩm → lưu phiếu → cập nhật tồn kho/giá nhập |
| 16 | `16_activity_tim_kiem_nang_cao.png` | Luồng xây dựng bộ lọc nâng cao (nhiều dòng điều kiện AND/OR) |

## 5. Sơ đồ trạng thái, điều hướng, triển khai

| # | Tệp | Nội dung |
|---|-----|----------|
| 17 | `17_state_hoa_don_phieu_nhap.png` | Trạng thái hóa đơn / phiếu nhập: **Hoàn thành ↔ Đã hủy** (điều kiện hủy, hoàn tác tồn kho & điểm) |
| 18 | `18_navigation.png` | Sơ đồ điều hướng màn hình: Đăng nhập → Dashboard → Bán hàng, Hóa đơn, Nhập hàng, Sản phẩm, Danh mục, Thống kê, Báo cáo |
| 19 | `19_deployment.png` | Sơ đồ triển khai: máy người dùng (JDK 17, fat-jar VPP Mart) → SQL Server (hoặc H2 Demo) |

## Kết xuất lại sơ đồ

```powershell
python docs/diagrams/render_diagrams.py
```

Yêu cầu Python 3 cùng thư viện đã dùng khi tạo sơ đồ (xem đầu script `render_diagrams.py`).
