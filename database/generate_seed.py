"""Sinh du lieu mau cho VPP Mart ra file src/main/resources/db/data.template.sql.

Du lieu ngay thang duoc sinh tuong doi so voi thoi diem chay (token {{NOW_MINUS_DAYS:n}} ...)
de dashboard / thong ke luon co so lieu khi demo du an.

Chay:  python database/generate_seed.py
"""
from __future__ import annotations

import random
from collections import Counter
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "src" / "main" / "resources" / "db" / "data.template.sql"

PWD_123456 = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92"


def q(s: str) -> str:
    return "N'" + s.replace("'", "''") + "'"


def n(s: str | None) -> str:
    return "NULL" if s is None else q(s)


# ---------------------------------------------------------------------------
# 1. Danh muc
# ---------------------------------------------------------------------------
CATEGORIES = [
    ("Bút viết", "Bút bi, bút gel, bút chì, bút xoá, bút dạ quang,..."),
    ("Vở - Sổ tay", "Vở học sinh, vở Campus, sổ tay, sổ ghi chép"),
    ("Giấy in - Giấy văn phòng", "Giấy A4, A3, giấy note, giấy nhớ"),
    ("Dụng cụ học tập", "Thước, êke, compa, tẩy, hộp bút, máy tính khoa học"),
    ("Dụng cụ văn phòng", "Bấm kim, ghim, kẹp bướm, băng dính, kéo, hồ dán"),
    ("Mực in - Hộp mực", "Hộp mực laser, mực in phun cho máy in văn phòng"),
    ("File - Bìa hồ sơ", "File lưu tài liệu, bìa lá, kẹp file"),
    ("Máy tính - Thiết bị văn phòng", "Máy tính cầm tay, máy tính bàn, đục lỗ, khay tài liệu"),
]

SUPPLIERS = [
    ("Công ty CP Văn phòng phẩm Hồng Hà", "Nguyễn Thị Hoa", "024.3822.4156", "hongha@vanphongpham.vn", "Số 25 Lý Thường Kiệt, Q. Hoàn Kiếm, Hà Nội"),
    ("Công ty CP Tập đoàn Thiên Long", "Trần Minh Quân", "028.3855.4780", "kinhdoanh@thienlong.vn", "Lô 68 Đường số 2, KCN Tân Tạo, Q. Bình Tân, TP.HCM"),
    ("Công ty CP Văn phòng phẩm Cửu Long", "Lê Thị Thu Hằng", "0296.3836.658", "cuulongvpp@cuulong.vn", "Số 10 Lê Lợi, TP. Long Xuyên, An Giang"),
    ("Công ty TNHH Văn phòng phẩm Đức Long", "Phạm Duy Khánh", "024.3562.7788", "duc_long.vpp@gmail.com", "Số 88 Nguyễn Trãi, Q. Thanh Xuân, Hà Nội"),
    ("Công ty CP Giấy Bãi Bằng", "Đỗ Thị Ngọc", "0210.3832.136", "giaybaibang@vppm.vn", "Xã Phù Ninh, Huyện Phù Ninh, Phú Thọ"),
    ("Công ty TNHH XNK Văn phòng phẩm An Lộc", "Võ Thành Nam", "028.3822.1926", "info@anlocvpp.vn", "Số 45 Cách Mạng Tháng 8, Q.3, TP.HCM"),
    ("Công ty TNHH TM DV Kỹ thuật Tân Việt", "Nguyễn Văn Sơn", "028.3865.4562", "cskh@tanviet.com.vn", "Số 68 Lê Văn Chí, TP. Thủ Đức, TP.HCM"),
    ("Công ty CP Văn phòng phẩm Bến Nghé", "Trần Hoàng Yến", "028.3822.1234", "bennghevpp@bennghe.vn", "Số 126 Nguyễn Thị Minh Khai, Q.3, TP.HCM"),
]

