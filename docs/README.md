# Ngũ Long Tranh Bá — Bộ tài liệu thiết kế game (GDD)

> Bộ tài liệu này viết lại từ mã nguồn server (thư mục `src/`) và file chỉ số đã export
> [`tai-lieu-chi-so-Ngu-Long.xlsx`](tai-lieu-chi-so-Ngu-Long.xlsx).
> Mọi con số trong tài liệu đều lấy từ code hoặc file Excel. Chỗ nào code và text hướng dẫn trong game
> không khớp nhau thì tài liệu ghi theo **code** (là thứ đang chạy thật) và đánh dấu ⚠️.

## 1. Đọc theo vai trò

| Bạn là… | Nên đọc trước |
| :--- | :--- |
| **Game Designer / Cân bằng chỉ số** | 01 → 02 → 04 → 05 → 06, rồi tra 10 khi cần ID/cột dữ liệu |
| **Vận hành / Event / CSKH** | 01 → 07 → 08 → 09 |
| **Lập trình viên mới** | 11 → 04 → 05 → 10 → 12 |
| **QA / Tester** | 04 → 06 → 07 → 12 |

## 2. Mục lục

| # | Tài liệu | Nội dung chính |
| :---: | :--- | :--- |
| 01 | [Tổng quan game](01-tong-quan-game.md) | Thể loại, vòng chơi cốt lõi, lộ trình theo cấp, bản đồ |
| 02 | [Nhân vật & Môn phái](02-nhan-vat-va-mon-phai.md) | 5 môn phái, Ngũ Hành, 4 chỉ số tiềm năng, quy đổi ra chỉ số chiến đấu, kỹ năng |
| 03 | [Cấp độ & Kinh nghiệm](03-cap-do-va-kinh-nghiem.md) | Bảng EXP, EXP từ quái, hệ số nhân EXP, tổ đội, phạt khi chết |
| 04 | [Hệ thống chiến đấu](04-he-thong-chien-dau.md) | Chính xác/Né, công thức sát thương PvP/PvE, kháng, chí mạng, quái |
| 05 | [Vật phẩm & Trang bị](05-vat-pham-va-trang-bi.md) | Ô trang bị, loại, phẩm chất, cách sinh chỉ số ngẫu nhiên, rơi đồ |
| 06 | [Cường hóa & Nâng cấp](06-cuong-hoa-va-nang-cap.md) | Cường hóa, hiệu ứng full set, Ấn, Phi phong, Pet, Thú cưỡi, Lục Bảo |
| 07 | [PK & Hoạt động](07-pk-va-hoat-dong.md) | Luật PK, lịch hoạt động trong tuần, PvE, PvP, vận tiêu, sự kiện |
| 08 | [Bang hội](08-bang-hoi.md) | Tạo bang, chức vụ, cấp bang, kỹ năng bang, chiếm lãnh thổ |
| 09 | [Kinh tế](09-kinh-te.md) | Các loại tiền, nguồn thu/chi, chợ, xổ số |
| 10 | [Từ điển dữ liệu](10-tu-dien-du-lieu.md) | Giải thích từng sheet/cột trong file Excel, bảng mã, chuỗi lưu DB |
| 11 | [Kiến trúc server (cho Dev)](11-kien-truc-server.md) | Luồng mạng, Map/Region, vòng lặp, nơi đặt code |
| 12 | [Vấn đề cần lưu ý](12-van-de-can-luu-y.md) | Điểm code lệch thiết kế, dữ liệu Excel bị hỏng, việc cần xác nhận |

## 3. Quy ước chung (đọc 1 lần, dùng cho mọi file)

### 3.1. Đơn vị phần trăm trong code

Server **không dùng số thập phân**. Mọi tỷ lệ % được lưu dưới dạng số nguyên với mẫu số `PC_DIV = 10000`:

| Giá trị lưu | Ý nghĩa | Ghi chú |
| :---: | :---: | :--- |
| `100` | 1% | |
| `1000` | 10% | |
| `7500` | 75% | Trần kháng cơ bản |
| `10000` | 100% | |

> Ví dụ: dòng "Tl chí mạng: #%" có `value = 1250` nghĩa là **12,5%** tỷ lệ chí mạng.
> Một số chỗ dùng mẫu 100 (ghi rõ trong từng công thức).

### 3.2. Ký hiệu trong tài liệu

| Ký hiệu | Ý nghĩa |
| :--- | :--- |
| `ST` | Sát thương |
| `STCB` | Sát thương cơ bản (dòng "Sát thương cơ bản: #-#", chủ yếu đến từ vũ khí) |
| `ST hệ` | Sát thương theo hệ môn phái (Kim/Hỏa/Thủy/Thổ/Độc sát) + sát thương kỹ năng |
| `+N` / `N*` | Cấp cường hóa. Game hiển thị theo **sao**: `sao = plus / 2` (vd `+12` = 6★, `+15` = 8★) |
| `lv` | Cấp độ nhân vật |
| ⚠️ | Code khác với text hướng dẫn trong game hoặc có dấu hiệu lỗi — xem [12](12-van-de-can-luu-y.md) |

### 3.3. Nguồn dữ liệu

| Dữ liệu | Nằm ở đâu | Sheet Excel |
| :--- | :--- | :--- |
| Mẫu vật phẩm | DB `tob_item_template` | `ItemTemplate` |
| Định nghĩa dòng chỉ số | DB `tob_name_attribute` | `NamOption` |
| Mẫu quái | DB `tob_monster_template` | `MonsterTemplate` |
| NPC | Hằng số trong code + DB | `Npc` |
| Kỹ năng | DB `tob_skill_template` | *(chưa export)* |
| Nhiệm vụ | DB `tob_quest_template`, `data/quest1.xls` | *(chưa export)* |
| Công thức, hệ số, bảng tỷ lệ | Hard-code trong `src/` | — |

> ⚠️ File Excel hiện tại có một số cột bị Excel tự đổi thành số và **mất dữ liệu** (`vlmin`, `vlmax`, `idManhLucBao`).
> Xem cách export lại ở [10 — mục 6](10-tu-dien-du-lieu.md#6-lưu-ý-khi-export-excel).
