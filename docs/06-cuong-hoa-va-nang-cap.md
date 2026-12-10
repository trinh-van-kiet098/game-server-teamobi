# 06 — Cường hóa & Nâng cấp

## 1. Mục tiêu thiết kế

- Cường hóa là **hố tiêu xu/lượng/đá chính** của game; tỷ lệ giảm rất mạnh từ +10 trở lên.
- Có **mốc an toàn** (+5, +10) để người chơi không mất trắng.
- Thưởng mốc: dòng "5 hit" ở +10, hiệu ứng full set ở 10 món +10/+12/+13/+15, kích hoạt Nộ / Thiên ngoại lưu tinh.

## 2. Cường hóa trang bị

### 2.1. Điều kiện

| Hạng mục | Quy định |
| :--- | :--- |
| Nơi thực hiện | NPC **Lực Uy** — An Bình Trấn (map 0) |
| Đồ được cường hóa | Trang bị `type` 0–12 màu **Vàng trở lên**; Ấn (`type 39`) |
| Cấp tối đa | **+15** (hiển thị **8★**; `sao = plus / 2`) |
| Số đá mỗi lần | 1–10 viên cùng loại |
| Loại đá bắt buộc (đồ thường / Lục Bảo) | +0 → +4: đá cấp 1 trở lên · +5 → +9: đá cấp 2 trở lên · +10 → +14: **đá cấp 3** |
| Loại đá bắt buộc (Ấn) | +0 → +4: đá cấp 2 trở lên · +5 trở lên: **đá cấp 3** |
| Đá khóa | Nếu đá bị khóa → đồ sau cường hóa bị khóa |

### 2.2. Tỷ lệ thành công

```text
Tỷ lệ = Bảng[plus hiện tại][cấp đá] × số viên đá           (trần 100%)
      + Bùa may mắn (nếu có)
      + 10% tương đối nếu trả bằng lượng (xem ⚠️ bên dưới)
```

**Bảng tỷ lệ thật — trang bị thường (màu Vàng/Tím/Cam), mỗi viên đá** (`RealRateCuongHoa`, đơn vị %):

| Cấp hiện tại → lên | Đá cấp 1 | Đá cấp 2 | Đá cấp 3 |
| :---: | :---: | :---: | :---: |
| +0 → +1 | 50 | 100 | 100 |
| +1 → +2 | 25 | 100 | 100 |
| +2 → +3 | 12,5 | 50 | 100 |
| +3 → +4 | 8 | 30 | 100 |
| +4 → +5 | 5 | 15 | 65 |
| +5 → +6 | — | 8,5 | 35 |
| +6 → +7 | — | 6 | 22,5 |
| +7 → +8 | — | 4,5 | 16,5 |
| +8 → +9 | — | 3,5 | 12 |
| +9 → +10 | — | 1,5 | 4 |
| +10 → +11 | — | — | 0,4 |
| +11 → +12 | — | — | 0,3 |
| +12 → +13 | — | — | 0,2 |
| +13 → +14 | — | — | 0,15 |
| +14 → +15 | — | — | 0,1 |

> ⚠️ **Tỷ lệ hiển thị cho người chơi khác tỷ lệ thật.** Khi bỏ đồ vào, client được báo tỷ lệ theo bảng `RateCuongHoa`
> (cao hơn từ +9): +9 → 6%, +10 → 2%, +11 → 1%, +12 → 0,5%, +13 → 0,3%, +14 → 0,2% (mỗi viên đá cấp 3).
> Khi bấm cường hóa, server dùng bảng `RealRateCuongHoa` ở trên. Cần GD xác nhận đây là chủ ý hay lỗi.

**Bảng tỷ lệ — Ấn và trang bị Lục Bảo (màu xanh lá), mỗi viên đá** (`RateUpgradeAn`, %):

| Cấp | Đá 2 | Đá 3 | | Cấp | Đá 3 |
| :---: | :---: | :---: | :-: | :---: | :---: |
| +0 | 5 | 20 | | +8 | 1,2 |
| +1 | 4 | 16 | | +9 | 0,9 |
| +2 | 3 | 12 | | +10 | 0,7 |
| +3 | 1,5 | 6 | | +11 | 0,4 |
| +4 | 0,75 | 3 | | +12 | 0,3 |
| +5 | — | 2 | | +13 | 0,02 |
| +6 | — | 1,7 | | +14 | 0,01 |
| +7 | — | 1,5 | | | |