# (TenNV, GioiTinh, NgaySinh, DienThoai, Email, DiaChi, ChucVu, TenDangNhap, VaiTro, NgayVaoLam, TrangThai)
EMPLOYEES = [
    ("Nguyễn Văn An", "Nam", "1985-03-12", "0903.112.233", "an.nguyen@vppmart.vn", "12 Nguyễn Chí Thanh, Đống Đa, Hà Nội", "Quản lý cửa hàng", "admin", "Quản lý", "2018-05-02", 1),
    ("Trần Thị Bích", "Nữ", "1994-07-21", "0912.234.567", "bich.tran@vppmart.vn", "45 Trần Đại Nghĩa, Hai Bà Trưng, Hà Nội", "Nhân viên bán hàng", "nv01", "Nhân viên", "2021-08-16", 1),
    ("Lê Hoàng Cường", "Nam", "1996-11-02", "0988.345.678", "cuong.le@vppmart.vn", "78 Tây Sơn, Đống Đa, Hà Nội", "Nhân viên bán hàng", "nv02", "Nhân viên", "2022-02-14", 1),
    ("Phạm Thị Dung", "Nữ", "1992-01-30", "0977.456.789", "dung.pham@vppmart.vn", "19 Giải Phóng, Hoàng Mai, Hà Nội", "Kế toán - Thu ngân", "nv03", "Nhân viên", "2020-06-01", 1),
    ("Hoàng Văn Dũng", "Nam", "1989-09-09", "0936.567.890", "dung.hoang@vppmart.vn", "33 Phạm Văn Đồng, Cầu Giấy, Hà Nội", "Thủ kho", "nv04", "Nhân viên", "2019-10-10", 1),
    ("Vũ Thị Hạnh", "Nữ", "1998-05-17", "0968.678.901", "hanh.vu@vppmart.vn", "6 Lạc Long Quân, Tây Hồ, Hà Nội", "Nhân viên bán hàng", "nv05", "Nhân viên", "2023-04-03", 0),
]

# (TenKH, DienThoai, Email, DiaChi, LoaiKH, DiemTichLuy, NgayTaoCachDay)
CUSTOMERS = [
    ("Trường THPT Nguyễn Du", "024.3943.1122", "thptnguyendu@gmail.com", "139 Nguyễn Trãi, Thanh Xuân, Hà Nội", "Bán buôn", 1250, 420),
    ("Công ty TNHH Phát Đạt", "024.3765.8899", "lienhe@phatdat.vn", "88 Láng Hạ, Đống Đa, Hà Nội", "Bán buôn", 860, 380),
    ("Văn phòng luật sư Minh Tâm", "0912.345.678", "minhtamlaw@gmail.com", "25 Tràng Tiền, Hoàn Kiếm, Hà Nội", "Bán lẻ", 320, 310),
    ("Công ty CP Xây dựng Hòa Bình", "028.3862.1133", "vanthu@hoabinh.vn", "235 Quốc lộ 1A, Q.12, TP.HCM", "Bán buôn", 540, 365),
    ("Trường Tiểu học Lê Quý Đôn", "024.3856.2434", "thlequydon@gmail.com", "45 Thái Hà, Đống Đa, Hà Nội", "Bán buôn", 410, 290),
    ("Công ty TNHH Truyền thông Sao Mai", "024.3773.9911", "saomai.media@gmail.com", "17 Nguyễn Văn Cừ, Long Biên, Hà Nội", "Bán lẻ", 180, 250),
    ("Anh Nguyễn Văn Hùng", "0987.123.456", "hungnv@gmail.com", "52 Chùa Bộc, Đống Đa, Hà Nội", "Bán lẻ", 65, 200),
    ("Chị Trần Thị Lan", "0904.567.890", "lantran@gmail.com", "103 Xã Đàn, Đống Đa, Hà Nội", "Bán lẻ", 40, 180),
    ("Công ty CP Đầu tư Thăng Long", "024.3936.8888", "thanglong.invest@gmail.com", "22 Lê Trọng Tấn, Thanh Xuân, Hà Nội", "Bán buôn", 275, 150),
    ("Trung tâm Anh ngữ Apollo", "028.3824.0101", "info@apollo.edu.vn", "56 Nguyễn Thị Minh Khai, Q.1, TP.HCM", "Bán buôn", 190, 120),
    ("Bệnh viện Đa khoa Đức Giang", "024.3827.1234", "vattutt@benhvienducgiang.vn", "54 Trường Lâm, Long Biên, Hà Nội", "Bán buôn", 95, 95),
    ("Cô Lê Thị Mai", "0916.789.012", "maile91@gmail.com", "9 Phan Đình Giót, Thanh Xuân, Hà Nội", "Bán lẻ", 25, 60),
]

