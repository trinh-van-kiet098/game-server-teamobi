# 08 — Bang hội

## 1. Thành lập & gia nhập

| Hạng mục | Quy định |
| :--- | :--- |
| Lập bang | NPC **Ngôn Hy** (Tuyết Sơn Trấn), cấp **≥ 40**, chưa có bang, **500 lượng** |
| Gia nhập | Cấp **≥ 40** |
| Giải tán tự động | Bang có **< 10 thành viên** sau **7 ngày** kể từ khi lập |

> ⚠️ Text thông báo `NOT_ALLOW_CREATE_CLAN` ghi "đạt cấp độ 50", nhưng code kiểm tra cấp 40 (`LEVEL_JOIN_CLAN = 40`).

## 2. Chức vụ

| Chức vụ | Số lượng | Phí rời bang | Chờ vào bang mới |
| :--- | :---: | :--- | :---: |
| Bang chủ | 1 | — | — |
| Phó bang | 2 | 50 lượng hoặc 5.000.000 xu | 3 giờ |
| Trưởng lão | 5 | 25 lượng hoặc 2.500.000 xu | 3 giờ |
| Thành viên | theo cấp bang | 10 lượng hoặc 1.000.000 xu | 3 giờ |

## 3. Cấp bang & sức chứa

- EXP bang nhận từ thành viên đánh quái: `20 × (1 + chênh lệch cấp)` mỗi lần (xem [03](03-cap-do-va-kinh-nghiem.md#3-điểm-kinh-nghiệm-bang)).
- Bảng EXP bang: `ClanLevelDetail.expMain` (cấp 1 → 80.000, cấp 10 → 13.200.000, cấp 50 → 1.666.000.000 …).
- Ở các **mốc 10, 20, … 90** EXP dừng ở 99,9% cho tới khi bang chủ **nâng cấp thủ công**:

| Mốc nâng cấp | Xu bang | Điểm cống hiến bang | Lượng bang | Thành viên tối đa sau nâng cấp |
| :---: | ---: | ---: | ---: | :---: |
| 9 → 10 | 2.000.000 | 2.000 | 200 | 25 |
| 19 → 20 | 4.000.000 | 3.000 | 350 | 30 |
| 29 → 30 | 6.000.000 | 4.000 | 500 | 35 |
| 39 → 40 | 8.000.000 | 5.000 | 750 | 40 |
| 49 → 50 | 10.000.000 | 6.000 | 1.000 | 45 |
| 59 → 60 | 12.000.000 | 7.000 | 1.300 | 50 |
| 69 → 70 | 15.000.000 | 8.000 | 1.600 | 55 |
| 79 → 80 | 18.000.000 | 9.000 | 1.900 | 60 |
| 89 → 90 | 21.000.000 | 10.000 | 2.200 | 65 |

Cấp 1–9: tối đa **20** thành viên.

> Mảng `Clan.moneyUpClan` (5.000×50 … 3.600.000×50) **không được dùng** ở đâu; bảng trên (`ClanLevelDetail.priceUpLevel`) mới là giá thật.

## 4. Lợi ích thành viên

| Lợi ích | Giá trị |
| :--- | :--- |
| Sát thương lên quái khi có bang | **+5%** |
| Chia EXP bang | Xem mục 3 |
| Kỹ năng bang | Mục 5 |
| Hoạt động bang | Hang động bang, Vận tiêu bang, Đấu trường bang, Giải cứu Thụ Thần, Tranh đoạt lãnh thổ ([07](07-pk-va-hoat-dong.md#2-lịch-hoạt-động-trong-tuần)) |

## 5. Kỹ năng bang

6 kỹ năng, mỗi kỹ năng 10 cấp. Học bằng sách kỹ năng bang (ID **836–841**), trả bằng điểm cống hiến và lượng của bang.

| Kỹ năng | Sách |
| :--- | :---: |
| Sức mạnh | 836 |
| Thân pháp | 837 |
| Sinh khí | 838 |
| Linh khí | 839 |
| Chính xác % | 840 |
| Né tránh % | 841 |

| Cấp | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Cống hiến | 1.000 | 2.000 | 3.500 | 5.000 | 6.500 | 8.000 | 10.000 | 13.000 | 16.000 | 20.000 |
| Lượng | 200 | 400 | 600 | 800 | 1.000 | 1.300 | 1.600 | 2.000 | 2.500 | 3.000 |

- Kích hoạt buff bang: hiệu lực **5 giờ**, hồi lại sau **10 giờ**.

## 6. Lãnh thổ

Tranh đoạt lãnh thổ T2, T4, T6 lúc 20h. Bang chiếm được khu vực nhận ưu đãi:

| Khu vực (map) | Ưu đãi cho bang chiếm |
| :--- | :--- |
| Tất cả | Thu **5% thuế** trên xu rơi từ quái trong khu (cộng vào xu bang) |
| 4x (map 30) · 5x (map 33) | Thuế |
| 6x (map 80) | +10% xu rơi (+20% nếu bang chiếm **≥ 3** khu) |
| 7x (map 99) | +20% sát thương lên quái |
| 8x (map 94) | +10% kháng |