- Trang bị **Lục Bảo từ +10**: tỷ lệ **÷ 4** (tối thiểu 0,01%).

**Bùa may mắn:**

| Bùa | ID | Tác dụng |
| :--- | :---: | :--- |
| Bùa may mắn | 411 | Tỷ lệ × 1,2 |
| Bùa may mắn 10% | 452 | + giá trị dòng "+#% cường hóa" (thường +10%); với đồ Lục Bảo chỉ tính **một nửa** |

**Trả bằng lượng:** 5 lượng/lần, tỷ lệ tăng 10% tương đối.
> ⚠️ Code cộng 10% này **hai lần** (≈ +21%) cho đồ thường.

### 2.3. Chi phí xu (khi chọn trả bằng xu)

| Cấp hiện tại | Đồ thường / Lục Bảo | Ấn |
| :---: | ---: | ---: |
| +0 | 10.000 | 20.000 |
| +1 | 20.000 | 40.000 |
| +2 | 30.000 | 60.000 |
| +3 | 40.000 | 80.000 |
| +4 | 50.000 | 100.000 |
| +5 | 60.000 | 120.000 |
| +6 | 70.000 | 140.000 |
| +7 | 80.000 | 160.000 |
| +8 | 90.000 | 180.000 |
| +9 | 100.000 | 200.000 |
| +10 | 200.000 | ⚠️ 40.000 |
| +11 | 400.000 | 800.000 |
| +12 | 600.000 | 1.200.000 |
| +13 | 1.000.000 | ⚠️ 200.000 |
| +14 | 3.000.000 | 5.000.000 |

> ⚠️ Giá Ấn ở +10 và +13 thấp bất thường so với 2 bên (có thể là lỗi gõ thiếu số 0: 400.000 và 2.000.000).

### 2.4. Kết quả

```mermaid
flowchart TD
    A[Bấm cường hóa] --> B{random < tỷ lệ?}
    B -- Thành công --> C[plus + 1]
    C --> C1{plus = 10 và không phải Ấn?}
    C1 -- Có --> C2[Thêm 1 dòng 5 hit ngẫu nhiên]
    C --> C3{plus ≥ 4?} -- Có --> C4[Thông báo toàn server]
    B -- Thất bại --> D{Có Bùa bảo hộ?}
    D -- Có --> E[Giữ nguyên cấp]
    D -- Không --> F{plus < 5 hoặc plus chia hết cho 5?}
    F -- Có --> E
    F -- Không --> G[plus − 1]
```

| Quy tắc thất bại | Chi tiết |
| :--- | :--- |
| Mốc an toàn | Cấp **+0 → +4** và đúng các mốc **+5, +10** không bị tụt |
| Tụt cấp | Các cấp khác tụt **1 cấp** |
| Bùa bảo hộ (ID 410) | Giữ cấp. Với đồ **Lục Bảo** chỉ hiệu quả 20% (80% vẫn tụt) |
| Bùa bảo hộ Lục Bảo (ID 1077) | Giữ cấp cho đồ Lục Bảo; **không** dùng được cho đồ thường |

**Dòng 5 hit (thêm khi đạt +10):**

| Dòng | ID | Mô tả |
| :--- | :---: | :--- |
| Vô Song | 96 | Tăng sát thương sau 5 hit |
| Tuyệt Sát | 97 | Tăng chí mạng sau 5 hit |
| Bá Thể | 98 | Phản đòn khi chịu 5 hit |
| Truy Ảnh | 99 | Giảm kháng sau 5 hit |
| Thanh Phong | 100 | Tăng né tránh khi chịu 5 hit |

**Phần thưởng phụ mỗi lần cường hóa** (thành công hay thất bại): 5% nhận 1 nguyên liệu Phi phong ngẫu nhiên màu;
0,2% nhận Mảnh bí kíp 8x; vật phẩm sự kiện (Noel, World Cup, Ngưu Lang Chức Nữ) khi có sự kiện.

### 2.5. Chỉ số tăng theo cấp cường hóa

Không ghi đè giá trị gốc; khi tính chỉ số nhân vật, server cộng thêm:

```text
Giá trị thực = value + value × vlpluspc[plus + 1] / 10000        (nếu dòng có cột vlpluspc)
             = value + vlPlus[plus + 1]                          (nếu không có vlpluspc)
```

