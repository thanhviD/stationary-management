"""Ghep schema.sql + data.template.sql thanh script SQL Server chay truc tiep trong SSMS.

Chay:  python database/build_sql.py
Ket qua: database/QuanLyBanVanPhongPham_SQLServer.sql
"""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SCHEMA = ROOT / "src" / "main" / "resources" / "db" / "schema.sql"
DATA = ROOT / "src" / "main" / "resources" / "db" / "data.template.sql"
PROC = ROOT / "src" / "main" / "resources" / "db" / "procedures_sqlserver.sql"
OUT = ROOT / "database" / "QuanLyBanVanPhongPham_SQLServer.sql"

TOKEN = re.compile(r"\{\{(TODAY_MINUS_MINUTES|NOW_MINUS_MINUTES|NOW_MINUS_HOURS|NOW_MINUS_DAYS|DATE_MINUS_DAYS):(\d+)\}\}")


def to_sqlserver(match: re.Match[str]) -> str:
    kind, n = match.group(1), int(match.group(2))
    if kind == "TODAY_MINUS_MINUTES":
        # Hóa đơn "hôm nay": now - n phút; nếu vượt nửa đêm thì co vào trong ngày hiện tại theo tỷ lệ 60/(60+n)
        return (
            f"CASE WHEN DATEADD(MINUTE, -{n}, GETDATE()) < CAST(GETDATE() AS DATE) "
            f"THEN DATEADD(SECOND, CAST(DATEDIFF(SECOND, CAST(GETDATE() AS DATE), GETDATE()) * 60.0 / {60 + n} AS INT), "
            f"CAST(GETDATE() AS DATE)) "
            f"ELSE DATEADD(MINUTE, -{n}, GETDATE()) END"
        )
    if kind == "NOW_MINUS_MINUTES":
        return f"DATEADD(MINUTE, -{n}, GETDATE())"
    if kind == "NOW_MINUS_HOURS":
        return f"DATEADD(HOUR, -{n}, GETDATE())"
    if kind == "NOW_MINUS_DAYS":
        return f"DATEADD(DAY, -{n}, GETDATE())"
    return f"CAST(DATEADD(DAY, -{n}, GETDATE()) AS DATE)"


def main() -> None:
    schema = SCHEMA.read_text(encoding="utf-8")
    data = TOKEN.sub(to_sqlserver, DATA.read_text(encoding="utf-8"))
    proc = PROC.read_text(encoding="utf-8")
    parts = [
        "-- ============================================================================",
        "-- VPP MART - QUAN LY BAN VAN PHONG PHAM",
        "-- Script khoi tao CSDL SQL Server (chay trong SSMS / sqlcmd)",
        "-- Tao database 'QuanLyBanVanPhongPham' (neu chua co) + 9 bang + du lieu mau",
        "-- + thu tuc luu tru sp_DangKyTaiKhoan (dung cho dang ky tai khoan / CallableStatement).",
        "-- Du lieu ngay thang tinh tuong doi theo GETDATE() tai thoi diem chay.",
        "-- ============================================================================",
        "IF DB_ID(N'QuanLyBanVanPhongPham') IS NULL",
        "BEGIN",
        "    CREATE DATABASE QuanLyBanVanPhongPham;",
        "END",
        "GO",
        "",
        "USE QuanLyBanVanPhongPham;",
        "GO",
        "",
        schema.strip(),
        "GO",
        "",
        data.strip(),
        "GO",
        "",
        proc.strip(),
        "GO",
        "",
    ]
    OUT.write_text("\n".join(parts), encoding="utf-8-sig")
    print(f"Da tao {OUT.relative_to(ROOT)} ({OUT.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    main()
