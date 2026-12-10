# 11 — Kiến trúc server (dành cho lập trình viên)

## 1. Tổng quan

- Java, mô hình **monolithic stateful**: toàn bộ người chơi online, bản đồ, quái, sự kiện nằm trong RAM của 1 tiến trình.
- MySQL qua JDBC (`data.Database`): đọc template khi khởi động; lưu nhân vật định kỳ và khi thoát.
- Mỗi kết nối TCP có 1 thread đọc (`io.Session`); mỗi Region có thread xử lý riêng; thêm các thread nền (xổ số, sự kiện, lưu log).

```text
[Client] ──TCP :19129──▶ TeamServer ──▶ io.Session (đọc khung + giải XOR)
                                              │
                                              ▼
                                     real.RealController
              ┌───────────────────────────────┼───────────────────────────────┐
              ▼                               ▼                               ▼
     Handler toàn cục                 Lệnh xử lý tại Map              Hàng đợi Region
     (src/real/cmd/*)                 (privateCmd)                    (addPlayerMessage)
              └───────────────────────────────┴───────────────────────────────┘
                                              ▼
                              Đóng gói Message ─▶ XOR ─▶ gửi Client
```

## 2. Cấu trúc thư mục

| Đường dẫn | Vai trò |
| :--- | :--- |
| `src/server/` | Điểm khởi động (`TeamServer`), nạp cấu hình, khởi động thread nền |
| `src/io/` | Socket (`Session`), `Message`, mã lệnh (`CMD`, `CMD_SERVER`) |
| `src/real/` | Logic game: `RealController`, `Map`, `Region`, `Char`, `Monster`, Boss, `Clan`, hoạt động |
| `src/real/cmd/` | Handler theo nhóm lệnh (`ClanHandler`, `AdminHandler`, …) |
| `src/data/` | `Database`, model `Item`, `ItemTemplate`, `ItemOption`, `NameOptionItem`, `Text` |
| `src/util/`, `src/logNQSH/` | Tiện ích, log vận hành |
| `data/`, `imgchar/` | Tài nguyên tĩnh (map, hình) |
| `lib/`, `lib_v3/` | Thư viện (JDBC driver…) |
| `server.ini`, `server1.ini` | Cấu hình cổng (`sv.port`, mặc định 19129), DB, thông số server |

## 3. Giao thức mạng

```text
┌───────────┬──────────────────┬────────────────┐
│ command   │ length           │ payload        │
│ 1 byte    │ 2 byte (uint16)  │ length byte    │
└───────────┴──────────────────┴────────────────┘
```

- **Bắt tay:** Client gửi `GET_KEY` → server trả khóa ngẫu nhiên (1 byte) qua `OtherHandle.sendKey()`. Mọi gói sau đó
  được XOR từng byte (cả `command`, `length`, `payload`) với bộ đếm đọc/ghi riêng. `GET_KEY` không XOR.
  XOR chỉ là xáo trộn, **không** thay thế mã hóa thật.
- **Giới hạn:** gói > **10.000 byte** bị từ chối (`Session.readMessage`).

## 4. Thế giới: Map → Region

```text
RealController
 └── Map (mapId, kích thước, loại map)
      ├── Region 0 … N   (tối thiểu 6 khu/map, tối đa 20 người/khu)
```

- **Region** là đơn vị tương tác: khác Region thì không thấy nhau, không đánh nhau, không chung quái/đồ rơi/gian hàng.
- Chuyển map (`move2Map`): kiểm tra điều kiện → xóa khỏi Map/Region cũ → gán mới → gửi thông tin map và thực thể.
- Rời map / mất kết nối: bắt buộc xóa khỏi cả `Map.players` và `Region.players`.

### 4.1. Cây thực thể

```text
Actor (id, x, y, cat, level, map, region)
 ├── Item       (cat 3/4/6: trong túi, đang mặc, rơi đất)
 ├── NPC        (cat 2)
 └── LiveActor  (HP/MP, trạng thái, buff/debuff)
      ├── Char     (cat 0: người chơi)
      └── Monster  (cat 1: quái, Boss, tiêu xa, thủ vệ)
```

