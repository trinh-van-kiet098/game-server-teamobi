# 04 — Hệ thống chiến đấu

> Nguồn: `Char.attackDam()`, `Char.checkMiss()`, `Char.getKhang()`, `Map.doAttackPlayer()` / `doAttackMonster()`,
> `Monster.attackDam()`. Đơn vị % theo quy ước `10000 = 100%` (xem [README](README.md#31-đơn-vị-phần-trăm-trong-code)).

## 1. Tổng quan một đòn đánh

```mermaid
flowchart TD
    A[Người chơi ra chiêu] --> B{Hợp lệ?<br/>đủ MP, hết hồi chiêu,<br/>trong tầm, được phép đánh}
    B -- Không --> X[Bỏ qua]
    B -- Có --> C[Lấy STCB + ST hệ + ST kỹ năng]
    C --> D[Giảm trừ PvP nếu mục tiêu là người]
    D --> E[Trừ kháng hệ của mục tiêu<br/>có điều chỉnh Ngũ Hành]
    E --> F[Nhân/giảm theo Ngũ Hành, giảm sát thương %,<br/>trạng thái, bản đồ, loại quái...]
    F --> G{Trúng?<br/>Chính xác vs Né tránh}
    G -- Né --> M[ST = 0, hiện chữ NÉ]
    G -- Trúng --> H{Chí mạng?}
    H -- Có --> I[ST × 1 + ST chí mạng%]
    H -- Không --> J
    I --> J[Hiệu ứng 5 hit, phản đòn, sát lực thú cưỡi]
    J --> K[Trừ HP mục tiêu → chết? → rơi đồ / EXP / điểm PK]
```

## 2. Trúng & Né (`checkMiss`)

```text
1. Nếu random(10000) < "Bỏ qua né tránh mục tiêu %"  → chắc chắn trúng
2. CX = Chính xác người đánh   (bị "Hoảng mang" thì giảm theo % hiệu ứng)
3. NÉ = Né tránh mục tiêu
     · Nếu mục tiêu là người: người đánh khắc mục tiêu → NÉ −10%; mục tiêu khắc người đánh → NÉ +10%
4. Nếu CX ≥ NÉ → trúng
   Ngược lại: delta = min(NÉ − CX, 1000)
              tỷ lệ né = delta / 1500           (tối đa 1000/1500 ≈ 66,7%)
```

| NÉ − CX | Tỷ lệ né |
| :---: | :---: |
| ≤ 0 | 0% |
| 150 | 10% |
| 300 | 20% |
| 750 | 50% |
| ≥ 1000 | **66,7% (trần)** |

- Quái thường có Né = 0 → người chơi gần như luôn trúng quái.
- Khi **quái đánh người**: luôn có **10% trượt cố định**, thêm 20% nếu người chơi có hiệu ứng "Né TT".

## 3. Công thức sát thương người chơi

### 3.1. Bước 1 — Sát thương gốc (`getDame`)

```text
STCB  = random[ Min × (1 + "Sát thương cơ bản %"),  Max × (1 + "Sát thương cơ bản %") ]
ST hệ = random[ Min_hệ, Max_hệ ] + ST_kỹ_năng(cấp kỹ năng)
Nếu là đánh thường (skill 0):  ST hệ = 0
```

- `Min/Max` STCB: dòng "Sát thương cơ bản: #-#" (chủ yếu từ vũ khí).
- `Min_hệ/Max_hệ`: dòng ST hệ của phái (Kim sát / Hỏa sát / Thủy sát / Thổ sát / Độc sát), đã gồm phần từ Sức mạnh (xem [02](02-nhan-vat-va-mon-phai.md#43-công-thức-hp--mp--né--chính-xác-cuối)).

### 3.2. Bước 2 — Điều chỉnh trước kháng

| Thứ tự | Điều kiện | Tác động |
| :---: | :--- | :--- |
| 1 | Mục tiêu là **người chơi** (PvP) | **STCB × 70%**, **ST hệ × 60%** |
| 2 | Có bùa Pet | ST hệ + bonus bùa |
| 3 | Kỹ năng có dòng "bonus ST hệ" | ST hệ × (1 + bonus%) |
| 4 | Đang **Nộ** | STCB × 2, ST hệ × 2 |
| 5 | Người đánh phái **Hỏa** và mục tiêu đang **bỏng** | ST hệ × (1 + "Hỏa sát khi bỏng %") |

### 3.3. Bước 3 — Kháng hệ

**Kháng của mục tiêu** (`getKhang(hệ người đánh)`):

```text
Kháng = "Kháng tất cả %" + "Kháng <hệ người đánh> %"
      + 10% nếu bang mục tiêu đang chiếm map 8x
      + kháng từ chiến trường
      − giảm kháng do Pháp bảo Thanh Long Đao của đối phương
      − 15% nếu đang bị bỏng (chỉ với kháng Hỏa)
Kháng = min(Kháng, 75%)
Kháng = Kháng × (1 − 30% nếu bị Pet phá giáp − 30% nếu dính skill 8x Ma Chu)
```

| Hệ người đánh | Mục tiêu dùng dòng kháng |
| :--- | :--- |
| Kim (Trúc Lâm) | Kháng kim (ID 28) |
| Hỏa (Hỏa Long) | Kháng hỏa (ID 26) |
| Thủy (Thủy Liên) | Kháng thủy (ID 27) |
| Thổ (Vô Cực) | Kháng thổ (ID 30) |
| Mộc (Ma Chu) | Kháng mộc (ID 29) |

**Xuyên giáp:** nếu random(10000) ≤ "Xuyên giáp %" → kháng = 0 và giảm bớt hiệu quả khiên của mục tiêu.

**Điều chỉnh Ngũ Hành lên kháng** — xem bảng ở [mục 4](#4-ngũ-hành-tương-khắc).

**Trần cuối:**

```text
Nếu Kháng > 75%:  Kháng = Kháng + (Kháng − 75%) / 5      ⚠️ code làm TĂNG thêm, không phải giảm dần
Kháng = min(Kháng, 90%)                                  (trần cứng)
ST hệ sau kháng = ST hệ × (1 − Kháng),  tối thiểu 1
```

> **Lưu ý:** STCB **không bị kháng hệ giảm**. Hàm phòng thủ vật lý (`getPcPTVL`) hiện luôn trả về 0.
> Vì vậy trong PvP, STCB (vũ khí) là phần sát thương "xuyên" kháng — khi cân bằng cần chú ý tỷ lệ STCB/ST hệ.

### 3.4. Bước 4 — Sát thương sau kháng & các hệ số

```text
ST = STCB + ST hệ sau kháng
```

Áp dụng lần lượt (chỉ liệt kê các hệ số phổ biến, đầy đủ xem `Char.attackDam`):

| Nhóm | Điều kiện | Tác động lên ST |
| :--- | :--- | :--- |
| Trạng thái người đánh | Bị **Bí Ma** | ×2 (nhưng ST lên Boss = 0) |
| Chiến trường Chính – Tà | Đánh người | ST bị kẹp trong khoảng **5% – 20% HP tối đa** của mục tiêu |
| Chiến trường Chính – Tà | Hệ người đánh hợp/khắc với thuộc tính map | **+20% / −20%** |
| Thủy Liên – kỹ năng 7 (PvP) | MP mình > MP mục tiêu | + bonus% × (MP mình − MP mục tiêu) |
| **Ngũ Hành (PvP)** | Khắc / bị khắc | ±25% (xem mục 4) |
| Quái phó bản | Khắc / bị khắc / cùng hệ | +40% / −60% / −20% |
| Quái hang động tầng 1 | Khắc / bị khắc / khác | +40% / **0** / cố định **100** |
| Bang đang chiếm khu 7x | Đánh quái | +20% |
| **Giảm sát thương %** của mục tiêu | Tổng các nguồn, trần **85%** (khi khắc mục tiêu: hiệu quả giảm còn 75%) | × (1 − giảm%) |
| Pet giảm sát thương | | × (1 − giảm%) |
| Nhà Chính buff | Mục tiêu được buff: ÷2 · Người đánh được buff: ×2 | |
| **Triệt tiêu sát thương** của mục tiêu | Trừ thẳng số điểm (khi người chơi bị *quái* đánh thì chỉ còn 1/3 tác dụng) | − điểm |
| **Né** | Trượt | = 0 |
| Suy yếu / Bỏng (người đánh) | | ÷2 / ÷5 |

**Tăng sát thương % (`pcup`)** — cộng dồn rồi tính `damup = ST × pcup / 10000` (cộng thêm vào ST):

| Nguồn | Giá trị |
| :--- | :---: |
| Đang Đồ sát và có điểm PK | +5% (Đồ tể: +10%) |
| Dòng "Tăng #% sát thương" (+ bonus chiến trường) | theo dòng |
| Tóc đặc biệt + dòng "Tăng #% sát thương quái" khi đánh quái | theo dòng |
| Có bang và đánh quái | +5% |
| Khi đánh mục tiêu mình khắc (PvP) | tổng `pcup` × 85% |

**ST theo loại quái** — `ST × (1 + %)`: *St thực vật / động vật / quái người* + *St tinh anh* + *St thủ lĩnh*.

**Cuối cùng:**

```text
Kết quả = (ST + damup)
        × 3 nếu kích hoạt "Bạo kích %"
        − phần khiên băng của mục tiêu
        × (1 − % bảo hộ của Pet mục tiêu)
        − phần chuyển thành MP (mục tiêu có chuyển hóa HP→MP, giới hạn bởi MP hiện có)
        × 1,4 nếu mục tiêu đang Xuất huyết
        × (1 − 80% nếu người đánh bị Lôi phạt − 30% nếu bị Lão hóa)
```

### 3.5. Bước 5 — Sau khi tính ST (ở `Map.doAttackPlayer`)

```text
Nếu chí mạng (random(10000) < "Tl chí mạng %"):
    ST = ST × (1 + max(1, "St chí mạng %" − "Giảm st chí mạng %" của mục tiêu) / 10000)
ST += hiệu ứng 5 hit (Vô Song, Tuyệt Sát...) + hiệu ứng kỹ năng 5X
Phản đòn: nếu mục tiêu kích hoạt phản đòn → người đánh nhận lại ST × % phản đòn
ST += sát lực thú cưỡi (nếu hết hồi chiêu)
```

## 4. Ngũ Hành tương khắc

Chỉ áp dụng khi **cả hai là người chơi** (riêng quái phó bản/hang động có bảng riêng ở mục 3.4).

| Tình huống | Kháng mục tiêu | Sát thương cuối | Giảm ST% của mục tiêu | `pcup` của người đánh | Né của mục tiêu |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **A khắc B** (cùng cấp hoặc A cao hơn) | −25% | **+25%** | × 75% | × 85% | −10% |
| **A khắc B**, A thấp hơn B *d* cấp | −(25 − 5d)%, tối thiểu −10% | +(25 − 5d)%, tối thiểu +10% | × 75% | × 85% | −10% |
| **B khắc A** (cùng cấp hoặc B cao hơn) | +25% | **−25%** | — | — | +10% |
| **B khắc A**, B thấp hơn A *d* cấp | ⚠️ −(25 − 5d)% (code trừ thay vì cộng) | −(25 − 5d)%, tối thiểu −10% | — | — | +10% |
| Cùng hệ / không liên quan | — | — | — | — | — |

**Ví dụ:** Hỏa Long cấp 60 đánh Trúc Lâm cấp 60 (Hỏa khắc Kim), Trúc Lâm có 40% kháng hỏa:
kháng còn 30%, ST hệ × 0,6 (PvP) × 0,7 (sau kháng), cộng STCB × 0,7, rồi toàn bộ × 1,25.

## 5. Thuộc tính đặc biệt từ cường hóa

| Dòng | Kích hoạt | Hiệu ứng |
| :--- | :--- | :--- |
| **Nộ** (ID 132) | ≥ 10 món trang bị **+12 (6★)** (Lục Bảo ≥ +10) và có dòng Nộ | Theo tỷ lệ dòng: **×2 sát thương trong 60 giây**, hồi 120 giây |
| **Thiên ngoại lưu tinh** (ID 136) | ≥ 10 món **+13 (6,5★)** | Gây ST xuyên giáp 10% HP tối đa trong phạm vi 20m |
| **5 hit** (Vô Song / Tuyệt Sát / Bá Thể / Truy Ảnh / Thanh Phong) | Đồ đạt **+10 (5★)** nhận ngẫu nhiên 1 dòng | Tăng ST / chí mạng / phản đòn / giảm kháng / né sau 5 đòn |

## 6. Quái tấn công người chơi (`Monster.attackDam`)

```text
STCB_quái = 5 × lv_quái                (Boss: 20 × lv; nếu người chơi < lv 30 và là quái thường: 2 × lv)
ST hệ quái sau kháng (thường = 0 với quái thường)
ST = STCB_quái + ST hệ
ST × (1 + %tăng)  với %tăng = %loại quái (nhóm 30 / tinh anh 50 / thủ lĩnh 100)
                             + %chênh cấp:  quái cao hơn d cấp
                                  d = 1–2: d × 25% (người chơi ≥ lv 50: d × 100%)
                                  d ≥ 3  : d² × 25%
ST × (1 − %giảm)  với %giảm khi quái thấp hơn người ≥ 3 cấp: (d − 3) × 5% + 5%
Trừ: Triệt tiêu ST / 3, Giảm ST %, Pet giảm ST, Kháng ST quái %, bảo hộ, chuyển hóa MP
```

| Chênh cấp (quái − người) | ST quái thay đổi |
| :---: | :---: |
| +5 | +625% |
| +3 | +225% |
| +2 | +50% (người ≥ 50: +200%) |
| 0 | 0 |
| −3 | −5% |
| −10 | −40% |

**Chí mạng của quái:** chỉ xảy ra khi quái **cao cấp hơn** người chơi *d* cấp: tỷ lệ = 25 × *d* %, ST cộng thêm = ST/3 × *d*.

> Chỉ số `atk`, `def` trong sheet `MonsterTemplate` **không được dùng** để tính sát thương của quái thường.
> HP lấy từ cột `maxhp`, cấp từ cột `lv`.

## 7. Giới hạn sát thương lên một số mục tiêu

| Mục tiêu | Giới hạn mỗi đòn |
| :--- | :--- |
| Boss (thường) | ST = 0 nếu chênh cấp > 5 (người > lv 70 đánh Boss ≥ lv 75 được miễn) hoặc còn quái hộ vệ (minion) |
| Ngựa vận tiêu | 1% HP tối đa |
| Người hộ tống | 1% HP tối đa |
| Hộ vệ | 0,2% HP tối đa |
| Quái ở map tù | 10% HP tối đa |
| Trụ / Long Trụ (Tranh đoạt lãnh thổ) | Theo điểm công thành |
