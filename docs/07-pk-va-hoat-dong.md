# 07 — PK & Hoạt động

## 1. Hệ thống PK

### 1.1. Trạng thái PK

| Trạng thái | Giá trị `pk` | Ý nghĩa |
| :--- | :---: | :--- |
| Bình thường | −1 | Không chủ động đánh người khác được |
| Cờ phe (1–5) | 1 → 5 | Đánh người khác cờ; dùng trong hoạt động nhóm/bang |
| **Đồ sát** | 0 | Đánh được mọi người. Sát thương **+5%** |
| **Đồ tể** | 6 | Đánh được mọi người. Sát thương **+10%**; chết bị phạt EXP/xu (xem [03](03-cap-do-va-kinh-nghiem.md#4-chết--phạt)) |

| Quy tắc | Chi tiết |
| :--- | :--- |
| Bật Đồ sát / Đồ tể | Cấp **≥ 40** và **điểm PK = 0** |
| Đổi trạng thái | Không đổi được khi đang ở trạng thái PK (`pk > −1`) hoặc còn điểm PK |
| Bản đồ làng/thành | Không cho PvP |
| Bảo hộ tân thủ | Người chơi **< cấp 60** được bảo vệ trong khung **6h–10h** và **23h–3h** (trừ các map hoạt động) |

### 1.2. Điểm PK (tội ác)

| Hành vi | Điểm PK |
| :--- | :---: |
| Lần đầu tấn công người không phải sát nhân | +50 |
| Giết người không phải sát nhân | +100 |
| Đạt **≥ 1.000** điểm | Bị đánh dấu **sát nhân** |
| Giết 1 quái chênh ≤ 1 cấp (hoặc quái trong map tù) | −1 |
| Dùng **Đào tiên** | −100 |

- Khi điểm PK về **0**: nhân vật trở về trạng thái bình thường và được thả khỏi **map tù (map 66)**.

## 2. Lịch hoạt động trong tuần

> Giờ theo giờ server. Các hoạt động hằng ngày có giới hạn lượt xem [01](01-tong-quan-game.md).

| Hoạt động | Ngày | Giờ | Cấp | Ghi chú |
| :--- | :--- | :--- | :---: | :--- |
| **Đấu trường tự do** | Hằng ngày | 10h (< cấp 60) · 15h (≥ cấp 60) · 18h (mọi cấp) — 60 phút | — | Boss xuất hiện phút :15, :30, :45 |
| **Đấu trường bang** | Hằng ngày | Đăng ký 11:30–12:00 · Chuẩn bị 12:00–12:05 · Đấu 12:05–13:30 | — | Theo bang |
| **Giải cứu Thụ Thần** (Tiên Lâm) | T2, T4, T6 | Đăng ký 9:00–9:30 & 21:00–21:30 · Diễn ra 9:30–10:30 & 21:30–22:30 | — | Hoạt động bang. ⚠️ text hướng dẫn ghi "hằng ngày" |
| **Tranh đoạt lãnh thổ** | T2, T4, T6 | 20h | — | Xem [08](08-bang-hoi.md#6-lãnh-thổ) |
| **Chiến trường Chính – Tà** | T3, T5, T7 | Đăng ký 19h tại Ngôn Hy · Diễn ra 20h–21h | 40 | ST mỗi đòn bị kẹp **5%–20% HP tối đa** của mục tiêu |
| **Lôi đài** | T3, T5, T7 | 13:30–14:30 & 21:30–22:30 | 30+ | Chia nhóm 3x → 9x. ⚠️ **Tự tắt sau 30/04/2025** (ngày hard-code); text hướng dẫn ghi 21h–22h hằng ngày |
| **Sinh tử cốc** | — | — | 50 | ⚠️ **Đang tắt** (đăng ký luôn bị từ chối). Text hướng dẫn: 11h/19h, cần Kim bài, tối đa 100 người |
| **Hang động bang** | Hằng ngày | 6h–22h59 | — | Hoạt động bang |
| **Vận tiêu cá nhân** | Hằng ngày | 9h–21h | 30 | 3 lượt/ngày |
| **Vận tiêu bang** | Hằng ngày | 21h–23h | — | Tốn xu bang và điểm cống hiến |
| **Cướp tiêu** | Hằng ngày | 9h–23h | 30 | 2 lượt/ngày, mua thêm tối đa 3 lượt (2 lượng/lượt) |
| **Vượt ải** | Hằng ngày | Cả ngày | 30 | NPC Ngôn Hy |
| **Ngũ Hành Sơn** | Hằng ngày | Cả ngày | 30 | 3 lượt/ngày |

## 3. Chi tiết hoạt động

### 3.1. Vận tiêu cá nhân

| Hạng mục | Quy định |
| :--- | :--- |
| Loại tiêu | Thường / Trung / Cao — cần **500 / 600 / 700 điểm hoạt động** |
| Bảo hiểm | 1.000 điểm chiến trường, **hoặc** 5 lượng, **hoặc** 5 lượng khóa |
| Rủi ro | Người chơi khác có thể cướp tiêu (cướp tiêu 9h–23h) |

### 3.2. Vượt ải

| Chế độ | Thời gian | Số ải | Phần thưởng |
| :--- | :---: | :---: | :--- |
| Cá nhân | 30 phút | 20 | Rương Đồng (ải 10) · Rương Bạc (ải 15) · Rương Vàng (ải 20) |
| Nhóm | 45 phút | 25 | Như trên |

- 1 lượt miễn phí/ngày, mua thêm tối đa 5 lượt (5 lượng/lượt).

### 3.3. Chiến trường Chính – Tà

- Đăng ký 19h với NPC Ngôn Hy, cấp ≥ 40, diễn ra 20h–21h.
- Sát thương mỗi đòn lên người chơi bị kẹp trong khoảng **5% – 20% HP tối đa** của mục tiêu.
- Chỉ số bản đồ có thể dao động **±20%**.
- Tích lũy **điểm chiến trường** (dùng mua bảo hiểm vận tiêu, đổi thưởng).

### 3.4. Đấu trường tự do

- 3 phiên/ngày theo nhóm cấp, mỗi phiên 60 phút; Boss xuất hiện vào phút 15, 30, 45.
- Chết trong đấu trường hồi sinh miễn phí.

### 3.5. Lôi đài

- Nhóm thi đấu theo cấp (3x, 4x, … 9x), xếp hạng theo **điểm lôi đài**; top nhận quà theo nhóm.
- ⚠️ Hàm `isFinishLoiDai` trả về "đã kết thúc" sau ngày **30/04/2025** → hiện tại hoạt động không mở. Muốn mở lại phải sửa code.