### 4.2. Định tuyến lệnh

| Nhánh | Điều kiện | Xử lý | Đồng bộ |
| :--- | :--- | :--- | :--- |
| Handler toàn cục | Có trong `commandHandler` (LOGIN, ADMIN_COMMAND, CHAR_INFO, CLAN…) | `ICommandHandler.process()` | Chạy ngay trên thread Session |
| Lệnh tại Map | Trong `privateCmd` (USE_ITEM, CHAT, SELL_ITEM, CHANGE_MAP, GET_ITEM, PLAYER_ATTACK_MONSTER…) | `map.processMessage()` | Thread Session; sửa danh sách chung dùng `synchronized` |
| Hàng đợi Region | Còn lại (và `BUY_ITEM_FROM_NPC`) | `Region.addPlayerMessage()` | Thread Region xử lý tuần tự |

### 4.3. Phạm vi gửi tin

| Hàm | Gửi cho |
| :--- | :--- |
| `sendMessage` | Chỉ bản thân |
| `sendInRegion` / `sendToNearPlayer` | Người chơi cùng Region (di chuyển, skill, hiệu ứng) |
| `sendToAll` / `sendCharInfo2AllMap` | Toàn bộ Map |
| `Map.sendAllCharServer` | Toàn server (thông báo cường hóa, xổ số…) |

Vòng `update()` của Map/Region: hồi HP/MP, đếm hạn đồ/buff (`timeHetHan`, `time2Upgrade`, `timeMoRuong`, X2 EXP),
AI quái/Boss, dọn đồ rơi quá hạn.

## 5. Tính chỉ số nhân vật — `Char.calculateAttrib()`

Server **không cộng/trừ dồn** khi thay đồ mà **tính lại toàn bộ** mỗi khi có thay đổi: đăng nhập, mặc/tháo đồ (kể cả
Pet, Ấn, Thú cưỡi), cường hóa/chuyển hóa, lên cấp, cộng/tẩy tiềm năng/kỹ năng, buff bắt đầu/hết hạn.

```text
1. Reset + tiềm năng nền ─▶ 2. Gom dòng trang bị ─▶ 3. Set / Ngũ hành / Pet / Ấn / Thú cưỡi ─▶ 4. Buff (hOptionsEff) ─▶ 5. Quy đổi & chặn trần
```

1. **Reset:** xóa `hOptions`; nạp 4 tiềm năng (Sức mạnh 24, Sinh khí 21, Linh khí 23, Thân pháp 22).
2. **Trang bị đang mặc:** bỏ qua đồ hết hạn và Phi phong `doben ≤ 30`. Mỗi dòng có `add2char = 1` được cộng
   `getRealValue(item)` (đã gồm cường hóa, màu…) vào `hOptions`. Nhân vật **chưa nhập môn** không được cộng chỉ số đồ.
3. **Đặc biệt:** kích hoạt Set (`KICH_HOAT_*`), ngũ hành sát lực theo phái, Pet, Thú cưỡi (`allOptionThu`), Ấn, danh hiệu,
   full set cường hóa.
4. **Buff:** kỹ năng bị động/hỗ trợ, kỹ năng bang, thức ăn, bùa (`hOptionsEff`).
5. **Quy đổi:** HP/MP/ST/Né/CX theo bảng ở [02 §4.3](02-nhan-vat-va-mon-phai.md#43-công-thức-hp--mp--né--chính-xác-cuối); tính
   lực chiến (bỏ qua các dòng điểm như `POINT_PK`, `DIEM_LOI_DAI`, `LUONG_KHOA`…); chặn `hp ≤ maxhp`, `mp ≤ maxmp`.

Sau đó gửi xuống client: `doSetInfoIdPart()` → `createMainCharInfoMessage` → `createCharWearingMessage` /
`createCharInventoryMessage` → `sendCharInfo2Near()`.

## 6. Lưu dữ liệu

- Vật phẩm lưu thành chuỗi (xem [10 §5](10-tu-dien-du-lieu.md#5-lưu-trữ-vật-phẩm-trong-db)).
- Nhân vật được đưa vào hàng đợi `Logdata.allCharsave` để lưu bất đồng bộ.
