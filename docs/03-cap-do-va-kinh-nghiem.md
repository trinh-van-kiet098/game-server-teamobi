# 03 — Cấp độ & Kinh nghiệm

## 1. Bảng EXP

Bảng EXP tích lũy nằm ở `LevelDetail.expMain[]` (131 mốc). `expMain[lv − 1]` = tổng EXP cần để **đạt** cấp `lv`.

| Cấp | Tổng EXP để đạt cấp | EXP để lên cấp kế tiếp |
| :---: | ---: | ---: |
| 1 | 0 | 6.180 |
| 5 | 131.700 | 103.500 |
| 10 | 1.197.900 | 429.000 |
| 15 | 4.443.600 | 1.044.000 |
| 20 | 11.451.300 | 2.016.000 |
| 25 | 24.141.000 | 3.412.500 |
| 30 | 44.770.200 | 5.301.000 |
| 35 | 75.933.900 | 7.749.000 |
| 40 | 120.564.600 | 10.824.000 |
| 45 | 181.932.300 | 14.593.500 |
| 50 | 263.644.500 | 22.312.500 |
| 55 | 392.760.130 | 34.280.400 |
| 60 | 581.163.310 | 83.623.680 |
| 65 | 1.037.486.012 | 103.268.880 |
| 70 | 1.597.575.354 | 282.872.520 |
| 75 | 3.475.351.942 | 529.074.000 |
| 80 | 6.736.487.210 | 2.157.373.440 |
| 85 | 24.232.813.714 | 5.717.414.160 |
| 90 | 61.679.593.578 | 9.643.626.720 |
| 94 | 102.043.022.962 | 10.855.993.824 |

**Nhận xét cân bằng:** đường cong có 3 "bậc": ~×2,4 ở cấp 59→60, ~×3,1 ở 70→71 và ~×4 ở 79→80. Đây là các mốc
chặn người chơi tự nhiên (trùng với mốc mở hoạt động 6x, 7x, 8x).

## 2. EXP từ quái

### 2.1. EXP gốc mỗi con quái

Mọi quái thường có **EXP gốc = 1000** (`Monster.MAX_EXP`), **không** đọc từ cột `xp` của sheet `MonsterTemplate`.

| Loại quái (màu tên) | EXP gốc | HP | % ST cộng thêm |
| :--- | :---: | :---: | :---: |
| Thường | 1.000 | 100% | 0 |
| Nhóm (xanh dương) | 1.300 | 120% | +30% |
| Tinh anh (vàng) | 5.000 | 150% | +50% |
| Thủ lĩnh (xanh lá) | 10.000 | 200% | +100% |

> **HP thực tế của quái thấp hơn cột `maxhp` trong Excel:** khi nạp dữ liệu, server trừ **1/3** HP với quái cấp < 30
> và **1/6** HP với quái cấp ≥ 30 (`Database` – nạp `tob_monster_template`). Ví dụ `maxhp = 6000`, cấp 40 → HP thật 5.000.

Mỗi khu (Region) có tối đa **2** quái đặc biệt (tinh anh + thủ lĩnh) cùng lúc; khi quái hồi sinh có cơ hội biến thành
quái đặc biệt theo tỷ lệ **5 tinh anh : 1 thủ lĩnh**, hồi lại suất sau ~60 giây.

### 2.2. Chia EXP theo lượng máu gây ra

EXP của quái là một "quỹ": mỗi đòn đánh lấy phần EXP tương ứng % máu quái bị mất; đòn kết liễu lấy phần còn lại.

```text
deltaLv   = min( (lv_quái − lv_người) × 15 , 150 )        (đơn vị %, có thể âm)
EXP_đòn   = EXP_quỹ × %HP_bị_mất
EXP_nhận  = EXP_đòn × (1 + deltaLv / 100)
Nếu lv_người < 60:  EXP_nhận = EXP_nhận / 3
```

| Chênh lệch cấp (quái − người) | Hệ số EXP |
| :---: | :---: |
| +10 trở lên | ×2,5 (trần) |
| +5 | ×1,75 |
| 0 | ×1,0 |
| −3 | ×0,55 |
| −6 trở xuống | gần 0 (tối thiểu 1) |

Trường hợp đặc biệt: người chơi `lv ≥ 10` đánh quái `lv < 10` chỉ nhận **1 EXP**; ở map tù nhận 1 EXP.

### 2.3. Hệ số nhân EXP (`Char.expReceive`)

Sau khi có `EXP_nhận` ở trên (gọi là `exp`), tổng EXP cộng vào nhân vật là:

```text
Tổng = exp × x2exp × (6 nếu lv<10 | 3 nếu lv<20, chỉ khi giết quái)
     + exp × 2                    (đang có "X3 exp" từ quái)
     + bonus ngày server          (+50% ngày x1.5 | +100% ngày x2 | +200% ngày x3 — chỉ khi lv < Lvx3Exp, mặc định 0 = tắt;
                                   danh sách ngày đọc từ bảng tob_x2exp)
     + bonus vật phẩm thời gian   (+100% X2, +50% X50, +300% X3)
     + exp × "+#% Exp" / 10000    (dòng option)
     + exp × 20%                  (đang dùng headModel đặc biệt)
     + exp                        (đang có x2 server từ Lật hình)
     + exp × bonus full set       (10/15/20/35%, xem 06)
     + exp × 100%                 (nhân vật lv < 60 — hỗ trợ tân thủ)
```

> ⚠️ Danh hiệu chiến trường (Phó Tướng / Đại Tướng / Nguyên Soái: +10% / +15% / +20% EXP) được **tính ra nhưng không cộng** vào tổng.

### 2.4. EXP tổ đội

Khi một thành viên nhận EXP từ quái, mỗi thành viên khác **cùng map và cùng khu** nhận thêm:

```text
EXP_đồng_đội = EXP_người_đánh × (20% − chênh_lệch_cấp%)   (chỉ trừ khi đồng đội cấp cao hơn)
```

Ví dụ: đồng đội cao hơn 5 cấp nhận 15%; cao hơn ≥ 20 cấp không nhận.

## 3. Điểm kinh nghiệm bang

Mỗi lần giết quái, bang của người chơi nhận EXP bang:

```text
EXP_bang = 20 × (1 + min((lv_quái − lv_người) × 15, 150) / 100)   (tối thiểu 1)
```

## 4. Chết & phạt

| Tình huống | Hình phạt |
| :--- | :--- |
| Chết thường | Không mất EXP. Chờ hồi sinh tự động; mỗi lần chết bởi quái **+10 giây** chờ, bởi người **+60 giây** |
| Hồi sinh tại chỗ | Tốn `lv × 1.000` xu (Ngũ Hành Sơn/Hang động 20.000; Tranh đoạt lãnh thổ 15.000; Đấu trường tự do miễn phí) |
| Chết khi đang **Đồ tể** (`pk = 6`) | Mất **1% EXP của cấp hiện tại** (không bị rớt cấp); nếu bị người giết thì mất **1% xu**, người giết nhận một nửa số đó |

## 5. Giới hạn cấp

- `Map.limitLv = 95`: khi EXP đẩy nhân vật lên 95, server ghìm EXP về **cuối cấp 94** → **cấp tối đa thực tế là 94**.
- Admin không bị giới hạn.
- Cấp của trang bị rơi ra bị ghìm tối đa ở `Map.limitLvItem = 80` (đánh quái cấp cao hơn vẫn chỉ rơi đồ cấp 80).
