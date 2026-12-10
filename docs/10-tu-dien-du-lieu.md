# 10 — Từ điển dữ liệu

Giải thích các cột trong file `tai-lieu-chi-so-Ngu-Long.xlsx` và quy ước mã số. Mỗi sheet tương ứng 1 bảng MySQL.

| Sheet | Bảng DB | Số dòng | Nội dung |
| :--- | :--- | :---: | :--- |
| `ItemTemplate` | `tob_item_template` | 1.182 | Mẫu vật phẩm |
| `NamOption` | `tob_name_attribute` | 361 | Định nghĩa dòng chỉ số |
| `MonsterTemplate` | `tob_monster_template` | 194 | Mẫu quái |
| `Npc` | — | 58 | Danh sách NPC và map đứng |

> Kỹ năng (`tob_skill_template`) và nhiệm vụ **chưa có trong file Excel**.

## 1. Quy ước chung

| Ký hiệu | Ý nghĩa |
| :--- | :--- |
| `PC_DIV = 10000` | Giá trị phần trăm lưu theo vạn: `10000 = 100%`, `100 = 1%` |
| Chuỗi `a,b,c,…` | Mảng giá trị; vị trí phụ thuộc cột (theo cấp cường hóa, theo mốc cấp 10, …) |
| `NULL` / `Znull` | Không có giá trị |
| `#` trong tên dòng | Chỗ thay bằng giá trị khi hiển thị |

### 1.1. Màu phẩm chất (`color`, `colorName`)

| Mã | Màu | `HE_SO_MAU` (đồ thường) | `HE_SO_MAU_PP` (Phi phong) | `HE_SO_MAU_AN` (Ấn) |
| :---: | :--- | :---: | :---: | :---: |
| 0 | Trắng | 0% | 0% | 0% |
| 1 | Xanh dương | 5% | 5% | 5% |
| 2 | Vàng | 10% | 10% | 10% |
| 3 | Tím | 20% | 30% | 20% |
| 4 | Cam | 30% | 60% | 30% |
| 5 | Xanh lá (Lục Bảo / Pháp bảo) | 50% | — | — |

### 1.2. Hệ ngũ hành (`he`)

| Mã | Hệ | Phái |
| :---: | :--- | :--- |
| 0 | Thủy | Thủy Liên Viện |
| 1 | Mộc (Độc) | Ma Chu Cốc |
| 2 | Hỏa | Hỏa Long Bang |
| 3 | Thổ | Vô Cực Đạo |
| 4 | Kim | Trúc Lâm Tự |
| 5 | Không hệ | — |

### 1.3. Phái (`clazz`, `classID`)

| Mã | Phái |
| :---: | :--- |
| 0 | Trúc Lâm Tự |
| 1 | Hỏa Long Bang |
| 2 | Thủy Liên Viện |
| 3 | Vô Cực Đạo |
| 4 | Ma Chu Cốc |
| 5 | Chưa nhập môn (đồ tân thủ) |
| −1 | Mọi phái |

## 2. Sheet `ItemTemplate`

