# 05 — Vật phẩm & Trang bị

## 1. Mô hình dữ liệu vật phẩm (4 lớp)

```text
[Dữ liệu tĩnh — sửa trong DB/Excel]                [Dữ liệu động — sinh ra khi rơi/tạo]
┌───────────────────────────────┐                  ┌──────────────────────────────────┐
│ NamOption (tob_name_attribute)│◀── tra cứu ──────│ Dòng chỉ số trên món đồ           │
│ Định nghĩa ~360 loại dòng chỉ │                  │ (id dòng, value, value2, value3)  │
│ số, dải Min/Max theo mốc cấp, │                  └───────────────▲──────────────────┘
│ bảng cộng thêm khi cường hóa  │                                  │ 1 món có N dòng
└───────────────────────────────┘                  ┌───────────────┴──────────────────┐
┌───────────────────────────────┐                  │ Món đồ trong túi / đang mặc       │
│ ItemTemplate (tob_item_templ.)│◀── tham chiếu ───│ màu, cấp cường hóa (plus), khóa,  │
│ Tên, loại, cấp, phái, giá...  │                  │ số lượng, độ bền, hạn dùng...     │
└───────────────────────────────┘                  └──────────────────────────────────┘
```

- **Đồ có chỉ số cố định** (thuốc, nguyên liệu, sách, đồ nhiệm vụ…): copy nguyên các dòng ghi sẵn trong template, màu = cột `color`.
- **Trang bị ngẫu nhiên** (rơi từ quái, Boss, rương): sinh chỉ số theo 3 bước ở [mục 4](#4-cách-sinh-chỉ-số-trang-bị-ngẫu-nhiên).

## 2. Phân loại vật phẩm

### 2.1. Ô trang bị trên nhân vật

| Ô (`POS_*`) | Vị trí | Ô (`POS_*`) | Vị trí |
| :---: | :--- | :---: | :--- |
| 0 | Nón | 10 | Phi phong |
| 1 | Dây chuyền | 11 | Thú cưỡi |
| 2 | Ngọc bội | 12 | Thời trang |
| 3 / 4 | Nhẫn trái / phải | 13 | Ấn |
| 5 | Áo | 14 | Pet (lồng đèn pet cũ) |
| 6 | Đai lưng | 15 | Pháp bảo |
| 7 | Găng tay | 16 | Thời trang vũ khí |
| 8 | Giày | 17 | Lồng đèn Trung thu |
| 9 | Vũ khí | 18 | Lệnh bài hộ vệ |

**10 món "trang bị chính"** dùng để tính hiệu ứng full set: Nón, Dây chuyền, Ngọc bội, 2 Nhẫn, Áo, Đai, Găng, Giày, Vũ khí.

### 2.2. Loại vật phẩm (`ItemTemplate.type`) — theo dữ liệu thực tế trong Excel

| `type` | Loại | Số mẫu | Ghi chú |
| :---: | :--- | :---: | :--- |
| 0 | Áo | 56 | Theo phái (`clazz`) |
| 1 | Nón | 46 | |
| 2 | Giày | 52 | |
| 3 | Găng tay | 47 | |
| 4 | Đao — Trúc Lâm | 10 | Vũ khí |
| 5 | Kiếm nhỏ — Thủy Liên | 11 | Vũ khí |
| 6 | Bổng — Hỏa Long | 10 | Vũ khí |
| 7 | Kiếm lớn — Vô Cực | 10 | Vũ khí |
| 8 | Phi đao/Ám khí — Ma Chu | 10 | Vũ khí |
| 9 | Nhẫn | 23 | Dùng chung |
| 10 | Dây chuyền | 17 | Dùng chung |
| 11 | Ngọc bội | 17 | Dùng chung |
| 12 | Đai lưng | 51 | Theo phái |
| 13 | Lệnh bài hộ vệ | 1 | |
| 14 / 15 | Bình HP / Bình MP | 4 / 3 | Tiêu hao |
| 16 | Vật phẩm nhiệm vụ | 57 | |
| 17 | Nguyên liệu bang | 4 | |
| 18 | Đá cường hóa (cấp 1/2/3: ID 152/153/154) | 3 | |
| 19 | Sách kỹ năng | 40 | |
| 21 | Vật phẩm tiện ích (lệnh bài, X2/X3 EXP, bùa may mắn/bảo hộ…) | 113 | |
| 22 | Thời trang vũ khí | 12 | |
| 23 | Tẩy Luyện Đan / Hồi Nguyên Đan | 2 | Tẩy tiềm năng / kỹ năng |
| 24 | Rương | 4 | |
| 25 | Mảnh Lục Bảo | 90 | |
| 26 | Pháp bảo | 1 | |
| 27 | Sách kỹ năng Pet | 36 | |
| 28 | Nguyên liệu Lục Bảo | 45 | |
| 33–38 | Đồ sự kiện, thức ăn, thức ăn pet, lồng đèn | — | |
| 39 | Ấn (Thanh Long / Bạch Hổ / Chu Tước / Huyền Vũ) | 4 | |
| 41 | Mảnh Ấn | 120 | |
| 44 | Pet | 15 | |
| 45 | Thời trang | 20 | |
| 46 | Bí phổ (công thức ghép Lục Bảo) | 15 | |
| 49 | Tóc | 79 | |
| 52 | Đá chuyển hóa | 3 | |
| 53 / 54 | Nguyên liệu may / nâng cấp Phi phong | 6 / 30 | |
| 55 | Phi phong | 16 | |
| 56 | Thú cưỡi | 8 | |
| 100 / 101 | Xu / Lượng (vật phẩm tiền) | 1 / 1 | |

> ⚠️ Các hằng `TYPE_*` khai báo ở đầu `Item.java` (vd `TYPE_QUAN = 1`, `TYPE_KIEM = 3`) **không khớp** dữ liệu thật. Khi nhập dữ liệu hãy theo bảng trên.

### 2.3. Danh mục (`cat`) và nơi chứa

| `cat` | Ý nghĩa | | Nơi chứa | Ý nghĩa |
| :---: | :--- | :-: | :---: | :--- |
| 3 | Trang bị / vật phẩm thường | | 0 | Hành trang |
| 4 | Thuốc (potion) | | 1 | Đang mặc |
| 6 | Nguyên liệu (material) | | 2 | Rương |
| | | | 3 | Gian hàng |
| | | | 4 / 5 | Túi phụ 1 / 2 |
| | | | 6 | Rương PK |

Giới hạn chồng: thuốc **999**, nguyên liệu **1000**, thuốc mua bằng lượng **9999**.

## 3. Phẩm chất (màu)

| Mã | Màu | % cộng chỉ số (`HE_SO_MAU`) | Phi phong (`HE_SO_MAU_PP`) | Ấn (`HE_SO_MAU_AN`) | Ghi chú |
| :---: | :--- | :---: | :---: | :---: | :--- |
| 0 | Trắng | 0% | 0% | 0% | |
| 1 | Xanh dương | 5% | 5% | 5% | |
| 2 | Vàng | 10% | 10% | 10% | **Từ màu này mới cường hóa được** |
| 3 | Tím | 20% | 30% | 20% | |
| 4 | Cam | 30% | 60% | 30% | Màu cao nhất của đồ rơi ngẫu nhiên |
| 5 | Xanh lá | 50% | — | — | Đồ Set **Lục Bảo** |

## 4. Cách sinh chỉ số trang bị ngẫu nhiên

> **Ví dụ xuyên suốt:** một **Đao cấp 35, màu Cam** (`type = 4`, `level = 35`, `color = 4`).

### 4.1. Bước 1 — Sát thương cơ bản của vũ khí

Chỉ áp dụng cho vũ khí (`type` 4–8):

```text
baseMin = DAM_VK[(level / 5) × 2]     × HE_SO_DAM_BASIC[phái]
baseMax = DAM_VK[(level / 5) × 2 + 1] × HE_SO_DAM_BASIC[phái]
STCB    = base × (1 + HE_SO_MAU[màu] / 100)            (làm tròn xuống)
```

**Bảng `DAM_VK` (STCB gốc theo cấp đồ):**

| Cấp đồ | Min–Max | Cấp đồ | Min–Max | Cấp đồ | Min–Max |
| :---: | :---: | :---: | :---: | :---: | :---: |
| 1–4 | 1–5 | 35–39 | 150–300 | 70–74 | 430–860 |
| 5–9 | 1–5 | 40–44 | 180–360 | 75–79 | 480–960 |
| 10–14 | 10–20 | 45–49 | 220–440 | 80–84 | 530–1060 |
| 15–19 | 30–60 | 50–54 | 260–520 | 85–89 | 580–1160 |
| 20–24 | 60–120 | 55–59 | 300–600 | 90–94 | 640–1280 |
| 25–29 | 90–180 | 60–64 | 340–680 | 95–99 | 700–1400 |
| 30–34 | 120–240 | 65–69 | 380–760 | 100–104 | 770–1540 |

> Cách tra: `index = (level / 5) × 2`, lấy cặp `DAM_VK[index], DAM_VK[index + 1]`. Mảng đầy đủ trong `Item.java`:
> `1,5, 1,5, 10,20, 30,60, 60,120, 90,180, 120,240, 150,300, 180,360, 220,440, 260,520, 300,600, 340,680, 380,760, 430,860, 480,960, 530,1060, 580,1160, 640,1280, 700,1400, 770,1540`

**Hệ số vũ khí theo phái:** Đao 1,25 · Kiếm nhỏ 1,50 · Bổng 1,30 · Kiếm lớn 1,00 · Ám khí 0,60.

**Ví dụ Đao Lv35:** `DAM_VK[14..15] = 150–300` → × 1,25 = `187–375` → Cam +30% = **`243–487`**.

| Màu | Trắng | Xanh | Vàng | Tím | **Cam** |
| :--- | :---: | :---: | :---: | :---: | :---: |
| STCB Đao Lv35 | 187–375 | 196–393 | 205–412 | 224–450 | **243–487** |

Ngoài ra mọi trang bị có thêm dòng **"Số lần mở khóa"** ngẫu nhiên 2–5.
Đồ có `level < 10` dừng ở bước này (không có dòng phụ).

### 4.2. Bước 2 — Bốc dòng chỉ số

Mỗi loại đồ có **4–6 nhóm dòng**. Với mỗi nhóm, server quay 2 lần **độc lập**:

1. **Lần 1** — tỷ lệ theo màu: trúng thì nhận **1 dòng ngẫu nhiên** trong nhóm.
2. **Lần 2** — tỷ lệ theo màu: trúng thì nhận thêm **1 dòng khác** trong nhóm (chưa có trên đồ).

**Bảng tỷ lệ (Trắng / Xanh / Vàng / Tím / Cam):**

| Ký hiệu | Lần 1 | Lần 2 |
| :---: | :---: | :---: |
| **A** | 100 / 100 / 100 / 100 / 100 | 0 / 0 / 0 / 10 / **100** |
| **B** | 80 / 80 / 90 / 95 / 100 | 0 / 0 / 0 / 5 / 10 |
| **C** | 3 / 5 / 10 / 50 / 80 | 0 |
| **D** | 100 (mọi màu) | 0 |

**Nhóm dòng theo loại đồ** (`OPTION_ITEM_GEN`):

| Loại | Nhóm 0 | Nhóm 1 | Nhóm 2 | Nhóm 3 | Nhóm 4 | Nhóm 5 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Áo** | Kháng 1 trong 5 hệ — **A** | Sinh khí / Thân pháp — **B** | Sinh lực / Nội lực — **B** | Phản đòn / Triệt tiêu ST — **C** | | |
| **Nón** | Kháng 5 hệ — **A** | Sinh khí / Thân pháp — **B** | Sinh lực / Nội lực — **B** | Giảm ST chí mạng / Phản đòn — **C** | | |
| **Giày** | Kháng 5 hệ — **A** | Sinh khí / Thân pháp — **B** | Sinh lực / Nội lực — **B** | Né tránh — **C** | | |
| **Găng** | Kháng 5 hệ — **A** | Sinh khí / Thân pháp — **B** | Sinh lực / Nội lực — **B** | Chính xác / ST chí mạng — **C** | | |
| **Vũ khí** | Đánh lan / ST chí mạng — **C** | ST hệ phái (phẳng) — **D** | ST hệ phái % — **C** | Sức mạnh / Linh khí — **B** | Sinh lực / Nội lực — **B** | ST lên Trùm / Động vật / Người / Thủ lĩnh / Thực vật / Tinh anh — **C** |
| **Nhẫn** | ST hệ % (1 trong 5 hệ) — **D** | Sức mạnh / Linh khí — **B** | Sinh lực / Nội lực — **B** | ST chí mạng / Tl chí mạng — **C** | | |
| **Dây chuyền** | ST hệ % (5 hệ) — **D** | Sức mạnh / Linh khí — **B** | Sinh lực / Nội lực — **B** | Kháng tất cả — **C** | | |
| **Ngọc bội** | ST hệ % (5 hệ) — **D** | Sức mạnh / Linh khí — **B** | Sinh lực / Nội lực — **B** | Hồi nội lực / ST chí mạng — **C** | | |
| **Đai lưng** | Kháng 5 hệ — **A** | Sinh khí / Thân pháp — **B** | Sinh lực / Nội lực — **B** | Hồi sinh lực / Giảm ST chí mạng — **C** | | |

> Nhóm vũ khí "ST hệ phái" dùng đúng dòng của phái cầm vũ khí: Đao → Kim sát, Kiếm nhỏ → Thủy sát, Bổng → Hỏa sát, Kiếm lớn → Thổ sát, Ám khí → Độc sát.

**Đọc bảng — ý nghĩa thực tế:**
- Áo/Nón/Giày/Găng/Đai **Cam** luôn có **2 dòng kháng khác nhau**; Tím chỉ có 10% ra dòng kháng thứ 2.
- Dòng "đặc biệt" (nhóm **C**) gần như chỉ xuất hiện ở đồ Tím (50%) và Cam (80%).
- Vũ khí Cam vẫn có 20% không ra "ST hệ %".

### 4.3. Bước 3 — Tính giá trị từng dòng

Dải giá trị lấy từ sheet `NamOption` (cột `vlmin`, `vlmax` — mỗi cột là danh sách theo mốc 10 cấp).

```text
1. index = level / 10 − 1                          → lấy [vlmin, vlmax] = [valueMin[index], valueMax[index]]
2. Chia đôi theo cấp lẻ:
      level % 10 < 5  → nửa dưới [vlmin, giữa]
      level % 10 ≥ 5  → nửa trên [giữa, vlmax]
   delta = độ rộng nửa đã chọn
3. Thu hẹp theo màu:
      rMin = min_nửa + delta × HE_SO_MAU[màu] / 100
      rMax = min_nửa + delta × HE_SO_MAU[màu + 1] / 100     (Cam: rMax = max_nửa, không chặn trần)
   value = random[rMin, rMax]
4. Dòng kiểu Min–Max (typeOption 5): value1 = value − 10%, value2 = value + 10%,
      rồi không cho thấp hơn valueMin/valueMax của mốc.
   Dòng kiểu cố định theo cấp (typeOption 6): value1 = valueMin[level/10], value2 = valueMax[level/10].
5. Cộng thưởng màu lần cuối: value × (1 + HE_SO_MAU[màu] / 100)
```

**Ví dụ — "Sinh lực: #" mốc Lv30–39 có `[300, 500]`, đồ Lv35 → nửa trên `[400, 500]`, delta = 100:**

| Màu | Khoảng quay | Thưởng màu | **Kết quả** |
| :--- | :---: | :---: | :---: |
| Trắng | 400 – 405 | +0% | **400 – 405** |
| Xanh | 405 – 410 | +5% | **425 – 430** |
| Vàng | 410 – 420 | +10% | **451 – 462** |
| Tím | 420 – 430 | +20% | **504 – 516** |
| **Cam** | **430 – 500** | **+30%** | **559 – 650** |

Cùng mốc nhưng đồ **Lv30** (nửa dưới `[300, 400]`): Tím 384–396, Cam 429–520.

**Nhận xét cân bằng:** khoảng giữa các màu rất hẹp (5–10%) trừ màu Cam (70%) → đồ Cam vừa mạnh hơn hẳn vừa có biên độ lớn,
tạo động lực "săn đồ Cam chỉ số đẹp". Đồ cấp **x5–x9** luôn mạnh hơn đồ **x0–x4** cùng mốc.

### 4.4. Dòng thưởng khi cường hóa +10

Đồ (không phải Ấn) đạt **+10** nhận ngẫu nhiên **1** trong 5 dòng "5 hit" (Vô Song, Tuyệt Sát, Bá Thể, Truy Ảnh, Thanh Phong). Xem [06](06-cuong-hoa-va-nang-cap.md).

## 5. Rơi đồ từ quái thường

> Nguồn: `Monster.onDie` (khoảng dòng 1130–1400). Chỉ người kết liễu (`belong`) mới nhặt được trong thời gian đầu.

### 5.1. Có rơi đồ hay không

```text
P(rơi) = 70% − (lv_người − lv_quái) × 10%     kẹp trong [5%, 70%]
Ngoại lệ: lv_người < 30 và chênh ≤ 1 cấp → 80%;  ở map tù → không rơi
```

### 5.2. Các món có thể rơi (khi đã qua bước 5.1)

| Vật phẩm | Tỷ lệ | Số lượng / điều kiện |
| :--- | :--- | :--- |
| Bình HP/MP | 80% (lv < 30) · 50% · Thủy Liên lv ≥ 20: 30% | 5–10 bình. Không rơi trong phó bản |
| Xu | 1% (lv < 20) · 0,1% | `max(lv_người, lv_quái) × 50`, giảm 10%/cấp người chơi cao hơn quái. Bang chiếm map thu thuế 5% |
| Lệnh bài gia tốc cấp độ | 0,5% | lv ≥ 11, quái > lv 11, người không thấp hơn quái |
| Đá cường hóa cấp 1 | 0,5% | lv ≥ 11, quái > lv 11, chênh ≤ 3 cấp |
| **Trang bị** | `max(10%, 20% − lv_quái/12)` | Đã nhập môn. Màu theo bảng 5.3. 1% đồ được +5 cấp |
| Mảnh Ấn | 0,1% | Quái ≥ lv 20, chênh ≤ 5 cấp |

### 5.3. Phẩm chất trang bị rơi

```text
b = "Tăng tỉ lệ rơi đồ hiếm %" / 10  +  (60 − lv_người) × 10   (phần sau chỉ khi lv < 60)
rd = random(0..9999)
rd <  10 + b           → Cam
rd ≤ 310 + b           → Tím
rd ≤ 1810 + b          → Vàng
rd ≤ 4310 + b          → Xanh
còn lại                → Trắng
```

| Màu (không có bonus, lv ≥ 60) | Tỷ lệ |
| :--- | :---: |
| Cam | 0,10% |
| Tím | 3,0% |
| Vàng | 15,0% |
| Xanh | 25,0% |
| Trắng | 56,9% |

> Người chơi dưới cấp 60 được bonus: ví dụ lv 40 có `b = 200` → Cam tăng lên **2,1%**.

## 6. Thuộc tính khác của món đồ

| Thuộc tính | Ý nghĩa |
| :--- | :--- |
| Khóa (`lock`) | Đồ khóa không giao dịch được. Cường hóa bằng đá khóa → đồ bị khóa |
| Hết hạn (`HET_HAN`, phút) | Đồ thời hạn; hết hạn thì không còn cộng chỉ số và bị xóa |
| Độ bền (`doben`, 0–100) | Dùng cho Phi phong; ≤ 30 thì không còn cộng chỉ số |
| Cấp đồ > cấp nhân vật | Mặc được nhưng **không cộng chỉ số** |
| Giá bán tối đa ở gian hàng | Theo nhóm vật phẩm (`Item.MAX_PRICE_CHAR_SELL`) |
