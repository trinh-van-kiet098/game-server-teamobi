# 09 — Kinh tế

## 1. Tiền tệ

| Mã | Tiền tệ | Nguồn chính | Dùng cho |
| :---: | :--- | :--- | :--- |
| 0 | **Xu** | Quái rơi, bán NPC, nhiệm vụ, vận tiêu, xổ số | Cường hóa, mua NPC, hồi sinh, Phi phong, chợ |
| 1 | **Lượng** | Nạp tiền | Cường hóa bằng lượng, chuyển hóa, lập bang, mua lượt, rời bang, shop lượng |
| 2 | **Hoạt lực** | Hoạt động hằng ngày | Đổi thưởng |
| 3 | **Lượng khóa** | Quà, sự kiện | Như lượng nhưng không giao dịch được (vd bảo hiểm vận tiêu) |
| 4 | **Điểm Giáng sinh** | Sự kiện Noel | Đổi quà sự kiện |

Các loại điểm khác: điểm hoạt động (mở vận tiêu), điểm chiến trường, điểm lôi đài, điểm cống hiến bang, điểm PK.

## 2. Nguồn xu (faucet)

| Nguồn | Quy định |
| :--- | :--- |
| Quái thường rơi xu | 1% (0,1% với một số quái), số lượng tối đa `cấp × 50` ([05](05-vat-pham-va-trang-bi.md#5-rơi-đồ-từ-quái-thường)) |
| Bán đồ cho NPC | Cột `priceSell` của `ItemTemplate` |
| Lãnh thổ bang | Bang chiếm khu thu 5% xu rơi; map 6x +10/20% xu rơi |
| Vận tiêu, hoạt động | Theo phần thưởng hoạt động |

## 3. Điểm tiêu xu/lượng (sink)

| Sink | Chi phí |
| :--- | :--- |
| Hồi sinh tại chỗ | `cấp × 1.000` xu (Ngũ Hành Sơn / hang động 20.000; Tranh đoạt lãnh thổ 15.000; Đấu trường tự do miễn phí) |
| Cường hóa | 10.000 → 3.000.000 xu/lần, hoặc 5 lượng ([06](06-cuong-hoa-va-nang-cap.md#23-chi-phí-xu-khi-chọn-trả-bằng-xu)) |
| Chuyển hóa | Lượng = cấp món nguyên liệu |
| Phi phong | May 1.000.000 xu; nâng cấp `(plus + 1) × 1.000.000` xu |
| Pet | 100.000 → 5.000.000 xu/lần cường hóa |
| Lục Bảo | Tinh luyện 1.000.000 xu; ghép trang bị 10.000.000 xu |
| Thăng cấp mảnh Ấn | 100.000 xu |
| Lập bang | 500 lượng |
| Mua lượt | Cướp tiêu 2 lượng · Vượt ải 5 lượng |
| Thuế chợ, thuế xổ số | Mục 4, 5 |

## 4. Chợ / bán hàng cá nhân

| Hạng mục | Quy định |
| :--- | :--- |
| Điều kiện | Cấp **≥ 20**, đứng ở bản đồ chợ, có **Vé mở gian hàng** |
| Số món tối đa | **20** món/gian hàng |
| Thuế | **10%** trên giá bán |
| Phạm vi | Chỉ người trong cùng khu (Region) mới thấy gian hàng |
| Đồ khóa / không giao dịch | Không bán được (`cantrade = 0` hoặc `lock = 1`) |

## 5. Vòng xoay may mắn (xổ số)

| | Phòng cao | Phòng thấp |
| :--- | :--- | :--- |
| Mức đặt | 1.000.000 – 50.000.000 xu | 10.000 – 100.000 xu |
| Điều kiện | Còn lại ≥ 2.500.000 xu sau khi đặt; xu đang có < 1 tỷ | Xu đang có < 1 tỷ |
| Chu kỳ quay | 120 giây (khóa đặt 10 giây cuối hoặc khi hũ ≥ 500 triệu) | như phòng cao |
| Cách chọn người thắng | Ngẫu nhiên **theo tỷ trọng tiền đặt** (đặt nhiều → tỷ lệ cao) | như phòng cao |
| Thuế | `(số người − 1)%`, tối đa **10%** của hũ | như phòng cao |
| Điều kiện quay | ≥ 2 người tham gia | như phòng cao |

## 6. Vật phẩm theo loại tiền

- Cột `moneytype` của `ItemTemplate` xác định tiền dùng để mua món ở shop NPC (0 xu, 1 lượng, …), cột `price` là giá mua,
  `priceSell` là giá bán lại cho NPC (cột `pricesale` không được server đọc).
- Cột `cansell`, `cantrade`, `isdrop` quy định món có bán NPC / giao dịch / vứt được không.