# (id, TenSP, MaLoai, MaNCC, DVT, GiaNhap, GiaBan, TonCuoi, MucToiThieu, ViTriKho, MoTa, TrangThai, weight, maxQty)
PRODUCTS = [
    (1, "Bút bi Thiên Long TL-027", 1, 2, "Cây", 3500, 5000, 120, 20, "Kệ A1", "Bút bi mực xanh ngòi 0.7mm, viết êm, nét đều, phù hợp văn phòng và học sinh.", 1, 9.0, 8),
    (2, "Bút bi Thiên Long TL-08", 1, 2, "Cây", 4000, 6000, 80, 20, "Kệ A1", "Bút bi mực xanh ngòi 0.8mm, thân lục giác chống trượt.", 1, 6.0, 6),
    (3, "Bút gel Thiên Long Gel-02", 1, 2, "Cây", 7000, 11000, 45, 15, "Kệ A1", "Bút gel mực đen, ngòi 0.5mm, mực ra đều, nét mượt.", 1, 4.0, 5),
    (4, "Bút chì gỗ 2B Deli", 1, 4, "Cây", 2500, 4000, 150, 30, "Kệ A1", "Bút chì gỗ 2B thân tròn, có tẩy đính đuôi.", 1, 6.0, 10),
    (5, "Bút lông bảng Thiên Long WB-03", 1, 2, "Cây", 12000, 18000, 8, 10, "Kệ A2", "Bút dạ bảng mực xanh, đầu dẹt, xoá nhanh, dùng cho bảng trắng.", 1, 2.0, 3),
    (6, "Bút xoá Thiên Long TL-XO", 1, 2, "Cây", 9000, 14000, 0, 10, "Kệ A2", "Bút xoá nước đầu dẹt, mực trắng, che phủ tốt.", 1, 2.5, 3),
    (7, "Bút dạ quang Deli 5 màu", 1, 4, "Bộ", 8000, 12000, 36, 10, "Kệ A2", "Bộ 5 bút dạ quang đánh dấu nhiều màu, mực huỳnh quang.", 1, 3.0, 4),
    (8, "Vở Campus 200 trang", 2, 3, "Quyển", 22000, 30000, 200, 40, "Kệ B1", "Vở Campus A5 200 trang, giấy trắng mịn chống loá, kẻ ngang.", 1, 7.0, 10),
    (9, "Vở ô ly Hồng Hà 96 trang", 2, 1, "Quyển", 6500, 9500, 300, 50, "Kệ B1", "Vở ô ly 4 ô dành cho tiểu học, bìa ép kiếng, 96 trang.", 1, 8.0, 15),
    (10, "Vở kẻ ngang Hồng Hà 200 trang", 2, 1, "Quyển", 12000, 17000, 90, 20, "Kệ B1", "Vở học sinh 200 trang, giấy trắng, kẻ ngang rõ.", 1, 4.0, 8),
    (11, "Sổ tay A5 bìa da", 2, 5, "Quyển", 35000, 55000, 18, 10, "Kệ B2", "Sổ tay bìa da PU cao cấp, 200 trang, có dây đánh dấu.", 1, 0.0, 2),
    (12, "Sổ ghi chép A4 200 trang", 2, 5, "Quyển", 38000, 52000, 25, 8, "Kệ B2", "Sổ ghi chép kích thước A4, bìa cứng, 200 trang.", 1, 0.4, 3),
    (13, "Giấy A4 Double A 70gsm", 3, 6, "Ram", 58000, 72000, 85, 20, "Kệ C1", "Giấy in A4 70gsm, 500 tờ/ram, trắng sáng, không kẹt máy in.", 1, 5.0, 3),
    (14, "Giấy A4 Bãi Bằng 70gsm", 3, 5, "Ram", 52000, 66000, 10, 15, "Kệ C1", "Giấy in A4 Bãi Bằng 70gsm, 500 tờ/ram, độ trắng tự nhiên.", 1, 3.5, 3),
    (15, "Giấy A3 Double A 80gsm", 3, 6, "Ram", 110000, 140000, 22, 10, "Kệ C2", "Giấy in A3 80gsm, 500 tờ/ram, phù hợp in bản vẽ, biểu mẫu.", 1, 1.2, 2),
    (16, "Giấy note Sticky 76x76", 3, 4, "Xấp", 7000, 11000, 60, 15, "Kệ C2", "Giấy nhớ 5 màu, 100 tờ/xấp, keo dán tiện lợi.", 1, 3.0, 5),
    (17, "Thước kẻ nhựa 30cm", 4, 4, "Cái", 4000, 7000, 70, 15, "Kệ D1", "Thước kẻ nhựa dẻo 30cm, vạch chia rõ ràng.", 1, 2.5, 4),
    (18, "Êke nhựa 45 độ", 4, 4, "Cái", 3500, 6000, 40, 10, "Kệ D1", "Êke nhựa 45 độ dài 21cm, nhựa trong.", 1, 1.8, 4),
    (19, "Tẩy trắng Pentel", 4, 6, "Cục", 4500, 7000, 55, 10, "Kệ D1", "Tẩy trắng Pentel, lau sạch, không để lại vết bẩn.", 1, 3.0, 5),
    (20, "Compa học sinh Deli", 4, 4, "Cái", 9000, 14000, 25, 8, "Kệ D1", "Compa kim loại kèm ngòi chì, dùng cho hình học.", 1, 1.5, 3),
    (21, "Hộp bút vải 2 ngăn", 4, 3, "Cái", 28000, 45000, 5, 8, "Kệ D2", "Hộp bút vải canvas khóa kéo, 2 ngăn tiện dụng.", 1, 1.6, 2),
    (22, "Máy tính Casio FX-580VN X", 8, 7, "Cái", 520000, 610000, 12, 5, "Tủ E1", "Máy tính khoa học 580 hàm, màn hình lớn, phím tiếng Việt.", 1, 1.4, 2),
    (23, "Bấm kim Deli 24/6", 5, 4, "Cái", 18000, 28000, 30, 8, "Kệ D2", "Bấm kim kim loại dùng ghim 24/6, bấm 20 tờ/lần.", 1, 1.5, 2),
    (24, "Ghim bấm 24/6 (hộp 1000 cái)", 5, 4, "Hộp", 7000, 11000, 12, 15, "Kệ D2", "Ghim bấm 24/6, hộp 1000 cái, thép không gỉ.", 1, 3.5, 5),
    (25, "Kẹp bướm 25mm (hộp 12 cái)", 5, 4, "Hộp", 12000, 18000, 35, 10, "Kệ D3", "Kẹp bướm 25mm, hộp 12 cái, kẹp chắc tay.", 1, 1.8, 3),
    (26, "Băng dính trong 1.8cm", 5, 4, "Cuộn", 3500, 6000, 48, 12, "Kệ D3", "Băng dính trong suốt 1.8cm x 20m, bám dính tốt.", 1, 3.0, 6),
    (27, "Hồ dán khô Deli 21g", 5, 4, "Lọ", 6000, 10000, 28, 8, "Kệ D3", "Hồ dán khô Deli 21g, khô nhanh, không mùi khó chịu.", 1, 2.0, 3),
    (28, "Kéo văn phòng Deli 17cm", 5, 4, "Cái", 15000, 24000, 14, 6, "Kệ D3", "Kéo thép không gỉ, cán nhựa êm tay, lưỡi 17cm.", 1, 1.5, 2),
    (29, "Hộp mực in HP 85A", 6, 7, "Hộp", 185000, 245000, 9, 5, "Tủ E1", "Hộp mực laser HP 85A (CC85A) chính hãng, 1600 trang.", 1, 1.6, 2),
    (30, "Hộp mực in Canon 12A", 6, 7, "Hộp", 175000, 230000, 0, 4, "Tủ E1", "Hộp mực laser Canon 12A (Cartridge 303), 2000 trang.", 1, 1.8, 2),
    (31, "Mực in phun Epson 003", 6, 7, "Lọ", 95000, 125000, 16, 6, "Tủ E1", "Mực in phun màu đen Epson 003, chai 65ml.", 1, 1.5, 2),
    (32, "File lưu hồ sơ A4 8cm", 7, 8, "Cái", 12000, 18000, 42, 10, "Kệ F1", "File lưu tài liệu gáy 8cm, bìa giấy cứng, lưu 500 tờ.", 1, 2.0, 3),
    (33, "File lưu hồ sơ A4 5cm", 7, 8, "Cái", 9000, 14000, 30, 10, "Kệ F1", "File lưu hồ sơ gáy 5cm, 200 tờ, bìa cứng.", 1, 1.8, 3),
    (34, "Bìa lá A4 (xấp 10 tờ)", 7, 8, "Xấp", 12000, 18000, 28, 8, "Kệ F1", "Bìa lá nhựa A4, xấp 10 tờ, nhiều màu.", 1, 2.0, 3),
    (35, "Kẹp file nhựa A4", 7, 8, "Cái", 18000, 26000, 20, 6, "Kệ F1", "Bìa kẹp tài liệu có móc kim loại, chất liệu nhựa.", 1, 1.3, 2),
    (36, "Máy tính để bàn Casio DJ-120D", 8, 7, "Cái", 320000, 410000, 6, 3, "Tủ E2", "Máy tính văn phòng 12 chữ số, phím lớn, nguồn kép.", 1, 0.0, 2),
    (37, "Đục lỗ 2 lỗ Deli", 8, 4, "Cái", 38000, 55000, 9, 4, "Tủ E2", "Đục lỗ 2 lỗ, đục được 25 tờ/lần, thân kim loại.", 1, 0.9, 2),
    (38, "Khay đựng tài liệu 3 tầng", 8, 8, "Cái", 135000, 185000, 7, 3, "Tủ E2", "Khay nhựa để tài liệu 3 tầng, tiết kiệm diện tích.", 1, 0.0, 1),
    (39, "Bảng trắng treo tường 60x90cm", 8, 8, "Cái", 240000, 320000, 4, 3, "Tủ E3", "Bảng trắng từ tính, khung nhôm, kèm khay bút.", 1, 0.0, 1),
    (40, "Bút màu sáp 12 màu", 4, 3, "Hộp", 18000, 26000, 5, 5, "Kệ D2", "Bút sáp màu 12 màu cho bé (ngừng kinh doanh).", 0, 0.0, 2),
]

