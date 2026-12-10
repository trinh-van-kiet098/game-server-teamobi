# Tài liệu Công thức & Thiết kế Game (Game Design Document)

## 1. Hệ thống Thuộc tính Nhân vật (Character Stats)
Nhân vật có 4 chỉ số tiềm năng cốt lõi, từ đó quy đổi ra các chỉ số chiến đấu:
- **Sức mạnh (STR):** Tăng Sát thương Vật lý.
- **Sinh khí (CON):** Tăng Max HP (Sinh lực).
- **Linh khí (INT):** Tăng Max MP (Nội lực) và Sát thương Hệ.
- **Thân pháp (DEX):** Tăng Chính xác, Né tránh và Tỷ lệ Chí mạng.

## 2. Công thức Chiến đấu (Combat Formulas)

### 2.1. Tính Sát thương đầu ra (Output Damage)
Sát thương thực tế ($Damage_{final}$) được tính theo công thức:
$$Damage_{final} = (Damage_{physics} \times Multiplier_{P}) + (Damage_{element} \times Multiplier_{E})$$

Trong đó:
- **PvE:** $Multiplier = 1.0$
- **PvP:** $Multiplier_{P} = 0.7$ (Giảm 30%), $Multiplier_{E} = 0.6$ (Giảm 40%)

### 2.2. Hệ thống Ngũ Hành (Elemental System)
Quy luật khắc chế: **Kim > Mộc > Thổ > Thủy > Hỏa > Kim**.
- **Tương khắc:** Nếu Người công khắc Người thủ: Damage +25%.
- **Bị khắc:** Nếu Người thủ khắc Người công: Damage -25%.
- **Đặc biệt:** Khoảng cách cấp độ (Level Gap) có thể làm tăng/giảm tỷ lệ khắc chế này (tối thiểu 10%).

### 2.3. Cơ chế Phòng thủ & Kháng (Defense & Resistance)
Kháng hệ ($Resist$) giúp giảm sát thương theo tỷ lệ phần trăm:
- **Ngưỡng mềm (Soft Cap):** 75%.
- **Cơ chế Diminishing Returns:** Nếu $Resist > 7500$ (75%), phần vượt quá sẽ tính bằng: $7500 + \frac{Resist - 7500}{5}$.
- **Ngưỡng cứng (Hard Cap):** 90%.

## 3. Hệ thống Vật phẩm & Cường hóa (Economy & Items)

### 3.1. Phẩm chất Trang bị (Item Quality)
Hệ thống màu sắc ảnh hưởng đến chỉ số cơ bản của trang bị:
- **Trắng:** +0%
- **Xanh:** +5%
- **Vàng:** +10%
- **Tím:** +20%
- **Cam:** +30%

### 3.2. Tỷ lệ Cường hóa (Enhancement Rates)
Tỷ lệ thành công giảm mạnh ở các mốc cao để tạo giá trị cho đồ cao cấp:
| Cấp cộng | Tỷ lệ cơ bản |
| :--- | :--- |
| +1 đến +3 | 50% - 100% |
| +4 đến +9 | 5% - 15% |
| +10 trở lên | < 1% |

## 5. Vòng lặp Game (Game Loops)

### 5.1. Vòng lặp lõi (Core Loop)
Mô tả hành trình trải nghiệm của người chơi để phát triển sức mạnh.

```mermaid
graph TD
    A[Bắt đầu: Làng/Thành] --> B{Nhận nhiệm vụ/Hoạt động}
    B -->|Săn quái/Boss| C[Chiến đấu & EXP]
    B -->|Phó bản/Chiến trường| D[Thu thập Nguyên liệu/Trang bị]
    C --> E[Thăng cấp & Cộng điểm tiềm năng]
    D --> F[Cường hóa/Nâng cấp Trang bị]
    E --> G[Gia nhập Bang hội/Phe phái]
    F --> G
    G --> H[PvP/Công thành chiến]
    H --> A
```

### 5.2. Vòng lặp kỹ thuật (Technical Game Loop)
Mô tả cách Server xử lý trạng thái thế giới mỗi tick.

```mermaid
sequenceDiagram
    participant S as Session (Thread)
    participant R as Region (Thread)
    participant C as Char/Monster
    
    S->>R: Đẩy Message (Attack/Move) vào hàng đợi
    Loop Mỗi 200ms - 500ms
        R->>R: Xử lý hàng đợi Message
        R->>C: Update HP/MP/Buff
        R->>C: Xử lý AI Monster
        C->>R: Trả kết quả (Die/Drop/Message)
        R->>S: Broadcast kết quả cho người chơi xung quanh
    End
```

## 6. Sơ đồ luồng (Flowcharts)

### 6.1. Luồng tính toán Sát thương (Combat Flow)
Quy trình từ lúc bấm kỹ năng đến khi mục tiêu mất máu.

```mermaid
flowchart TD
    Start([Bấm Skill]) --> CheckCD{Kiểm tra Cooldown?}
    CheckCD -- No --> End([Kết thúc])
    CheckCD -- Yes --> GetBase[Lấy ST Cơ bản + ST Skill]
    GetBase --> Element{Tính Ngũ Hành}
    Element -->|Tương khắc| Bonus[Sát thương +25%]
    Element -->|Bị khắc| Nerf[Sát thương -25%]
    Element -->|Bình thường| FinalBase[Giữ nguyên ST]
    
    Bonus --> Defense[Trừ Phòng thủ & Kháng mục tiêu]
    Nerf --> Defense
    FinalBase --> Defense
    
    Defense --> Diminishing{Kháng > 75%?}
    Diminishing -- Yes --> DimRes[Giảm hiệu suất kháng]
    Diminishing -- No --> ApplyDam[Áp dụng Sát thương cuối]
    DimRes --> ApplyDam
    
    ApplyDam --> Death{HP <= 0?}
    Death -- Yes --> Drop[Xử lý Rơi đồ & EXP]
    Death -- No --> Sync([Gửi Message cập nhật HP])
```

### 6.2. Luồng Cường hóa Trang bị (Upgrade Flow)

```mermaid
flowchart TD
    In([Bỏ trang bị & Đá vào]) --> Cost[Tính phí Vàng/Lượng]
    Cost --> CheckRate{Quay số Random}
    CheckRate -- Thành công --> Success[Tăng Plus +1]
    CheckRate -- Thất bại --> Fail{Có bảo hiểm?}
    Fail -- Yes --> Keep[Giữ nguyên cấp cộng]
    Fail -- No --> Penalty{Cấp cộng > mốc an toàn?}
    Penalty -- Yes --> Reset[Giảm cấp cộng/Vỡ đồ]
    Penalty -- No --> Keep
    
    Success --> Update[Cập nhật thuộc tính nhân vật]
    Keep --> Update
    Reset --> Update
```