| Cột | Ý nghĩa | Ghi chú |
| :--- | :--- | :--- |
| `id` | ID mẫu vật phẩm | Khóa chính |
| `name` / `nameE` | Tên tiếng Việt / Anh | Server chọn theo ngôn ngữ |
| `valueDefault` | Dòng chỉ số cố định của mẫu | Dạng `idOption,value,value2,…` |
| `nameOption` | Ghi chú | Server không đọc |
| `type` | Loại vật phẩm | Bảng ở [05 §2.2](05-vat-pham-va-trang-bi.md#22-loại-vật-phẩm-itemtemplatetype--theo-dữ-liệu-thực-tế-trong-excel) |
| `idpart` / `idpart_leg` / `arrayPart` | ID hình hiển thị trên nhân vật | Client dùng |
| `he` | Hệ ngũ hành của món | Mục 1.2 |
| `gender` | Giới tính: 0 nam, 1 nữ, 2 cả hai | |
| `level` | Cấp yêu cầu | |
| `durable` | Độ bền gốc | |
| `price` | Giá mua shop NPC | Theo `moneytype` |
| `clazz` | Phái được dùng | Mục 1.3 |
| `idicon` | Icon | Client |
| `texpire` | Thời hạn (thuê) | 0 = vĩnh viễn |
| `cat` | Danh mục | 3 vật phẩm/trang bị · 4 bình thuốc · 6 nguyên liệu |
| `decript` / `decriptE` | Mô tả | |
| `canuse` / `cantrade` / `cansell` | Dùng được / giao dịch được / bán NPC được (1/0) | |
| `moneytype` | Loại tiền mua: 0 xu, 1 lượng, 2 hoạt lực… | [09](09-kinh-te.md#1-tiền-tệ) |
| `priceSell` | Giá bán lại cho NPC | |
| `isdrop` | Có được rơi/vứt (1/0) | |
| `idEff` | Hiệu ứng hình ảnh | |
| `color` | Màu mặc định của mẫu | Mục 1.1 |
| `idItemUp` | ID món sau khi nâng cấp/ghép | −1 nếu không có |
| `pricesale` | Giá khuyến mãi | ⚠️ Server **không đọc** |
| `dxyppTL` … `dxyppMCC` | Độ lệch vị trí hiển thị Phi phong theo từng phái | Client |
| `idManhLucBao` | Danh sách mảnh để ghép đồ Lục Bảo | ⚠️ Dữ liệu trong Excel đã bị hỏng (mục 6) |

## 3. Sheet `NamOption`

> **ID dòng = thứ tự dòng sau khi sắp xếp theo `id`** (server dùng chỉ số đếm, không đọc cột `id`). Hiện ID liên tục
> 0 → 360 nên trùng nhau; nếu xóa/chèn dòng giữa bảng, mọi ID phía sau sẽ lệch → **không được bỏ trống ID**.

| Cột | Ý nghĩa | Ghi chú |
| :--- | :--- | :--- |
| `id` | ID dòng chỉ số | Xem lưu ý trên |
| `name` / `sname` | Tên đầy đủ / tên rút gọn | `#` = giá trị |
| `idcolor` | Màu chữ hiển thị | |
| `typeOption` | Kiểu giá trị | Mục 3.1 |
| `decript` | Mô tả | Server không đọc |
| `vlmin` / `vlmax` | Giá trị min/max khi random, **theo mốc cấp 10** (`[lv/10]`) | ⚠️ Nhiều ô bị Excel đổi sang số thực (mục 6) |
| `idnhom` | Nhóm dòng (dùng khi bốc dòng để không trùng nhóm) | |
| `lvmin` / `coloritem` / `heso` | Ghi chú thiết kế | Server không đọc |
| `vlPlus` | Giá trị cộng thêm theo cấp cường hóa (điểm phẳng). Phần tử `[plus+1]` | Phần tử đầu là cờ |
| `vlpluspc` | % cộng thêm theo cấp cường hóa (`/10000`). Ưu tiên hơn `vlPlus` | [06 §2.5](06-cuong-hoa-va-nang-cap.md#25-chỉ-số-tăng-theo-cấp-cường-hóa) |
| `vlPlusPP` / `vlpluspppc` | Như trên cho Phi phong (điểm / %) | |
| `hsPlusMau` | Có nhân hệ số màu hay không | |
| `hesoPlusPP` | Hệ số Phi phong | Ghi chú |
| `vlPlusPet` | Giá trị cộng theo cấp pet | `value × cấp × hệ số màu / 10000` |
| `vlPetCuongHoa` | % cộng theo cấp cường hóa pet | |
| `vlPlusPB` | Cộng theo cấp Pháp bảo | Phần tử đầu = 1 → tính theo % |
| `add2char` | 1 = cộng vào chỉ số nhân vật; 0 = chỉ là thông tin (hạn dùng, điểm…) | |
| `idactive` | ID dòng kích hoạt (đồ Set) | −1 nếu không có |

### 3.1. `typeOption`

| Mã | Kiểu | `value` / `value2` | Số dòng | Ví dụ |
| :---: | :--- | :--- | :---: | :--- |
| 0 | Điểm | `value` = điểm | 101 | Sinh lực +200 |
| 1 | Phần trăm | `value` = % (`/10000` hoặc `/100` tùy dòng) | 189 | Tỷ lệ chí mạng, Kháng hỏa % |
| 2 | Thời gian | `value` = phút / giây | 14 | Hạn sử dụng, X2 EXP |
| 3 | % + giây | `value` = %, `value2` = giây | 11 | Choáng x% trong y giây |
| 4 | Điểm + giây | `value` = điểm, `value2` = giây | 4 | Hồi HP mỗi giây |
| 5 | Min – Max | `value` = min, `value2` = max | 13 | Sát thương cơ bản 97–195 |
| 6 | Cố định theo cấp | `value = vlmin[lv/10]`, `value2 = vlmax[lv/10]` | 19 | Dòng cố định theo mốc cấp |
| 7 | Kỹ năng kích hoạt (nhiều tham số) | `value`, `value2`, `value3` = tỷ lệ xuất hiện, % ST, thời gian… | 10 | Hàn băng, Hỏa nguyên, Khiên năng lượng, Đồng môn tương trợ |

- `value3` mặc định 0; một số dòng dùng để lưu mốc thời gian gốc (vd `DUOI_MA`, `CAM_DS` = 1440 phút).

## 4. Sheet `MonsterTemplate`

| Cột | Ý nghĩa | Ghi chú |
| :--- | :--- | :--- |
| `id` / `name` / `nameE` | ID, tên | |
| `typeMove` | 0 đi bộ · 1 bay · 3 đứng yên · 4 không di chuyển/không bị đẩy | |
| `active` | 1 = chủ động tấn công | |
| `atk` / `def` | Công / thủ | ⚠️ **Không dùng** — sát thương quái tính theo cấp ([04 §6](04-he-thong-chien-dau.md#6-quái-tấn-công-người-chơi-monsterattackdam)) |
| `maxhp` | HP | ⚠️ HP thật = `maxhp − maxhp/3` (cấp < 30) hoặc `maxhp − maxhp/6` (cấp ≥ 30) |
| `idskill` | Kỹ năng của quái | |
| `idImg` / `ideff` / `idshadow` / `fattack` | Hình, hiệu ứng, bóng, khung đánh | Client |
| `xp` | EXP | ⚠️ **Không dùng** — EXP gốc cố định 1.000 ([03 §2.1](03-cap-do-va-kinh-nghiem.md#21-exp-gốc-mỗi-con-quái)) |
| `lv` | Cấp quái | Quyết định ST, EXP, đồ rơi |
| `typeMons` | 0 thực vật · 1 động vật · 2 người | Dùng ở khu mỏ và một số nhiệm vụ |
| `idTempChange` | Mẫu quái đổi hình | |
| `idItemGet` | Vật phẩm nhiệm vụ rơi ra | −1 nếu không có |

## 5. Lưu trữ vật phẩm trong DB

Mỗi vật phẩm lưu thành 1 chuỗi:

```text
<infoBasic>|<optId1>,<v1>,<v2>,<v3>:<optId2>,<v1>,<v2>,<v3>…
```

`<infoBasic>` gồm 24 trường cách nhau bởi dấu phẩy:

| # | Trường | Ý nghĩa | # | Trường | Ý nghĩa |
| :---: | :--- | :--- | :---: | :--- | :--- |
| 0 | `idTemplate` | ID mẫu | 12 | `sloption` | Số dòng ẩn chưa mở (Phi phong) |
| 1 | `colorName` | Màu (0–5) | 13 | `petInfo` | `thaoduoc:contrung:thit:pointEat` |
| 2 | `plus` | Cấp cường hóa | 14 | `nRandom` | Số lần cải tạo Phi phong |
| 3 | `lock` | 0 không khóa · 1 khóa | 15 | `place_invent` | Túi chính (0) / phụ (1, 2) |
| 4 | `level` | Cấp yêu cầu | 16 | `timeVut` | Thời gian chờ vứt Pháp bảo (ms) |
| 5 | `quantity` | Số lượng | 17 | `timeMoRuong` | Đếm ngược mở rương PK (ms) |
| 6 | `posRing` | Vị trí nhẫn trái/phải | 18 | `biPho` | Nguyên liệu bí phổ (`id:qty<…`) |
| 7 | `dateCreateItem` | Ngày tạo | 19 | `he` | Hệ ngũ hành |
| 8 | `mysteryNumber` | Cấp tinh luyện (Lục Bảo / Thú cưỡi) | 20 | `nglCaiTaoPP` | Nguyên liệu cải tạo Phi phong |
| 9 | `doiop` | Đã đổi dòng (0/1) | 21 | `doben` | Độ bền (0–100) |
| 10 | `timeHetHan` | Thời điểm hết hạn (ms) | 22 | `thucuoi` | `vang:tim:chiSoAn` |
| 11 | `time2Upgrade` | Thời gian chờ nâng cấp Phi phong (ms) | 23 | `idDanhHieu` | ID danh hiệu |

## 6. Lưu ý khi export Excel

File Excel hiện tại **có dữ liệu bị Excel tự đổi định dạng**, không dùng để nhập ngược vào DB được:

| Sheet | Cột | Số ô hỏng | Hiện tượng |
| :--- | :--- | :---: | :--- |
| `NamOption` | `vlmin` | 64 | Chuỗi `150,150,150,…` bị đọc thành số khổng lồ (vd `1.5001500150015e+39`) |
| `NamOption` | `vlmax` | 84 | Như trên |
| `ItemTemplate` | `idManhLucBao` | 115 | Chuỗi ID bị đổi thành số thực, mất độ chính xác |

**Cách export đúng:**

1. Export ra **CSV UTF-8** rồi mở bằng *Data → From Text/CSV*, chọn kiểu cột **Text** cho mọi cột chứa dấu phẩy; hoặc
2. Trong câu SQL export, bọc cột mảng bằng ký tự đánh dấu (vd `CONCAT('''', vlmin)`), hoặc
3. Định dạng cột thành **Text** *trước khi* dán dữ liệu.

Kiểm tra sau khi export: không ô nào trong `vlmin`, `vlmax`, `vlPlus`, `vlpluspc`, `idManhLucBao` có chữ `e+`.