# ---------------------------------------------------------------------------
# 2. Phieu nhap: (days_ago, ncc, nv, canceled, [(maSP, soLuong), ...])
# ---------------------------------------------------------------------------
RECEIPTS = [
    (44, 2, 5, 0, [(1, 60), (2, 40), (3, 20)]),
    (40, 1, 5, 0, [(9, 150), (10, 60), (16, 30)]),
    (36, 4, 5, 0, [(4, 100), (23, 20), (28, 10), (26, 24)]),
    (32, 5, 5, 0, [(13, 40), (14, 24), (15, 12)]),
    (28, 4, 5, 1, [(17, 20), (18, 15), (19, 25), (20, 12)]),  # DA HUY
    (24, 8, 5, 0, [(32, 25), (33, 18), (34, 15), (35, 10)]),
    (20, 3, 5, 0, [(8, 120), (21, 6)]),
    (16, 7, 5, 0, [(29, 6), (30, 4), (31, 10)]),
    (12, 4, 5, 0, [(7, 24), (25, 20), (27, 18)]),
    (8, 6, 5, 0, [(13, 30), (14, 15), (15, 8)]),
    (5, 7, 5, 0, [(22, 6), (36, 4), (37, 5)]),
    (1, 2, 5, 0, [(1, 30), (2, 20), (3, 15), (4, 20)]),  # phieu moi nhat - co the huy duoc
]

