# 02 — Nhân vật & Môn phái

## 1. Mục tiêu thiết kế

- 5 môn phái ứng với 5 hệ Ngũ Hành, mỗi phái có **một loại vũ khí riêng** và **bộ hệ số quy đổi chỉ số riêng** → tạo khác biệt vai trò (đỡ đòn / sát thương / né tránh).
- Quan hệ **tương khắc** giữa các phái là trục cân bằng PvP chính (chi tiết công thức ở [04](04-he-thong-chien-dau.md#4-ngũ-hành-tương-khắc)).

## 2. Năm môn phái

| `classID` | Môn phái | Hệ | Giới tính | Vũ khí (`type`) | Hệ số ST vũ khí | Dòng ST hệ |
| :---: | :--- | :---: | :---: | :--- | :---: | :--- |
| 0 | **Trúc Lâm Tự** | Kim | Nam | Đao (`4`) | 1,25 | Kim sát (`SAT_THUONG_VAT_LY`, ID 37) |
| 1 | **Hỏa Long Bang** | Hỏa | Nam | Bổng (`6`) | 1,30 | Hỏa sát (ID 31) |
| 2 | **Thủy Liên Viện** | Thủy | Nữ | Kiếm nhỏ (`5`) | 1,50 | Thủy sát (ID 33) |
| 3 | **Vô Cực Đạo** | Thổ | Nam | Kiếm lớn (`7`) | 1,00 | Thổ sát (ID 35) |
| 4 | **Ma Chu Cốc** | Mộc (Độc) | Nữ | Ám khí / Phi đao (`8`) | 0,60 | Độc sát (ID 39) |
| 5 | *Chưa nhập môn* | — | Nam/Nữ | Đồ tân thủ | — | Dồn vào Sát thương cơ bản |

- Giới tính cố định theo phái (`Char.isCharNam/isCharNu`): Trúc Lâm, Hỏa Long, Vô Cực là nam; Thủy Liên, Ma Chu là nữ.
- Trang bị có cột `clazz` trong sheet `ItemTemplate` — chỉ phái tương ứng mới mặc được (`5` = dùng chung / tân thủ, `-1` = không giới hạn).
- "Hệ số ST vũ khí" là `HE_SO_DAM_BASIC` dùng khi sinh Sát thương cơ bản cho vũ khí (xem [05](05-vat-pham-va-trang-bi.md#41-bước-1--sát-thương-cơ-bản-của-vũ-khí)).

## 3. Ngũ Hành

Vòng **tương khắc** (bên trái khắc bên phải):

```text
   Kim ──khắc──▶ Mộc ──khắc──▶ Thổ ──khắc──▶ Thủy ──khắc──▶ Hỏa ──khắc──▶ Kim
(Trúc Lâm)    (Ma Chu)      (Vô Cực)     (Thủy Liên)   (Hỏa Long)
```

| Môn phái | Khắc (đánh mạnh hơn) | Bị khắc bởi (đánh yếu hơn) |
| :--- | :--- | :--- |
| Trúc Lâm (Kim) | Ma Chu (Mộc) | Hỏa Long (Hỏa) |
| Ma Chu (Mộc) | Vô Cực (Thổ) | Trúc Lâm (Kim) |
| Vô Cực (Thổ) | Thủy Liên (Thủy) | Ma Chu (Mộc) |
| Thủy Liên (Thủy) | Hỏa Long (Hỏa) | Vô Cực (Thổ) |
| Hỏa Long (Hỏa) | Trúc Lâm (Kim) | Thủy Liên (Thủy) |

> **Ghi chú kỹ thuật:** server dùng biến `he` (khác `classID`) để tính tương khắc:
> `he = {4, 2, 0, 3, 1}[classID]`; A khắc B khi `(A.he + 2) % 5 == B.he`, B khắc A khi `(A.he + 3) % 5 == B.he`.

## 4. Bốn chỉ số tiềm năng

| Chỉ số | ID option | Tác dụng chính |
| :--- | :---: | :--- |
| **Sức mạnh** | 24 | Tăng ST hệ (sau khi nhập môn) / STCB (trước khi nhập môn) |
| **Sinh khí** | 21 | Tăng Sinh lực tối đa (HP) |
| **Linh khí** | 23 | Tăng Nội lực tối đa (MP) |
| **Thân pháp** | 22 | Tăng Né tránh và Chính xác |

### 4.1. Điểm nhận được khi lên cấp

Mỗi lần lên 1 cấp (`Map.addXPForChar`):

| Nhận | Số lượng |
| :--- | :---: |
| Cả 4 chỉ số tiềm năng tự tăng | **+1 mỗi chỉ số** |
| Điểm tiềm năng tự do (`base_point`) | **+5** (người chơi tự phân bổ) |
| Điểm kỹ năng (`skillPoint`) | **+1** |
| HP/MP | Hồi đầy |

**Giá trị khởi điểm / sau khi tẩy:** dùng *Tẩy Luyện Đan* (`resetTiemNang`):

```text
Mỗi chỉ số       = 10 + (lv − 1)
Điểm tự do       = (lv − 1) × 5
```

Dùng *Hồi Nguyên Đan* (`resetKyNang`): mọi kỹ năng (trừ đánh thường) về cấp 0, hoàn lại `skillPoint = lv − 1`.

### 4.2. Bảng quy đổi tiềm năng → chỉ số chiến đấu

Tổng tiềm năng = điểm gốc + điểm cộng từ trang bị/kỹ năng bang/pet. Hệ số theo từng phái (`Char.calculateAttrib`):

| Môn phái | ST hệ Min / điểm Sức mạnh | ST hệ Max / điểm Sức mạnh | HP / điểm Sinh khí | MP / điểm Linh khí | Né tránh / điểm Thân pháp | Chính xác / điểm Thân pháp |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| Trúc Lâm (Kim) | 2 | **4** | **81** | 24 | 3 | 5 |
| Hỏa Long (Hỏa) | **3** | **4** | 71 | 20 | 3 | 5 |
| Thủy Liên (Thủy) | 2 | 3 | 51 | **45** | **5** | 6 |
| Vô Cực (Thổ) | 2 | **4** | 61 | 28 | 4 | 5 |
| Ma Chu (Mộc) | 2 | 3 | 51 | 40 | **5** | **7** |

**Đọc bảng — vai trò ngầm định:**
- **Trúc Lâm**: máu trâu nhất (81 HP/điểm), sát thương dao động rộng → *tanker/đấu sĩ*.
- **Hỏa Long**: sát thương tối thiểu cao nhất (3–4) → *sát thương ổn định*. Có thêm cơ chế đốt (bỏng).
- **Thủy Liên**: MP cao nhất, né tốt; kỹ năng có thể ăn thêm ST theo chênh lệch MP → *pháp sư / hỗ trợ*.
- **Vô Cực**: cân bằng.
- **Ma Chu**: chính xác & né cao nhất, ST độc theo thời gian → *sát thủ/rối*.

### 4.3. Công thức HP / MP / Né / Chính xác cuối

```text
HP_max = (HSKhí × Sinh khí tổng + Σ "Sinh lực: #" + bonus full set + bonus tóc đặc biệt)
         × (1 + Σ "Sinh lực: #%" / 10000)

MP_max = (HSLinh × Linh khí tổng + Σ "Nội lực: #" + bonus tóc đặc biệt)
         × (1 + "Nội lực: #%" / 10000)

Né tránh  = HSNé × Thân pháp tổng + Σ "Né tránh: #"   rồi × (1 + Σ "Né tránh: #%" / 10000)
Chính xác = HSCX × Thân pháp tổng + Σ "Chính xác: #"  rồi × (1 + Σ "Chính xác: #%" / 10000)

ST hệ (Min–Max) = HS × Sức mạnh tổng + Σ dòng ST hệ trên đồ
                  + (phần từ Sức mạnh) × "ST hệ %" / 10000
```

> "ST hệ %" (vd *Kim sát: #%*) **chỉ nhân trên phần đến từ Sức mạnh**, không nhân trên dòng ST hệ phẳng của trang bị.

### 4.4. Những nguồn cộng chỉ số

| Nguồn | Điều kiện |
| :--- | :--- |
| Trang bị đang mặc | Đã nhập môn **và** `level đồ ≤ level nhân vật` (riêng Ấn không xét cấp). Bỏ qua đồ hết hạn |
| Bộ đồ Set (Định Quốc, An Bang, Nguyệt Ảnh…) | Mặc đủ món, kích hoạt dòng `KICH_HOAT_*` |
| Hiệu ứng full set cường hóa | Xem [06 — mục 3](06-cuong-hoa-va-nang-cap.md#3-hiệu-ứng-full-set-cường-hóa) |
| Kỹ năng bị động | Cộng theo cấp kỹ năng |
| Kỹ năng bang | Trong thời gian đã nhận (xem [08](08-bang-hoi.md#5-kỹ-năng-bang)) |
| Pet, Thú cưỡi, Ấn, Phi phong, Pháp bảo, Lồng đèn | Xem [06](06-cuong-hoa-va-nang-cap.md) |
| Buff kỹ năng, thức ăn, bùa | Trong thời gian hiệu lực (`hOptionsEff`) |
| Tóc đặc biệt | Một số kiểu tóc: +3000 HP/MP, +10% ST quái, +500 HP hút từ quái… |

Mọi thay đổi (mặc/tháo đồ, lên cấp, cường hóa, buff…) đều **tính lại toàn bộ từ đầu** (không cộng dồn), nên không có sai số tích lũy.

## 5. Kỹ năng

### 5.1. Cấu trúc kỹ năng

Dữ liệu kỹ năng nằm ở DB `tob_skill_template` (chưa có trong file Excel). Mỗi kỹ năng (`SkillTemplate`) có:

| Thuộc tính | Ý nghĩa |
| :--- | :--- |
| `type` | `0` Tấn công · `1` Hỗ trợ (buff) · `2` Bị động |
| `lvRequire[]` | Cấp nhân vật yêu cầu cho từng cấp kỹ năng |
| `mp[]` | MP tiêu hao theo cấp |
| `coolDown[]` | Thời gian hồi (ms) theo cấp |
| `ntarget[]` | Số mục tiêu tối đa theo cấp |
| `range` | Tầm đánh |
| `timeLive[]` | Thời gian tồn tại của buff (giây) |
| `option` | Danh sách dòng chỉ số kỹ năng cộng thêm theo cấp (ST, % hiệu ứng…) |

### 5.2. Quy tắc học / cộng điểm

| Quy tắc | Giá trị |
| :--- | :--- |
| Cấp tối đa mỗi kỹ năng | **10** |
| Kỹ năng ID 0 | Đánh thường — không cộng điểm, **không gây ST hệ** (chỉ có STCB) |
| Điểm cần mỗi cấp | 1 điểm |
| Kỹ năng 8x (ID 8) | Từ cấp 2 trở đi cần **3 điểm** + **Bí kíp 8x** của phái |
| Trang bị "+# kỹ năng" | Cộng cấp ảo cho kỹ năng (tất cả / tấn công / bị động / hỗ trợ) |
| Thời gian chờ giữa 2 lần ra chiêu | 1000 ms (`TIME_DELAY_PRESENT_SKILL`) |