Ví dụ "St chí mạng" (ID 59), cột `vlpluspc = 0,0,1970,2167,…,7479`: ở +1 cộng thêm 19,7% giá trị gốc, ở +15 cộng 74,79%.
Bảng cho từng dòng xem cột `vlPlus` / `vlpluspc` trong sheet `NamOption` ([10](10-tu-dien-du-lieu.md#3-sheet-namoption)).

## 3. Hiệu ứng full set cường hóa

Đếm các món **đang mặc** (trừ Pet, Lồng đèn, Ấn, Phi phong) thỏa điều kiện cấp. Đồ **Lục Bảo ≥ +10** được tính như đạt mọi mức.

| Mức | Điều kiện | + STCB % | + EXP | + HP | Giảm ST chí mạng |
| :---: | :--- | :---: | :---: | :---: | :---: |
| 1 | 10 món ≥ **+10** (5★) | +100% | +10% | +1.000 | 3% |
| 2 | 10 món ≥ **+12** (6★) | +150% | +15% | +3.000 | 6% |
| 3 | 10 món ≥ **+13** (6,5★) | +200% | +20% | +5.000 | 10% |
| 4 | 10 món = **+15** (8★) | +300% | +35% | +8.000 | 15% |

Kích hoạt thêm:

| Hiệu ứng | Điều kiện |
| :--- | :--- |
| **Nộ** — x2 sát thương 60s, hồi 120s | ≥ 10 món +12 và có dòng "Nộ" |
| **Thiên ngoại lưu tinh** — ST xuyên giáp 10% HP max, phạm vi 20m | ≥ 10 món +13 và có dòng tương ứng |

> ⚠️ Hiệu ứng vòng sáng dưới chân (xanh/đỏ/tím/cam) nhắc tới trong text hướng dẫn **đang bị tắt** trong code
> (`doAddEffCuongHoa` thoát ngay ở dòng đầu).

## 4. Chuyển hóa (chuyển sao)

Chuyển cấp cường hóa từ món A (nguyên liệu) sang món B cùng loại. NPC Lực Uy, An Bình Trấn.

| Hạng mục | Quy định |
| :--- | :--- |
| Món nhận (B) | Cấp hiện tại **+4 đến +10**, không có thời hạn |
| Món nguyên liệu (A) | **≥ +10**, cùng `type` với B, cấp cao hơn B |
| Chi phí | **Số lượng = cấp của A** (vd A +12 → 12 lượng) |
| Kết quả | B nhận `cấp A − số cấp tụt` (không thấp hơn cấp cũ của B). A về **+0**. Dòng 5 hit của A chuyển sang B nếu B ≥ +10 |

**Số cấp bị tụt:**

| Dùng đá | Không tụt | Tụt 1 | Tụt 2 |
| :--- | :---: | :---: | :---: |
| Không dùng đá | 15% | 17% | 68% |
| Đá chuyển hóa cấp 1 (ID 720) | 30% | 14% | 56% |
| Đá chuyển hóa cấp 2 (ID 721) | 40% | 60% | 0% |
| Đá chuyển hóa cấp 3 (ID 722) | **100%** | 0% | 0% |

## 5. Ấn

| Hạng mục | Quy định |
| :--- | :--- |
| Loại | Thanh Long Ấn, Bạch Hổ Ấn, Chu Tước Ấn, Huyền Vũ Ấn |
| Tạo Ấn | Cần **6 loại mảnh** của cùng 1 Ấn, mỗi loại số lượng theo màu Ấn muốn tạo |
| Số mảnh mỗi loại | Trắng **5** · Xanh **7** · Vàng **9** · Tím **12** · Cam **15** |
| Nguồn mảnh | Quái (0,1%, xem [05](05-vat-pham-va-trang-bi.md#52-các-món-có-thể-rơi-khi-đã-qua-bước-51)), hoạt động; mảnh số 5 và 6 mua tại NPC |
| Thăng cấp mảnh | 5 mảnh cùng màu → 1 mảnh màu cao hơn. Tỷ lệ **20% × số mảnh** (cần tối thiểu 2), phí **100.000 xu** |
| Cường hóa Ấn | Theo bảng `RateUpgradeAn` và giá xu Ấn ở mục 2 |
| Chỉ số | Ấn **không xét cấp nhân vật** khi cộng chỉ số |

## 6. Phi phong

| Hạng mục | Quy định |
| :--- | :--- |
| Nơi may | Hắc PP — Hồng Tố Tố (Vô Cực Đạo) · Lam PP — Tô Miên (Thủy Liên Viện) · Hoàng PP — Giác Viễn (Trúc Lâm Tự) · Hỏa PP — Thạch Dung Chỉ (Hỏa Long Bang) · Lục PP — Ma Chu Ngọc (Ma Chu Cốc) |
| Chi phí may | **1.000.000 xu** + 5 nguyên liệu ngũ sắc |
| Nâng cấp | Tối đa **+32 (16★)**, dùng nguyên liệu cùng màu; phí **(plus + 1) × 1.000.000 xu**; có thời gian chờ nâng cấp |
| Hệ số màu | Theo `HE_SO_MAU_PP` (Tím 30%, Cam 60%) |
| Cải tạo | Thường / Đặc biệt — đổi dòng chỉ số; dòng ẩn mở dần (`sloption`) |
| Độ bền | 0–100; **≤ 30 thì Phi phong không còn cộng chỉ số**. Sửa tại NPC |

## 7. Pet (thú nuôi chiến đấu)

| Hạng mục | Quy định |
| :--- | :--- |
| Chỉ số cộng thêm theo cấp pet | `value × cấp_pet × hệ_số_màu / 10000`, hệ số màu: Trắng 50 · Xanh 100 · Vàng 150 · Tím 350 · Cam 500 |
| Cường hóa pet | Tối đa +15; cộng thêm `(chỉ_số_cộng + value) × valueCuongHoaPet[plus+1] / 10000` |
| Phí cường hóa pet (xu) | 100k, 200k, 300k, 500k, 700k, 900k, 1,2tr, 1,5tr, 1,8tr, 2,1tr, 2,5tr, 2,8tr, 3,1tr, 3,5tr, 5tr (theo cấp +0 → +14) |
| Kỹ năng pet | Học bằng Sách kỹ năng Pet (`type 27`); cho các hiệu ứng như Phá giáp (−30% kháng), Bảo hộ (giảm ST), Giảm ST linh động… |
| Thức ăn | Thức ăn sơ/trung/cao cấp (`type 35`) |

## 8. Thú cưỡi

| Hạng mục | Quy định |
| :--- | :--- |
| Chỉ số | Bộ dòng riêng của thú (`allOptionThu`), gồm **Sát lực hệ**, tỷ lệ gây choáng / trọng thương, may mắn |
| Sát lực | Khi ra đòn và hết hồi chiêu: gây thêm `Sát lực% × HP hiện tại của mục tiêu`, trừ theo kháng hệ tương ứng |
| Hồi chiêu sát lực theo cấp tinh luyện | < 4: 10s · 4–6: 9s · 7–9: 8s · 10–12: 6s · ≥ 13: **4s** |
| Hợp phái | Sát lực hệ được **+25%** nếu phái người cưỡi *sinh* ra hệ đó, **−25%** nếu phái *khắc* hệ đó (vd Sát lực Hỏa: Ma Chu +25%, Thủy Liên −25%) |

## 9. Trang bị Lục Bảo (đồ Set xanh lá)

| Bước | Quy định |
| :--- | :--- |
| Ghép mảnh | Mảnh Lục Bảo (`type 25`) + Bí phổ (`type 46`) → mảnh/trang bị Lục Bảo |
| Ghép trang bị | Dùng Huyền tinh (`type 28`) |
| Tinh luyện | Phí **1.000.000 xu**, cần đá Huyền tinh cấp ≥ cấp tinh luyện hiện tại, 1 món nguyên liệu tinh luyện **≥ +(10 + cấp tinh luyện)** và 1 món Lục Bảo nguyên liệu |
| Tỷ lệ tinh luyện | Lên cấp 2: 80% · cấp 3: 5% · cấp 4: 2% · cấp 5: 0,01% (+ bonus may mắn thú cưỡi ÷ cấp hiện tại) |
| Kích hoạt set | Mặc đủ bộ (Định Quốc, An Bang, Nguyệt Ảnh…) để mở các dòng `KICH_HOAT_*` |
| Cường hóa | Dùng bảng `RateUpgradeAn`; từ +10 tỷ lệ ÷ 4; cần Bùa bảo hộ Lục Bảo |

## 10. Pháp bảo

- Chỉ số cộng thêm theo cấp pháp bảo: `valuePlusPB[cấp + 1]` (nếu `valuePlusPB[0] = 1` thì tính theo % giá trị gốc).
- Vứt pháp bảo phải chờ **4.320 phút (3 ngày)**.
- Pháp bảo Thanh Long Đao: gây hiệu ứng giảm kháng và giảm % sát thương của đối phương.