random.seed(20261225)

products_by_id = {p[0]: p for p in PRODUCTS}
sellable = [p for p in PRODUCTS if p[11] > 0]
weights = [p[12] for p in sellable]
active_employees = [1, 2, 3, 4, 5]  # nv05 (id 6) bi khoa
wholesale_ids = {i + 1 for i, c in enumerate(CUSTOMERS) if c[4] == "Bán buôn"}

# ---------------------------------------------------------------------------
# 3. Sinh hoa don
# ---------------------------------------------------------------------------
invoices: list[dict] = []


def make_invoice(days_ago: int, order_key) -> dict:
    is_wholesale = False
    kh = None
    if random.random() < 0.52:
        kh = random.randint(1, len(CUSTOMERS))
        is_wholesale = kh in wholesale_ids
    nv = random.choice(active_employees)
    n_items = random.randint(2, 5) if is_wholesale else random.randint(1, 4)
    picked: list[int] = []
    while len(picked) < n_items:
        choice = random.choices(sellable, weights=weights, k=1)[0]
        if choice[0] not in picked:
            picked.append(choice[0])

    lines = []
    tong_tien = 0
    for sp_id in picked:
        p = products_by_id[sp_id]
        qty = random.randint(1, p[13])
        if is_wholesale:
            qty *= random.randint(2, 4)
        price = p[6]
        thanh_tien = qty * price
        lines.append((sp_id, qty, price, thanh_tien))
        tong_tien += thanh_tien
    lines.sort(key=lambda x: x[0])

    giam_gia = 0
    if kh is not None:
        if is_wholesale and random.random() < 0.45:
            giam_gia = random.choice([5, 10])
        elif random.random() < 0.12:
            giam_gia = 5
    thanh_tien = int((Decimal(tong_tien) * Decimal(100 - giam_gia) / Decimal(100)).quantize(Decimal("1"), rounding=ROUND_HALF_UP))
    pttt = random.choices(["Tiền mặt", "Chuyển khoản", "Thẻ"], weights=[6, 3, 1], k=1)[0]
    note = None
    r = random.random()
    if is_wholesale and r < 0.35:
        note = random.choice(["Giao hàng tận nơi", "Xuất hoá đơn công ty", "Khách mua cho văn phòng"])
    elif r < 0.12:
        note = random.choice(["Khách quen", "Mua thêm hộp bút tặng kèm", "Thanh toán đủ"])
    return {
        "days_ago": days_ago,
        "order_key": order_key,
        "ma_nv": nv,
        "ma_kh": kh,
        "lines": lines,
        "tong_tien": tong_tien,
        "giam_gia": giam_gia,
        "thanh_tien": thanh_tien,
        "pttt": pttt,
        "trang_thai": "Hoàn thành",
        "ghi_chu": note,
    }


