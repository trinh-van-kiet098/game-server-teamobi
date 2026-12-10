# Tài liệu Hệ thống & Chỉ số — Ngũ Long Tranh Bá

> **Tài liệu Game Design:** Xem chi tiết các công thức tính toán và cân bằng tại [GAME_DESIGN_FORMULAS.md](GAME_DESIGN_FORMULAS.md).

> **Đối tượng sử dụng:** Lập trình viên mới tiếp nhận mã nguồn (Dev) và Game Design (GD) cần tra cứu luồng vận hành, công thức, cân bằng chỉ số và cấu hình vật phẩm/sự kiện.

## Mục lục
1. [Kiến trúc tổng thể & Giao thức mạng](#1-kiến-trúc-tổng-thể--giao-thức-mạng)
2. [Thế giới thực: Map, Region & Thực thể (Actor)](#2-thế-giới-thực-map-region--thực-thể-actor)
3. [Hệ thống Item & Chỉ số (4 lớp dữ liệu)](#3-hệ-thống-item--chỉ-số-4-lớp-dữ-liệu)
4. [Từ điển mã số (Data Dictionary)](#4-từ-điển-mã-số-data-dictionary)
5. [Cơ chế tạo vật phẩm & Random chỉ số](#5-cơ-chế-tạo-vật-phẩm--random-chỉ-số)
6. [Công thức tính chỉ số thực tế & Cường hóa](#6-công-thức-tính-chỉ-số-thực-tế--cường-hóa)
7. [Nghiệp vụ tính tổng thuộc tính nhân vật (calculateAttrib)](#7-nghiệp-vụ-tính-tổng-thuộc-tính-nhân-vật-calculateattrib)
8. [Quy ước lưu trữ chuỗi trong Database](#8-quy-ước-lưu-trữ-chuỗi-trong-database)

---

## 1. Kiến trúc tổng thể & Giao thức mạng

### 1.1. Tổng quan Game & Vòng chơi cốt lõi
**Ngũ Long Tranh Bá** là game MMORPG chiến đấu thời gian thực trên bản đồ chung. Sức mạnh nhân vật xoay quanh hệ thống chỉ số, kỹ năng, trang bị, vật phẩm, Ngũ Hành tương khắc và các hoạt động cộng đồng (tổ đội, bang hội, giao dịch, PvP, sự kiện).

1. **Đăng nhập:** Chọn hoặc tạo nhân vật.
2. **Vào thế giới:** Client nhận dữ liệu nhân vật, bản đồ và danh sách thực thể xung quanh (người chơi, quái, NPC).
3. **Chiến đấu & Nhiệm vụ:** Di chuyển, đánh quái/Boss, làm nhiệm vụ; server kiểm tra điều kiện, tính kết quả và đồng bộ trạng thái về Client.
4. **Phát triển nhân vật:** Tích lũy EXP, tiền tệ (Xu/Lượng) và trang bị để nâng cấp sức mạnh.
5. **Hoạt động nâng cao:** Phó bản (`MapPhoBan`), vượt ải/hang động, săn Boss, lôi đài, chiến trường/khu mỏ (`MapMineral`), vận tiêu, giao dịch và sự kiện định kỳ.
6. **Lưu trữ:** Dữ liệu nhân vật được đồng bộ định kỳ và khi đăng xuất xuống cơ sở dữ liệu MySQL.

### 1.2. Kiến trúc Server & Luồng xử lý yêu cầu
Server viết bằng Java theo mô hình tập trung (**Monolithic Stateful Server**):
- **Trạng thái trong RAM:** Toàn bộ nhân vật online, bản đồ, khu vực (`Region`), quái và sự kiện được giữ và cập nhật trực tiếp trong bộ nhớ tiến trình server.
- **Cơ sở dữ liệu:** Đọc/ghi tài khoản và nhân vật qua JDBC tại `data.Database`. Dữ liệu tĩnh (template, bản đồ) nạp khi khởi động.
- **Đa luồng:** Mỗi kết nối TCP chạy trên luồng riêng tại `io.Session`; các luồng bản đồ/khu vực và luồng nền xử lý vòng lặp cập nhật thế giới, AI quái và sự kiện định kỳ.

```text
[Client] ──(TCP :19129)──▶ [TeamServer] ──▶ [io.Session] (Đọc khung + Giải XOR)
                                                  │
                                                  ▼
                                        [real.RealController]
                                                  │
                   ┌──────────────────────────────┼──────────────────────────────┐
                   ▼                              ▼                              ▼
        [Command Handler]               [Tài nguyên / Dữ liệu]          [Ngữ cảnh Bản đồ / Nhân vật]
        (src/real/cmd/*)                (Template, Image, Info)         (Map, Region, Char)
                   │                              │                              │
                   └──────────────────────────────┴──────────────────────────────┘
                                                  │
                                                  ▼
                                 Đóng gói Message ──▶ Mã hóa XOR ──▶ Gửi về [Client]
```

### 1.3. Giao thức mạng & Khung `io.Message`

```text
┌─────────────┬──────────────────┬──────────────────────────────┐
│   command   │  payload length  │           payload            │
│   1 byte    │ 2 bytes (uint16) │         length bytes         │
└─────────────┴──────────────────┴──────────────────────────────┘
```

| Trường | Kích thước | Mô tả |
| :--- | :---: | :--- |
| `command` | 1 byte | Mã lệnh xác định nghiệp vụ (`io.CMD_SERVER`, `real.Client2ServerCommand`). |
| `length` | 2 byte | Độ dài payload (unsigned short, big-endian). |
| `payload` | `length` byte | Dữ liệu nhị phân đọc/ghi qua `DataInputStream` / `DataOutputStream`. |

- **Bắt tay XOR:** Client gửi `GET_KEY` → `data.OtherHandle.sendKey()` trả khóa ngẫu nhiên (hiện dài **1 byte**, không mã hóa) và bật `Session.setKey()`. Các gói sau được XOR lần lượt từng byte (`command`, `length`, `payload`) bằng bộ đếm đọc/ghi độc lập. Riêng `GET_KEY` không XOR. Cơ chế này chỉ xáo trộn byte cơ bản, không thay thế TLS.
- **Giới hạn gói tin:** `Session.readMessage()` đọc cố định 2 byte độ dài và từ chối mọi gói vượt quá **10.000 byte** (nhánh `CMD_FULL_SIZE` 4 byte không được hỗ trợ hai chiều).

### 1.4. Cấu trúc thư mục

| Đường dẫn | Vai trò chính |
| :--- | :--- |
| `src/server/` | Điểm khởi động (`TeamServer` / `TrainingServer`), nạp cấu hình, quản lý controller & service. |
| `src/io/` | Quản lý socket (`Session`), đóng/mở `Message`, hàng đợi đăng nhập, mã lệnh nền tảng. |
| `src/real/` | Logic thế giới game: `RealController`, `Map`, `Region`, `Char`, quái, Boss, bang hội, sự kiện. |
| `src/real/cmd/` | Handler xử lý mã lệnh từ Client theo từng nhóm chức năng. |
| `src/data/` | Kết nối DB (`Database`), model/template (`Item`, `ItemTemplate`, `ItemOption`, `NameOptionItem`) và nạp dữ liệu tĩnh. |
| `src/util/`, `src/logNQSH/` | Tiện ích dùng chung và ghi log vận hành. |
| `data/`, `imgchar/` | Tài nguyên tĩnh ngoài mã Java (map, hình ảnh nhân vật/vật phẩm). |
| `lib/`, `lib_v3/` | Thư viện Java phụ thuộc (JDBC driver...). |
| `server.ini`, `server1.ini` | Cấu hình cổng (`sv.port`, mặc định `19129`), thông số server và DB. |

---

## 2. Thế giới thực: Map, Region & Thực thể (Actor)

### 2.1. Cây kế thừa thực thể (`Actor` Hierarchy)
Mọi đối tượng có mặt trên bản đồ hoặc trong hành trang đều kế thừa từ lớp gốc `Actor` và phân biệt bằng mã danh mục `cat`:

```text
Actor (id, x, y, z, cat, level, map, region...)
 ├── Item         (CAT_ITEM / CAT_POTION / CAT_MATERIAL: đồ trong túi, đang mặc hoặc rơi trên đất)
 ├── NPC          (CAT_NPC: NPC đứng cố định trên map, mở menu/shop/nhiệm vụ)
 └── LiveActor    (Thực thể sống: có HP/MP, trạng thái chiến đấu, hiệu ứng buff/debuff)
      ├── Char    (CAT_PLAYER: người chơi online, quản lý túi đồ, kỹ năng, tổ đội, bang hội)
      └── Monster (Quái thường, Boss sự kiện, Boss nhiệm vụ, Tiêu xa vận tiêu, Thủ vệ Long Trụ)
```

### 2.2. Cấu trúc phân cấp `Map` → `Region`
Thế giới game không dồn tất cả người chơi của một bản đồ vào chung một không gian mà tách thành 2 tầng để giảm tải băng thông và tránh nghẽn điểm đánh quái:

```text
RealController (boards: List)
 └── Map (mapId, name, width, height, maxPlayer, loại map: Làng / Luyện công / Phó bản / Chiến trường...)
      ├── Region 0 (players, monsters, dropItems, hàng đợi message)
      ├── Region 1 (tối đa MAX_PLAYER_IN_REGION = 20 người/khu)
      ├── ...
      └── Region N (khởi tạo tối thiểu MIN_REGION = 6 khu/map)
```

- **`Map` (Bản đồ):** Quản lý cấu trúc tĩnh (kích thước, cổng chuyển map, phân loại ngữ cảnh như `isMapLang()`, `isMapPhoBan()`, `isMapMineral()`, `isMapBanhang()`, `isMapLoiDai()`, `isMapTu()`), danh sách tổng người chơi trong map và tập hợp `ALL_REGION`.
- **`Region` (Khu / Kênh):** Là đơn vị **tương tác thực chiến**. Hai người chơi đứng cùng `Map` nhưng khác `Region` sẽ không thấy nhau, không đánh nhau, không mua gian hàng của nhau và không chung bãi quái/đồ rơi.
- **Vòng đời ra/vào Map & Region:**
   - Khi đăng nhập hoặc chuyển bản đồ (`move2Map`), server kiểm tra điều kiện (sức chứa, trạng thái PK/vận tiêu/phó bản), xóa nhân vật khỏi `Region` và `Map` cũ, gán `map` + `region` mới, đặt tọa độ `(x, y)` rồi gửi gói thông tin bản đồ và các thực thể đang có trong `Region` mới xuống Client.
   - Khi rời map (`Map.leave`) hoặc mất kết nối, bắt buộc xóa nhân vật khỏi cả `Map.players` lẫn `Region.players` để luồng cập nhật `Region` không tiếp tục xử lý nhân vật đã thoát.

### 2.3. Vòng lặp `Map` / `Region`
Mỗi `Session` chạy trên 1 thread đọc socket độc lập. Khi `RealController.handleMessage()` nhận gói tin của người chơi đã đăng nhập, nó định tuyến theo 3 nhánh:

| Nhánh định tuyến | Điều kiện | Nơi xử lý | Lưu ý đồng bộ (Concurrency) |
| :--- | :--- | :--- | :--- |
| **Handler toàn cục** | Có trong `commandHandler` (`LOGIN`, `ADMIN_COMMAND`, `CHAR_INFO`, `NPC_INFO`, `CLAN`...) | Chạy trực tiếp `ICommandHandler.process()` | Xử lý ngay trên thread `Session`. |
| **Lệnh xử lý tại Map** | Thuộc bảng `privateCmd` (`USE_ITEM`, `CHAT`, `SELL_ITEM`, `CHANGE_MAP`, `GET_ITEM`, `PLAYER_ATTACK_MONSTER`...) | Gọi `player.map.processMessage(player, msg)` (riêng `BUY_ITEM_FROM_NPC` đẩy vào hàng đợi `Region`) | Chạy trên thread `Session`; các thao tác sửa danh sách chung trong `Map` dùng khóa `synchronized`. |
| **Lệnh theo hàng đợi Khu** | Các lệnh còn lại hoặc di chuyển/tương tác khu vực | Đẩy vào `ALL_REGION.get(idRegion).addPlayerMessage()` | Thread của `Region` lấy ra xử lý tuần tự, hạn chế xung đột dữ liệu giữa nhiều người chơi cùng lúc. |

### 2.4. Phạm vi phát tin (Broadcast) & Vòng lặp cập nhật
- **Gửi đơn (`sendMessage`):** Chỉ gửi cho chính nhân vật (cập nhật túi đồ, thông báo lỗi, mở shop NPC, popup xác nhận).
- **Gửi trong khu (`sendInRegion` / `sendToNearPlayer`):** Phát cho các người chơi xung quanh cùng `Region` (di chuyển `MOVE`/`STOP_MOVE`, dùng skill, hồi HP/MP, hiệu ứng động, thay đổi ngoại hình/trang bị).
- **Gửi toàn Map (`sendToAll` / `sendCharInfo2AllMap`):** Phát cho toàn bộ người chơi đang có mặt trong `Map` (sự kiện map, thông báo thay đổi trạng thái lớn).
- **Vòng lặp `update()` / `subUpdate()`:** Chạy định kỳ để hồi phục HP/MP, đếm ngược thời gian hết hạn của đồ/buff (`timeHetHan`, `time2Upgrade`, `timeMoRuong`, thức ăn, X2 EXP), AI quái/Boss di chuyển tấn công và dọn vật phẩm rơi quá hạn trên đất.

---

## 3. Hệ thống Item & Chỉ số (4 lớp dữ liệu)

```text
[Dữ liệu tĩnh - Nạp khi khởi động]          [Dữ liệu động - Gắn với từng Char]
┌───────────────────────────┐               ┌───────────────────────────────┐
│ data.NameOptionItem       │◀──(tra cứu)───│ data.ItemOption               │
│ (ALL_NAME_OPTION_ITEM)    │               │ - idNameOption                │
│ - Định nghĩa 355 loại chỉ │               │ - value, value2, value3       │
│   số, dải Min/Max, % cộng │               │ - getRealValue(Item)          │
└───────────────────────────┘               └───────────────▲───────────────┘
                                                            │ (1 - N: allOptionItem)
┌───────────────────────────┐               ┌───────────────┴───────────────┐
│ data.ItemTemplate         │◀──(tham chiếu)│ data.Item (extends Actor)     │
│ (Map.All_ITEM_TEMPLATE)   │               │ - idTemplate, colorName, plus │
│ - Tên, loại, cấp, icon,   │               │ - lock, quantity, doben       │
│   giá shop, option gốc    │               │ - timeHetHan, pet, thucuoi    │
└───────────────────────────┘               └───────────────────────────────┘
```

- **`NameOptionItem`:** Danh mục toàn bộ loại dòng chỉ số, kiểu hiển thị (`typeOption`), dải chỉ số theo mốc cấp (`valueMin[]`, `valueMax[]`) và mảng hệ số cộng khi cường hóa (`valuePlus[]`, `valuePlusItemPc[]`, `valuePlusPP[]`, `valuePlusPPPC[]`, `valuePlusPB[]`, `valueCuongHoaPet[]`).
- **`ItemTemplate`:** Khuôn mẫu tĩnh của vật phẩm (tên, mô tả, `cat`, `type`, `level`, `charClass`, `gender`, `priceShop`, `moneyType`, `idIcon`, `idPart`, `idpartLeg`, `arrayPart`, `options` mặc định).
- **`Item`:** Thực thể vật phẩm trong hành trang (`PLACE_INVENTORY`), đang mặc (`PLACE_WEARING`), rương (`PLACE_BAG`), gian hàng (`PLACE_SELL`), túi phụ (`PLACE_INVENTORY2/3`), rương PK (`PLACE_CHEST_PK`) hoặc rơi trên bản đồ. Kế thừa `Actor`.
- **`ItemOption`:** Một dòng thuộc tính thực tế trên `Item`, lưu trong `Hashtable<Short, ItemOption> allOptionItem`.

---

## 4. Từ điển mã số (Data Dictionary)

### 4.1. Màu phẩm chất (`colorName`) & Hệ số màu (`HE_SO_MAU`)

| Mã | Hằng số | Tên hiển thị | `HE_SO_MAU` (Thường) | `HE_SO_MAU_PP` (Phi Phong) | `HE_SO_MAU_AN` (Ấn) | Ghi chú |
| :---: | :--- | :--- | :---: | :---: | :---: | :--- |
| `0` | `COLOR_WHITE` | Trắng | `0%` | `0%` | `0%` | Đồ thường |
| `1` | `COLOR_BLUE` | Xanh dương | `5%` | `5%` | `5%` | Đồ hiếm |
| `2` | `COLOR_YELLOW` | Vàng | `10%` | `10%` | `10%` | Bắt đầu được cường hóa |
| `3` | `COLOR_VIOLET` | Tím | `20%` | `30%` | `20%` | Phẩm chất cao |
| `4` | `COLOR_ORANGE` | Cam | `30%` | `60%` | `30%` | Phẩm chất tối đa của đồ random |
| `5` | `COLOR_GREEN` | Xanh lá | `50%` | *(Không dùng)* | *(Không dùng)* | Đồ Set Lục Bảo / Pháp Bảo |

### 4.2. Phân loại trang bị thực tế (`ItemTemplate.type`)

> **Lưu ý quan trọng:** Các hằng số `TYPE_*` khai báo ở đầu `Item.java` có độ lệch nhỏ với thứ tự index thực tế trong bảng `OPTION_ITEM_GEN` và hàm `isWeapone()` (`type >= 4 && type <= 8`). Khi cấu hình DB cho trang bị, luôn dùng bảng thực tế dưới đây:

| `type` | Loại vật phẩm trong `OPTION_ITEM_GEN` | Phân nhóm logic |
| :---: | :--- | :--- |
| `0` | Áo | Trang bị phòng thủ (`isItemNhomTrangBi`) |
| `1` | Nón | Trang bị phòng thủ |
| `2` | Giày | Trang bị phòng thủ |
| `3` | Găng tay | Trang bị phòng thủ |
| `4` | Vũ khí: Đao (Hệ Kim — `HE_SO_DAM_BASIC = 1.25`) | Vũ khí (`isWeapone` & `isItemNhomDame`) |
| `5` | Vũ khí: Kiếm nhỏ (Hệ Thủy — `HE_SO_DAM_BASIC = 1.50`) | Vũ khí |
| `6` | Vũ khí: Bổng (Hệ Hỏa — `HE_SO_DAM_BASIC = 1.30`) | Vũ khí |
| `7` | Vũ khí: Kiếm lớn (Hệ Thổ — `HE_SO_DAM_BASIC = 1.00`) | Vũ khí |
| `8` | Vũ khí: Ám khí (Hệ Mộc — `HE_SO_DAM_BASIC = 0.60`) | Vũ khí |
| `9` | Nhẫn | Trang sức tấn công (`isItemNhomDame`) |
| `10` | Dây chuyền | Trang sức tấn công |
| `11` | Ngọc bội | Trang sức tấn công |
| `12` | Đai lưng | Trang bị phòng thủ (`isItemNhomTrangBi`) |
| `14` / `15` | Bình HP / Bình MP | Tiêu hao (`CAT_POTION`) |
| `16` / `18` / `19` | Vật phẩm nhiệm vụ / Đá cường hóa / Sách kỹ năng | Quest / Nguyên liệu / Skill |
| `24` / `26` / `39` | Rương quà / Pháp Bảo / Ấn | Vật phẩm & Trang bị đặc thù |
| `44` / `45` / `55` / `56` | Pet / Thời trang / Phi Phong / Thú cưỡi | Trang bị đặc thù |

### 4.3. Kiểu hiển thị (`NameOptionItem.typeOption`) & Ý nghĩa 3 trường `value`

| `typeOption` | Hàm kiểm tra | Ý nghĩa `value` / `value2` / `value3` | Ví dụ |
| :---: | :--- | :--- | :--- |
| `0` | `isPoint` | `value`: điểm phẳng (`value2 = 0`) | `SINH_LUC`: +200 HP |
| `1` | `isPerCent` | `value`: phần trăm (chia theo `Char.PC_DIV`, thường `100` = 1% hoặc `10000` = 100%) | `TY_LE_CHI_MANG`, `KHANG_HOA_PC` |
| `2` | `isTime` | `value`: thời gian (phút hoặc giây/ms tùy option) | `HET_HAN` (phút), `X2_BY_TIME` |
| `3` | `isPerCentAndSecond` | `value`: %, `value2`: thời gian (giây) | Hiệu ứng khống chế/đốt theo giây |
| `4` | `isPointAndSecond` | `value`: điểm, `value2`: thời gian (giây) | Hồi HP/MP theo giây |
| `5` | `isOptionMinMax` | `value`: Min, `value2`: Max | `SAT_THUONG_CO_BAN`: 97–195 |
| `6` | `isOptionSameType` | `value = valueMin[lv/10]`, `value2 = valueMax[lv/10]` (cố định theo cấp) | Dòng cố định theo mốc cấp |

- **Vai trò `value3`:** Mặc định là `0`. Dùng cho một số dòng đặc biệt cần lưu mốc thời gian gốc (như `DUOI_MA`, `CAM_DS` gán `value3 = 1440` phút) hoặc tham số thứ 3 của kỹ năng trong `HeroSkill`.

---

## 5. Cơ chế tạo vật phẩm & Random chỉ số

Hệ thống phân tách làm **2 luồng tạo Option**:
1. **Chỉ số cố định (`new Item(itemTemplate)`):** Copy trực tiếp `itemTemplate.options` từ DB vào `allOptionItem`, đặt `colorName = itemTemplate.color`. Không random. Dùng cho bình HP/MP, nguyên liệu, sách kỹ năng, vật phẩm nhiệm vụ.
2. **Trang bị random (`item.createOptionItem()`):** Gọi thêm sau constructor khi rớt quái/Boss/rương, thực hiện qua **3 bước** dưới đây.

> **Ví dụ xuyên suốt:** Giả sử server vừa rớt ra một cây **Đao Hệ Kim cấp 35** (`type = 4`, `level = 35`), phẩm chất **Cam (`colorName = 4`)**.

### Bước 1: Tạo sát thương cơ bản cho Vũ khí (`createOptionAtackBasic`)
Chỉ áp dụng cho vũ khí (`type` từ `4` đến `8`). Ngoài dòng sát thương cơ bản, trang bị (`isItemTrangBi()`) còn tự động được gắn thêm dòng `SO_LAN_MO_KHOA` random từ `2` đến `5`.

**Công thức (chia lấy phần nguyên như Java):**
```text
baseMin = (int) (DAM_VK[(level / 5) * 2]     * HE_SO_DAM_BASIC[type - 4])
baseMax = (int) (DAM_VK[(level / 5) * 2 + 1] * HE_SO_DAM_BASIC[type - 4])

value   = baseMin + (baseMin * HE_SO_MAU[colorName] / 100)
value2  = baseMax + (baseMax * HE_SO_MAU[colorName] / 100)
```

**Tính thực tế cho Đao Hệ Kim Lv35 (`type = 4`, `HE_SO_DAM_BASIC[0] = 1.25`):**
1. Tra bảng `DAM_VK` tại vị trí `(35 / 5) * 2 = 14`: được cặp số gốc **`[150, 300]`**.
2. Nhân hệ số vũ khí Kim (`1.25`):
   - `baseMin` = `(int)(150 × 1.25)` = **`187`**
   - `baseMax` = `(int)(300 × 1.25)` = **`375`**
3. Cộng thưởng theo màu phẩm chất (`HE_SO_MAU`):

| Màu phẩm chất | `HE_SO_MAU` | Sát thương cơ bản (`value – value2`) |
| :--- | :---: | :---: |
| Trắng (`0`) | `+0%` | `187 – 375` |
| Xanh (`1`) | `+5%` | `196 – 393` |
| Vàng (`2`) | `+10%` | `205 – 412` |
| Tím (`3`) | `+20%` | `224 – 450` |
| **Cam (`4`)** | **`+30%`** | **`243 – 487`** |

*(Lưu ý: Trang bị có `level < 10` sẽ dừng ngay sau Bước 1, không sinh thêm dòng phụ).*

### Bước 2: Bốc dòng thuộc tính (`Item.getOption`)
Sử dụng 3 mảng 3 chiều `[type][nhóm dòng][giá trị]` trong `Item.java`:
- `OPTION_ITEM_GEN[type][i]`: Danh sách ID Option ứng viên của nhóm `i`.
- `PC_OPTION_ITEM_NORMAL[type][i][colorName]`: Tỷ lệ % (`0`–`100`) xuất hiện **dòng thứ 1** của nhóm `i`.
- `PC_OPTION_ITEM_2[type][i][colorName]`: Tỷ lệ % (`0`–`100`) **nổ kép thêm dòng thứ 2** (tự loại trừ dòng đã trúng ở lượt 1 để không bị trùng).

**Bảng tỷ lệ thực tế khi bốc dòng cho Đao Hệ Kim (`type = 4`, so sánh Tím vs Cam):**

| Nhóm (`i`) | Các dòng ứng viên (`OPTION_ITEM_GEN[4][i]`) | Tỷ lệ dòng 1 (Tím / **Cam**) | Tỷ lệ nổ kép dòng 2 (Tím / **Cam**) | Ý nghĩa thực tế |
| :---: | :--- | :---: | :---: | :--- |
| `0` | `DANH_LAN`, `SAT_THUONG_CHI_MANG` | `50%` / **`80%`** | `0%` / `0%` | Đồ Cam vẫn có `20%` trượt nhóm này |
| `1` | `SAT_THUONG_VAT_LY` | `100%` / **`100%`** | `0%` / `0%` | Màu nào cũng chắc chắn có |
| `2` | `SAT_THUONG_VAT_LY_PC` | `50%` / **`80%`** | `0%` / `0%` | Đồ Cam có `20%` không ra `% vật lý` |
| `3` | `SUC_MANH`, `LINH_KHI` | `95%` / **`100%`** | `5%` / **`10%`** | Có `10%` ra cả Sức mạnh lẫn Linh khí |
| `4` | `SINH_LUC`, `NOI_LUC` | `95%` / **`100%`** | `5%` / **`10%`** | Có `10%` ra cả Sinh lực lẫn Nội lực |
| `5` | `ST_DANH_QUAI_BOSS_PC` và 5 loại quái khác | `50%` / **`80%`** | `0%` / `0%` | Chỉ ra tối đa 1 dòng sát thương quái |

> **Ví dụ cơ chế nổ kép trên Áo (`type = 0`, nhóm `0` — Kháng hệ):** Tỷ lệ dòng 1 là `100%` cho mọi màu; tỷ lệ dòng 2 là `0%` (Trắng/Xanh/Vàng), `10%` (Tím) và **`100%` (Cam)**. Vì vậy Áo Cam luôn chắc chắn có đúng **2 dòng Kháng khác nhau** (ví dụ Kháng Hỏa + Kháng Độc).

### Bước 3: Tính giá trị cho từng dòng (`NameOptionItem.genValue` & `Item.setItemOptionInfo`)
Quy trình tính con số cụ thể cho mỗi dòng đã bốc trúng ở Bước 2:
1. **Lấy mốc 10 cấp:** `index = (level / 10) - 1` để tra `[vlmin, vlmax]` từ mảng `valueMin[]` và `valueMax[]` của Option đó trong DB.
2. **Chia đôi theo cấp lẻ:**
   - Nếu `level % 10 < 5` (VD: Lv30–34): lấy **nửa dưới** `[vlmin, mid]`.
   - Nếu `level % 10 >= 5` (VD: Lv35–39): lấy **nửa trên** `[mid, vlmax]`.
3. **Thu hẹp khoảng quay theo màu (`delta = vlmax - vlmin`):**
   - Đẩy sàn: `rMin = oldMin + (delta * HE_SO_MAU[color] / 100)`.
   - Chặn trần (khi `color != COLOR_ORANGE`): `rMax = oldMin + (delta * HE_SO_MAU[color + 1] / 100)`. Riêng đồ Cam không chặn trần (`rMax = vlmax`).
   - Quay ngẫu nhiên số nguyên trong `[rMin, rMax]` (nếu gọi `createOptionItemMax` thì lấy thẳng `rMax`).
4. **Xử lý kiểu đặc biệt (nếu có):**
   - `isOptionMinMax` (`typeOption == 5`): tách số vừa quay thành `v1 = v - 10%` và `v2 = v + 10%`; sau đó kiểm tra nếu `v1 < valueMin[index]` thì ép bằng `valueMin[index]`, nếu `v2 < valueMax[index]` thì ép bằng `valueMax[index]`.
   - `isOptionSameType` (`typeOption == 6`): bỏ qua bước quay số, gán cứng `v1 = valueMin[level / 10]` và `v2 = valueMax[level / 10]`.
5. **Cộng thưởng hệ số màu lần cuối** (`Char.PC_UP = 100`, `Char.PC_DIV = 10000`, tức cộng thêm đúng `HE_SO_MAU[colorName]%`):
```text
value_cuoi = value + (value * (HE_SO_MAU[colorName] * Char.PC_UP) / Char.PC_DIV)
```

#### Ví dụ thực tế 1 — Option điểm phẳng (`SINH_LUC`, `typeOption = 0`)
Giả sử trong DB, dòng `SINH_LUC` tại mốc **Lv30–39 (`index = 2`)** có `valueMin[2] = 300`, `valueMax[2] = 500`.
- **Với đồ Lv30 (`30 % 10 < 5`):** lấy nửa dưới **`[300, 400]`** (`delta = 100`).
- **Với đồ Lv35 (`35 % 10 >= 5`):** lấy nửa trên **`[400, 500]`** (`delta = 100`).

Dải chỉ số thực tế cuối cùng của **Đao Lv35** qua từng màu (nửa trên `[400, 500]`):

| Màu phẩm chất | Khoảng quay `genValue` (`[rMin, rMax]`) | Thưởng màu cuối (`+HE_SO_MAU`) | Chỉ số HP thực tế nhận được |
| :--- | :---: | :---: | :---: |
| Trắng (`0`) | `[400, 405]` *(0% → 5%)* | `+0%` | **`400 – 405`** |
| Xanh (`1`) | `[405, 410]` *(5% → 10%)* | `+5%` | **`425 – 430`** |
| Vàng (`2`) | `[410, 420]` *(10% → 20%)* | `+10%` | **`451 – 462`** |
| Tím (`3`) | `[420, 430]` *(20% → 30%)* | `+20%` | **`504 – 516`** |
| **Cam (`4`)** | **`[430, 500]`** *(30% → 100%)* | **`+30%`** | **`559 – 650`** |

*(Nếu là đồ **Lv30** cùng mốc DB `[300, 500]`, dải cuối của Tím sẽ là `384 – 396`, còn Cam là `429 – 520` — thấp hơn rõ rệt so với Lv35 vì rơi vào nửa dưới `[300, 400]`.)*

#### Ví dụ thực tế 2 — Option dạng Min–Max (`SAT_THUONG_VAT_LY`, `typeOption = 5`)
Giả sử `SAT_THUONG_VAT_LY` tại mốc Lv30–39 (`index = 2`) có `valueMin[2] = 100`, `valueMax[2] = 200`, áp dụng cho **Đao Lv35 màu Cam**:
1. Nửa trên do Lv35: `[150, 200]` (`delta = 50`).
2. Khoảng quay màu Cam (`30% → 100%`): `[165, 200]`. Giả sử random ra **`180`**.
3. Tách ±10%: `v1 = 180 - 18 = 162`, `v2 = 180 + 18 = 198`.
4. Kiểm tra chặn sàn (`indexCheck = 2 > 0`):
   - `v1 = 162 >= 100` (giữ nguyên `162`).
   - `v2 = 198 < 200` → **bị ép lên bằng `valueMax[2] = 200`**.
5. Cộng thưởng màu Cam (`+30%`):
   - `v1 = 162 + (162 × 30 / 100)` = **`210`**
   - `v2 = 200 + (200 × 30 / 100)` = **`260`**
     → Kết quả hiển thị trên Đao: **Sát thương vật lý: `210 – 260`**.

---

## 6. Công thức tính chỉ số thực tế & Cường hóa

Khi tính tổng thuộc tính nhân vật, server không ghi đè `value` gốc mà gọi `ItemOption.getRealValue(Item)` (và `getRealvalue2(Item)`):

```text
RealValue = value + getValuePlus(plus, isPhiPhong, color, lvItem, isPet, item, value)
```

| Hệ thống | Nguồn bảng hệ số (`NameOptionItem`) | Công thức cộng thêm (`getValuePlus`) |
| :--- | :--- | :--- |
| **Trang bị thường (`plusold = 0`)** | `valuePlusItemPc[plus + 1]` (hoặc `valuePlus`) | `(vl * value) / Char.PC_DIV` |
| **Trang bị thường (`plusold = 1` hoặc dòng 5-hit)** | `valuePlus[plus + 1]` | Cộng điểm phẳng `vl`, nhân thêm `HE_SO_COLOR_PLUS_ITEM[color] + lvItem / 5` (nếu `heSoMauPlus > 0`). |
| **Phi Phong (tối đa `+32`)** | `valuePlusPPPC` / `valuePlusPP`, `HE_SO_PLUS_PP_BY_PROPERTY[phamChat]` | Cộng hệ số phẩm chất Phi Phong vào `value`, rồi nhân `vl / Char.PC_DIV`. |
| **Pháp Bảo** | `valuePlusPB[lvItem + 1]` | Nếu `valuePlusPB[0] == 1` thì `(value * vl) / Char.PC_DIV`, ngược lại cộng phẳng `vl`. |
| **Pet tấn công (tối đa `+15`)** | `pcup` theo màu (`50/100/150/350/500`), `valueCuongHoaPet[plus + 1]` | `vl = (value * lvItem * pcup) / Char.PC_DIV`, sau đó cộng thêm `((vl + value) * pcCuongHoaPet) / Char.PC_DIV`. |
| **Đồ Set Lục Bảo** | `ItemSet.DO_SET` & `OPTION_DO_SET` | Tạo cố định qua `Item.createOptionItemSet()`, nâng cấp qua `mysteryNumber`. |

---

## 7. Nghiệp vụ tính tổng thuộc tính nhân vật (`calculateAttrib`)

Hàm `Char.calculateAttrib(boolean isLogin)` là trung tâm quy đổi toàn bộ nguồn sức mạnh của nhân vật thành các chỉ số thực chiến cuối cùng (`maxhp`, `maxmp`, sát thương Min–Max, chính xác, né tránh, chí mạng, kháng 5 hệ, tốc chạy, lực chiến...).

### 7.1. Thời điểm kích hoạt
Server **không cộng/trừ dồn trực tiếp** mỗi khi thay đồ (để tránh sai số tích lũy), mà **tính lại toàn bộ từ đầu** mỗi khi có sự kiện làm thay đổi chỉ số:
- Đăng nhập vào game (`isLogin = true`).
- Tháo hoặc mặc trang bị, Pet, Lồng đèn, Ấn, Lệnh bài hộ vệ, Thú cưỡi (`doUseItemFromClient`).
- Cường hóa, chuyển hóa, nâng cấp trang bị hoặc kích hoạt/hủy dòng Đồ Set (`doDeactiveDoSet`).
- Lên cấp, cộng điểm tiềm năng, tẩy tiềm năng (`Tẩy Luyện Đan` → `resetTiemNang()`) hoặc tẩy kỹ năng (`Hồi Nguyên Đan` → `resetKyNang()`).
- Kích hoạt hoặc hết hạn buff kỹ năng, thức ăn, danh hiệu, kỹ năng bang hội.

### 7.2. Quy trình tổng hợp chỉ số 5 tầng

```text
[1. Reset & Chỉ số nền] ──▶ [2. Gom Option Trang bị] ──▶ [3. Kích hoạt Đặc biệt] ──▶ [4. Cộng Buff & Skill] ──▶ [5. Chốt chỉ số & Đồng bộ]
```

1. **Tầng 1 — Reset & Nạp nền từ Cấp độ + 4 Điểm Tiềm Năng:**
   - Xóa sạch bảng tổng hợp tạm `hOptions` về trạng thái trống.
   - Khởi tạo 4 chỉ số tiềm năng nền (khi tẩy điểm `resetTiemNang()`, mỗi chỉ số được đặt lại về `10 + level - 1`):
      - `SUC_MANH` (ID `24`): Tăng sát thương vật lý/tấn công.
      - `SINH_KHI` (ID `21`): Tăng Sinh lực (`maxhp`).
      - `LINH_KHI` (ID `23`): Tăng Nội lực (`maxmp`) / sát thương nội công.
      - `THAN_PHAP` (ID `22`): Tăng Chính xác (`CHINH_XAC`), Né tránh (`NE_TRANH`) và Tỷ lệ chí mạng.
2. **Tầng 2 — Duyệt toàn bộ trang bị đang mặc (`allItem[PLACE_WEARING]`):**
   - Bỏ qua các vật phẩm đã hết hạn sử dụng (`HET_HAN` về 0) hoặc Phi Phong hư hỏng (`doben <= 30`).
   - Với từng dòng `ItemOption` trên mỗi món đồ, kiểm tra cờ `NameOptionItem.canAdd2Char(id)` (`add2Char == 1`). Nếu hợp lệ, gọi `option.getRealValue(item)` (và `getRealvalue2(item)` nếu có 2 đầu số) rồi cộng dồn vào `Char.hOptions`.
   - Áp dụng khấu trừ tỷ lệ `item.getPcGiamTacDungOption(idOption)` (nếu được bật; hiện đang trả về `0`).
3. **Tầng 3 — Kích hoạt Bộ Set, Ngũ Hành, Pet, Ấn, Thú Cưỡi:**
   - Kiểm tra điều kiện mặc đủ món Set (Định Quốc, An Bang, Nguyệt Ảnh, Nhẫn Halloween) để kích hoạt các dòng `KICH_HOAT_*` và cộng thêm chỉ số ẩn.
   - Kiểm tra kích hoạt Ngũ Hành tương sinh/sát lực (`doCheckNguHanhSatLuc`) dựa trên `classID` của nhân vật:
      - `HE_KIM` → `SAT_THUONG_VAT_LY_PC`
      - `HE_HOA` → `HOA_SAT_PC`
      - `HE_THUY` → `THUY_SAT_PC`
      - `HE_MOC` → `DOC_SAT_PC`
      - `HE_THO` → `THO_SAT_PC`
   - Cộng chỉ số từ Pet đang gọi, Thú cưỡi (đọc từ `thucuoi.allOptionThu`), Ấn và Danh hiệu.
4. **Tầng 4 — Cộng Buff tạm thời & Kỹ năng bị động (`hOptionsEff`):**
   - Cộng thêm các dòng từ kỹ năng bị động/hỗ trợ của nhân vật, kỹ năng bang hội, hiệu ứng thức ăn và bùa buff đang còn hiệu lực.
5. **Tầng 5 — Quy đổi thành chỉ số chiến đấu cuối & Chặn trần:**
   - Tính `maxhp` (gồm điểm phẳng `SINH_LUC` + quy đổi từ `SINH_KHI` + cộng `%` từ `SINH_LUC_PC`), tương tự cho `maxmp`, tấn công, phòng thủ, kháng 5 hệ và lực chiến (bỏ qua các dòng không tính lực chiến qua `NameOptionItem.isOptionDoNotCalLucChien`: `DANH_LAN`, `POINT_PK`, `DIEM_LOI_DAI`, `DIEM_CHIEN_TRUONG`, `LUONG_KHOA`, `DIEM_HOAT_LUC`).
   - Chặn lại máu/mana hiện tại: nếu `hp > maxhp` thì đặt `hp = maxhp`; nếu `mp > maxmp` thì đặt `mp = maxmp`.

### 7.3. Đồng bộ xuống Client sau khi gọi `calculateAttrib`
Sau khi tính toán xong, luồng nghiệp vụ gọi tuần tự 4 hàm cập nhật:
1. `doSetInfoIdPart()` — Cập nhật lại ID hiển thị ngoại hình (vũ khí, áo, nón, phi phong, thú cưỡi).
2. `sendMessage(MessageCreator.createMainCharInfoMessage(this))` — Gửi bảng chỉ số mới về cho chính người chơi.
3. `sendMessage(MessageCreator.createCharWearingMessage(this))` và `createCharInventoryMessage(...)` — Đồng bộ ô đồ đang mặc và túi đồ.
4. `sendCharInfo2Near()` / `sendCharInfo2AllMap()` — Phát ngoại hình và chỉ số mới cho người chơi xung quanh cùng khu.

---

## 8. Quy ước lưu trữ chuỗi trong Database

Mỗi `Item` lưu dưới dạng 1 chuỗi duy nhất (`Item.getInfoSave()`):
```text
<infoBasic>|<optId1>,<v1>,<v2>,<v3>:<optId2>,<v1>,<v2>,<v3>...
```

Phần `<infoBasic>` gồm **24 trường** ngăn cách bởi dấu phẩy `,`:

| Index | Trường | Ý nghĩa | Index | Trường | Ý nghĩa |
| :---: | :--- | :--- | :---: | :--- | :--- |
| `0` | `idTemplate` | ID mẫu vật phẩm | `12` | `sloption` | Số dòng ẩn chưa mở (Phi Phong) |
| `1` | `colorName` | Màu phẩm chất (`0`–`5`) | `13` | `petInfo` | `thaoduoc:contrung:thit:pointEat` |
| `2` | `plus` | Cấp cường hóa | `14` | `nRandom` | Số lần cải tạo Phi Phong |
| `3` | `lock` | `0`: Không khóa, `1`: Khóa | `15` | `place_invent` | Túi chính (`0`) / Túi phụ (`1`, `2`) |
| `4` | `level` | Cấp độ yêu cầu | `16` | `timeVut` | Thời gian chờ vứt Pháp Bảo (ms) |
| `5` | `quantity` | Số lượng | `17` | `timeMoRuong` | Đếm ngược mở rương PK (ms) |
| `6` | `posRing` | Vị trí nhẫn (trái/phải) | `18` | `biPho` | Nguyên liệu bí phổ (`id:qty<...`) |
| `7` | `dateCreateItem` | Ngày tạo vật phẩm | `19` | `he` | Hệ Ngũ Hành (`0`–`4`) |
| `8` | `mysteryNumber` | Cấp tinh luyện Set / Thú cưỡi | `20` | `nglCaiTaoPP` | Danh sách ID nguyên liệu cải tạo PP |
| `9` | `doiop` | Cờ đã roll lại tiềm năng (`0`/`1`) | `21` | `doben` | Độ bền (`0`–`100`) |
| `10` | `timeHetHan` | Timestamp hết hạn (ms) | `22` | `thucuoi` | `vang:tim:chiSoAn` |
| `11` | `time2Upgrade` | Thời gian chờ nâng cấp PP (ms) | `23` | `idDanhHieu` | ID hiệu ứng danh hiệu |