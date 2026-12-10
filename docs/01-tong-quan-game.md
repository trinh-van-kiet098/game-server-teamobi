# 01 — Tổng quan game

## 1. Thông tin chung

| Hạng mục | Mô tả |
| :--- | :--- |
| Tên game | **Ngũ Long Tranh Bá** |
| Thể loại | MMORPG kiếm hiệp, góc nhìn 2D, chiến đấu thời gian thực trên bản đồ chung |
| Nền tảng client | Mobile (Java/J2ME và client mới), server Java |
| Bối cảnh | Giang hồ với 5 môn phái ứng với **Ngũ Hành** (Kim – Hỏa – Thủy – Thổ – Mộc) |
| Trụ cột thiết kế | ① Ngũ Hành tương khắc ② Trang bị ngẫu nhiên + cường hóa ③ PK tự do có luật phạt ④ Hoạt động bang hội theo lịch |
| Cấp tối đa | Cấu hình `limitLv = 95`, thực tế dừng ở **cuối cấp 94** (xem [03](03-cap-do-va-kinh-nghiem.md#5-giới-hạn-cấp)) |

## 2. Vòng chơi cốt lõi (Core Loop)

```mermaid
graph LR
    A[Đánh quái / Nhiệm vụ] --> B[EXP + Xu + Trang bị + Nguyên liệu]
    B --> C[Lên cấp, cộng điểm tiềm năng, học kỹ năng]
    B --> D[Cường hóa / Nâng cấp trang bị, Ấn, Phi phong, Pet, Thú cưỡi]
    C --> E[Mở khóa hoạt động mới]
    D --> E
    E --> F[PvE: Vượt ải, Hang động, Boss]
    E --> G[PvP: PK, Chiến trường, Lôi đài, Tranh đoạt lãnh thổ]
    F --> B
    G --> H[Danh vọng, quà xếp hạng, quyền lợi bang hội]
    H --> D
```

**Vòng ngày (Daily loop)** — số lượt được làm mới mỗi ngày (`Char.java`, khi qua ngày):

| Hoạt động | Lượt/ngày |
| :--- | :---: |
| Vận tiêu cá nhân | 3 |
| Cướp tiêu | 2 (mua thêm tối đa 3 lượt, 2 lượng/lượt) |
| Vào Ngũ Hành Sơn | 3 |
| Vượt ải (mỗi chế độ) | 1 lượt miễn phí, tối đa 5 lượt (5 lượng/lượt thêm) |

**Vòng tuần (Weekly loop)** — các hoạt động bang hội và PvP lớn xoay vòng theo thứ, xem lịch đầy đủ ở [07 — Lịch hoạt động](07-pk-va-hoat-dong.md#2-lịch-hoạt-động-trong-tuần).

## 3. Lộ trình phát triển theo cấp

| Cấp | Mở khóa / Thay đổi | Nguồn |
| :---: | :--- | :--- |
| 1 | Tạo nhân vật (chưa có môn phái). EXP từ quái **×6** khi `lv < 10` | `Char.expReceive` |
| 10 | **Gia nhập môn phái** (nhập môn). Trang bị bắt đầu có dòng chỉ số ngẫu nhiên (đồ `level ≥ 10`) | Text hướng dẫn, `Item.createOptionItem` |
| < 20 | EXP từ quái **×3** | `Char.expReceive` |
| 20 | Vào **Khu mua bán** (mở gian hàng) | `Map.java`, text hướng dẫn |
| 30 | **Vượt ải**, **Vận tiêu / Cướp tiêu**, **Lôi đài**, **Ngũ Hành Sơn** | thông báo trong `Map.java` |
| 35 / 55 / 75 | Nhận quà cấp tại NPC **Tiền Thiên Phú** | `Map.addXPForChar` |
| 40 | Bật **PK đồ sát/đồ tể**, **tạo/gia nhập bang**, **Chiến trường Chính – Tà** | `Map.doChangeTypePk`, text hướng dẫn |
| 50 | Sinh tử cốc (⚠️ hiện đang tắt đăng ký) | `MapSinhTu.timeReg` |
| < 60 | Nhận thêm **+100% EXP hỗ trợ tân thủ**; được **bảo hộ PK giờ vàng** | `expReceive`, `isTimeBaoHo` |
| 94 | Cấp tối đa thực tế | `Map.limitLv` |

> **Lưu ý quan trọng cho GD:** khi **chưa nhập môn**, server **không cộng chỉ số trang bị** vào nhân vật
> (vòng cộng option trong `calculateAttrib` nằm trong `if (nhapmon)`), và toàn bộ sức mạnh từ Sức mạnh được đổ vào
> `Sát thương cơ bản` thay vì `ST hệ`.

## 4. Thế giới — danh sách bản đồ

Bản đồ được khai báo cứng trong `RealController.java`. Mỗi bản đồ chia thành nhiều **khu (Region)**, tối đa 20 người/khu;
người chơi khác khu không nhìn thấy và không tương tác được với nhau.

### 4.1. Làng / Thành / Môn phái

| ID | Tên | Vai trò |
| :---: | :--- | :--- |
| 0 | An Bình Trấn | Làng chính, NPC cường hóa (Lực Uy), quà, NPC môn phái |
| 5 | Tuyết Sơn Trấn | NPC Ngôn Hy (bang hội, vượt ải, chiến trường) |
| 34 | Trúc Lâm Tự | Môn phái hệ **Kim** |
| 35 | Vô Cực Đạo | Môn phái hệ **Thổ** |
| 36 | Thủy Liên Viện | Môn phái hệ **Thủy** |
| 37 | Ma Chu Cốc | Môn phái hệ **Mộc** |
| 38 | Hỏa Long Bang | Môn phái hệ **Hỏa** |
| 56–60 | Hậu sơn các phái | Khu riêng của từng môn phái |
| 61 | Chợ | Mua bán |
| 84 | Khu mua bán | Gian hàng người chơi (cấp 20+) |
| 110 | Thương Hội Long Môn | Điểm trả tiêu |

### 4.2. Bản đồ luyện cấp (`isMapTrain`)

| Nhóm | Bản đồ (ID) |
| :--- | :--- |
| Khởi đầu | Trung Vạn Sơn (1), Thượng Vạn Sơn (2), Bến tàu An Bình (3), Vũng Cầu (4), Hạ Vạn Sơn (6), Hạ Bách Tùng (7), Thác Cây Cô Đơn (8), Bến tàu Cát Lở (9), Bãi Nhộng (10) |
| Trung cấp | Lại Sơn (11), Hồ Vực (12), Rừng Hà Bá (13), Rừng Vũ Nữ (14), Tĩnh Khâu (15), Đông Mỹ (16), Thác Băng (17), Thạch Hàn (18), Sa Kim (19), Sa Thổ (20), Hang Ma Trơi (21), Vực Ngoằn Ngoèo (22), Vực Biên Bức (23), Ốc đảo Thanh Diệp (24), Đầm Gai (25) |
| Cao cấp | Thượng Bách Tùng (29), Vực Song Hỏa Thụ (30), Song Cầu (32), Hắc Vực (33), Trường Dã (41), Cồn Khất Lang (45), Cồn Khương Lang (49), Hắc Tuyền Lâm (67) |
| Trường Bạch | Chân núi Trường Bạch (74), Đông/Tây Trường Bạch Sơn (75, 76), U Viễn Cốc (77), U Minh Sơn (78), Hỏa Hầu Giới (79), Đầm Tử Vong (80), Nữ Tặc Lâm (81), Phù Du Lâm (82), Đầm Độc Oa (83) |
| Côn Lôn & xa hơn | Đầm Hắc Thủy (88), Lưu Sa Hà (89), Mạc Cát Lâm (94), Thanh Thành Sơn (95), Mai Lý Sơn (96), Mạc Cao Quật (97), Tường Vân Động (98), Điểm Thương Động (99), Dược Vương Cốc (100), Kỳ Linh Cốc (101), Tần Lăng (102), Vạn Lý Sơn (103) |

### 4.3. Bản đồ chức năng / hoạt động

| ID | Tên | Loại (class) | Hoạt động |
| :---: | :--- | :--- | :--- |
| 27 | Lãnh Địa Bang | `MapBangHoi` | Khu riêng bang hội |
| 31, 46, 48 / 52–54 | Hang Động 1–3 | `Map` / `MapHangDong` | Hang động bang |
| 50 | Ốc Đảo 1 / Khu vực chờ | `Map` | Chờ thi đấu Lôi đài |
| 51 | Đấu trường | `MapThachDau` | Thách đấu |
| 55 | Sinh tử cốc | `MapSinhTu` | Sinh tử lôi đài |
| 65 | Vượt ải | `MapPhoBan` | Phó bản cá nhân / nhóm |
| 66 | Ốc Đảo | `Map` (map tù) | Nơi giam người có điểm PK |
| 68–73 | Chân núi Ngũ Hành, Thổ/Hỏa/Thủy/Mộc/Kim Sơn | `MapMineral` | Ngũ Hành Sơn + Chiến trường Chính – Tà |
| 85 | Lôi đài | `MapLoiDai` | Lôi đài theo nhóm cấp |
| 86, 87 | Khu an toàn | `MapMineral` | Khu chờ Chính đạo / Tà đạo |
| 91 | Đấu trường | `Map` | Đấu trường tự do |
| 104, 105 | Tiên Lâm, Map chờ Tiên Lâm | `MapHaiQua` | Giải cứu Thụ Thần (bang) |
| 106 | Map đấu trường bang | `Map` | Đấu trường bang |
| 108 | Tàng Kiếm Sơn Trang | `Map` | Hoạt động riêng |
| 109 | Lôi đài môn phái | `MapPk` | PK tự do trong map |
| 111–113, 114–116, 117–119, 121 | Đầm lầy, Núi tuyết, Sa mạc, Núi châu báu | `MapVuotAiHangDong` | Vượt ải hang động 3x–9x |

## 5. Các hệ thống chính (bản đồ tài liệu)

```text
                    ┌──────────── Nhân vật (02) ────────────┐
                    │ Môn phái · Ngũ Hành · Tiềm năng · Skill│
                    └───────┬───────────────────────┬───────┘
                            │                       │
              Cấp & EXP (03)│                       │Trang bị (05) ──▶ Cường hóa (06)
                            ▼                       ▼
                    ┌──────────── Chiến đấu (04) ────────────┐
                    └───────┬───────────────────────┬───────┘
                            ▼                       ▼
                  PvE / PvP / Sự kiện (07)     Bang hội (08)
                            └──────────┬────────────┘
                                       ▼
                                  Kinh tế (09)
```