# Ngay 0: 6 hoa don (trong 6 gio gan nhat, khong gio nao vuot qua 00:00 neu chay ban ngay)
today_minutes = [300, 240, 170, 110, 60, 15]
for m in today_minutes:
    invoices.append(make_invoice(0, (0, -m)))

# Cac ngay truoc: 1..45
for d in range(1, 46):
    if d <= 7:
        count = {1: 3, 2: 3, 3: 2, 4: 2, 5: 2, 6: 2, 7: 2}[d]
    else:
        count = 0
        if random.random() < 0.58:
            count = 1
        if random.random() < 0.18:
            count += 1
    for k in range(count):
        invoices.append(make_invoice(d, (d, k)))

# Danh dau 2 hoa don Da huy: mot gan day (d=2, hoa don dau) va mot cach day ~18 ngay
canceled_days = {2: 1, 4: 1}
for inv in invoices:
    d = inv["days_ago"]
    if d in canceled_days and canceled_days[d] > 0:
        inv["trang_thai"] = "Đã hủy"
        inv["ghi_chu"] = "Khách đổi ý, hủy hóa đơn"
        canceled_days[d] -= 1

# Sap xep theo thoi gian tang dan: ngay lon -> nho, trong cung ngay theo order_key
invoices.sort(key=lambda x: (-x["days_ago"], x["order_key"]))

# Tinh diem tich luy cong them tu hoa don Hoan thanh
point_bonus = Counter()
for inv in invoices:
    if inv["trang_thai"] == "Hoàn thành" and inv["ma_kh"] is not None:
        point_bonus[inv["ma_kh"]] += inv["thanh_tien"] // 10000

# ---------------------------------------------------------------------------
# 4. Xuat SQL
# ---------------------------------------------------------------------------
out: list[str] = []
w = out.append

w("-- ============================================================================")
w("-- VPP MART - DU LIEU MAU (sinh tu dong boi database/generate_seed.py)")
w("-- Cac token {{NOW_MINUS_DAYS:n}} ... duoc thay the khi chay (xem DatabaseInitializer)")
w("-- ============================================================================")
w("")

w("-- 1. LoaiSanPham")
vals = ",\n".join(f"    ({q(t)}, {q(m)}, 1)" for t, m in CATEGORIES)
w("INSERT INTO LoaiSanPham (TenLoai, MoTa, TrangThai) VALUES\n" + vals + ";")
w("")

w("-- 2. NhaCungCap")
vals = ",\n".join(f"    ({n(a)}, {n(b)}, {n(c)}, {n(d)}, {n(e)}, 1)" for a, b, c, d, e in SUPPLIERS)
w("INSERT INTO NhaCungCap (TenNCC, NguoiLienHe, DienThoai, Email, DiaChi, TrangThai) VALUES\n" + vals + ";")
w("")

w("-- 3. KhachHang")
rows = []
for i, (ten, dt, email, dc, loai, diem, ngay) in enumerate(CUSTOMERS, start=1):
    rows.append(f"    ({q(ten)}, {n(dt)}, {n(email)}, {n(dc)}, {q(loai)}, {diem + point_bonus[i]}, {{{{DATE_MINUS_DAYS:{ngay}}}}}, 1)")
w("INSERT INTO KhachHang (TenKH, DienThoai, Email, DiaChi, LoaiKH, DiemTichLuy, NgayTao, TrangThai) VALUES\n" + ",\n".join(rows) + ";")
w("")

w("-- 4. NhanVien (mat khau: 123456 - da bam SHA-256)")
rows = []
for ten, gt, ns, dt, email, dc, cv, tdn, vt, nvl, tt in EMPLOYEES:
    rows.append(f"    ({q(ten)}, {q(gt)}, '{ns}', {n(dt)}, {n(email)}, {n(dc)}, {q(cv)}, {q(tdn)}, '{PWD_123456}', {q(vt)}, '{nvl}', {tt})")
w("INSERT INTO NhanVien (TenNV, GioiTinh, NgaySinh, DienThoai, Email, DiaChi, ChucVu, TenDangNhap, MatKhau, VaiTro, NgayVaoLam, TrangThai) VALUES\n" + ",\n".join(rows) + ";")
w("")

w("-- 5. SanPham")
rows = []
for (pid, ten, loai, ncc, dvt, gn, gb, ton, minq, vitri, mota, tt, *_) in PRODUCTS:
    img = f"images/products/sp{pid:02d}.png"
    rows.append(
        f"    ({q(ten)}, {loai}, {ncc}, {q(dvt)}, {gn}, {gb}, {ton}, {minq}, {q(vitri)}, {q(img)}, {q(mota)}, {tt})"
    )
w("INSERT INTO SanPham (TenSP, MaLoai, MaNCC, DonViTinh, GiaNhap, GiaBan, SoLuongTon, MucToiThieu, ViTriKho, HinhAnh, MoTa, TrangThai) VALUES\n" + ",\n".join(rows) + ";")
w("")

w("-- 6. PhieuNhap + 7. ChiTietPhieuNhap")
receipts_sorted = sorted(RECEIPTS, key=lambda r: (-r[0], r[1], r[2]))
w("-- PhieuNhap")
rows = []
for d, ncc, nv, canceled, items in receipts_sorted:
    tong = sum(products_by_id[sp][5] * sl for sp, sl in items)
    trang_thai = "Đã hủy" if canceled else "Đã nhập"
    ghi_chu = "Hủy do giao nhầm mẫu mã" if canceled else None
    rows.append(f"    ({ncc}, {nv}, {{{{NOW_MINUS_DAYS:{d}}}}}, {tong}, {q(trang_thai)}, {n(ghi_chu)})")
w("INSERT INTO PhieuNhap (MaNCC, MaNV, NgayNhap, TongTien, TrangThai, GhiChu) VALUES\n" + ",\n".join(rows) + ";")
w("")
w("-- ChiTietPhieuNhap")
rows = []
for pn_id, (d, ncc, nv, canceled, items) in enumerate(receipts_sorted, start=1):
    for sp, sl in items:
        gia = products_by_id[sp][5]
        rows.append(f"    ({pn_id}, {sp}, {sl}, {gia}, {sl * gia})")
w("INSERT INTO ChiTietPhieuNhap (MaPN, MaSP, SoLuong, DonGiaNhap, ThanhTien) VALUES\n" + ",\n".join(rows) + ";")
w("")

w("-- 8. HoaDon + 9. ChiTietHoaDon")
w("-- HoaDon")
rows = []
for inv in invoices:
    d = inv["days_ago"]
    key = inv["order_key"]
    if d == 0:
        token = "{{NOW_MINUS_MINUTES:%d}}" % (-key[1])
    else:
        hours = d * 24 - int(key[1]) * 2
        token = "{{NOW_MINUS_HOURS:%d}}" % hours
    rows.append(
        f"    ({inv['ma_nv']}, {inv['ma_kh'] if inv['ma_kh'] is not None else 'NULL'}, {token}, "
        f"{inv['tong_tien']}, {inv['giam_gia']}, {inv['thanh_tien']}, {q(inv['pttt'])}, {q(inv['trang_thai'])}, {n(inv['ghi_chu'])})"
    )
w("INSERT INTO HoaDon (MaNV, MaKH, NgayLap, TongTien, GiamGia, ThanhTien, PhuongThucTT, TrangThai, GhiChu) VALUES\n" + ",\n".join(rows) + ";")
w("")
w("-- ChiTietHoaDon")
rows = []
for hd_id, inv in enumerate(invoices, start=1):
    for sp, sl, gia, tt in inv["lines"]:
        rows.append(f"    ({hd_id}, {sp}, {sl}, {gia}, {tt})")
w("INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia, ThanhTien) VALUES\n" + ",\n".join(rows) + ";")
w("")

OUT.parent.mkdir(parents=True, exist_ok=True)
OUT.write_text("\n".join(out) + "\n", encoding="utf-8")

# ---------------------------------------------------------------------------
# 5. Bao cao nhanh de kiem tra
# ---------------------------------------------------------------------------
completed = [i for i in invoices if i["trang_thai"] == "Hoàn thành"]
print(f"Da sinh {OUT.relative_to(ROOT)}")
print(f"  LoaiSanPham={len(CATEGORIES)}, NhaCungCap={len(SUPPLIERS)}, KhachHang={len(CUSTOMERS)}, NhanVien={len(EMPLOYEES)}, SanPham={len(PRODUCTS)}")
print(f"  PhieuNhap={len(receipts_sorted)}, ChiTietPhieuNhap={sum(len(r[4]) for r in receipts_sorted)}")
print(f"  HoaDon={len(invoices)} (Hoan thanh={len(completed)}, Da huy={len(invoices) - len(completed)}), ChiTietHoaDon={sum(len(i['lines']) for i in invoices)}")
print(f"  Tong doanh thu (Hoan thanh) = {sum(i['thanh_tien'] for i in completed):,} VND")
by_day = Counter(i["days_ago"] for i in completed)
print(f"  So hoa don hoan thanh trong 7 ngay gan nhat (0..6): {[by_day.get(d, 0) for d in range(7)]}")
print(f"  Diem cong them theo KH: {dict(sorted(point_bonus.items()))}")
