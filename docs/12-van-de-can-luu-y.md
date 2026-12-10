# 12 — Vấn đề cần lưu ý

Danh sách điểm **lệch giữa code, dữ liệu và mô tả** phát hiện trong quá trình viết tài liệu. Trong các file khác,
những điểm này được đánh dấu ⚠️. Cột "Đề xuất" chỉ là gợi ý — cần GD/Dev quyết định.

## 1. Dữ liệu

| # | Vấn đề | Ảnh hưởng | Đề xuất |
| :---: | :--- | :--- | :--- |
| D1 | File Excel hỏng ở `NamOption.vlmin` (64 ô), `vlmax` (84 ô), `ItemTemplate.idManhLucBao` (115 ô) | Không đọc được giá trị thật, không nhập ngược DB được | Export lại theo [10 §6](10-tu-dien-du-lieu.md#6-lưu-ý-khi-export-excel) |
| D2 | Cột `xp`, `atk`, `def` của quái không được dùng | Sửa Excel không thay đổi gì | Ghi chú rõ hoặc xóa cột |
| D3 | HP quái thật = `maxhp` − 1/3 (cấp < 30) hoặc − 1/6 (cấp ≥ 30) | Cân bằng dựa trên Excel sẽ sai | Ghi chú cạnh cột `maxhp` |
| D4 | ID dòng chỉ số = thứ tự dòng, không phải cột `id` | Xóa/chèn dòng làm lệch toàn bộ ID | Không để trống ID |
| D5 | Hằng số `TYPE_*` trong `Item.java` lệch với `type` thực tế | Dễ nhầm khi code | Dùng bảng ở [05 §2.2](05-vat-pham-va-trang-bi.md#22-loại-vật-phẩm-itemtemplatetype--theo-dữ-liệu-thực-tế-trong-excel) |
| D6 | Kỹ năng và nhiệm vụ chưa có trong Excel | Thiếu tài liệu chỉ số kỹ năng | Export thêm `tob_skill_template` |

## 2. Cường hóa

| # | Vấn đề | Đề xuất |
| :---: | :--- | :--- |
| C1 | Tỷ lệ hiển thị (`RateCuongHoa`) cao hơn tỷ lệ thật (`RealRateCuongHoa`) từ +9: hiển thị 6/2/1/0,5/0,3/0,2% nhưng thật 4/0,4/0,3/0,2/0,15/0,1% | Xác nhận chủ ý; nếu không, hiển thị đúng tỷ lệ thật |
| C2 | Trả bằng lượng: +10% tỷ lệ bị cộng **2 lần** | Sửa còn 1 lần nếu không chủ ý |
| C3 | Bùa may mắn bị áp dụng 2 lần cho Ấn / Lục Bảo | Kiểm tra lại |
| C4 | Giá xu cường hóa Ấn ở +10 (40.000) và +13 (200.000) thấp bất thường | Có thể là 400.000 và 2.000.000 |
| C5 | Hiệu ứng chân full set cường hóa bị tắt (`doAddEffCuongHoa` return ngay) dù text hướng dẫn vẫn nhắc | Bật lại hoặc sửa text |

## 3. Chiến đấu & chỉ số

| # | Vấn đề | Đề xuất |
| :---: | :--- | :--- |
| B1 | Kháng > 75%: code **cộng thêm** `(kháng − 75%)/5` thay vì giảm dần, trần cứng 90% | Xác nhận công thức mong muốn |
| B2 | Ngũ hành: khi bên bị đánh khắc bên đánh **và** thấp cấp hơn, kháng bị trừ (có lợi cho bên đánh) | Kiểm tra dấu |
| B3 | Danh hiệu "+% EXP chiến trường": giá trị được tính (`expCT`) nhưng **không cộng** vào EXP nhận | Sửa nếu cần |
| B4 | `NOI_LUC_PC` từ buff dùng phép gán `=` thay vì `+=` | Buff có thể ghi đè nhau |
| B5 | Thủy Liên Viện tra dòng "Độc sát" khi tính sát thương hệ (lỗi nhỏ) | Kiểm tra lại mapping |
| B6 | Sát thương cơ bản không bị giảm bởi kháng (`getPcPTVL`, `getPcSatThuongHe` luôn trả 0) | Xác nhận chủ ý |
| B7 | Nhân vật chưa nhập môn không được cộng chỉ số trang bị | Ghi rõ trong hướng dẫn tân thủ |

## 4. Cấp độ

| # | Vấn đề | Đề xuất |
| :---: | :--- | :--- |
| L1 | `limitLv = 95` nhưng cấp tối đa thực tế đạt được là **94** | Ghi đúng trong mô tả |
| L2 | Đồ rơi bị giới hạn cấp 80 (`limitLvItem`) | Cập nhật khi mở cấp |

## 5. Hoạt động & text hướng dẫn

| # | Vấn đề | Đề xuất |
| :---: | :--- | :--- |
| H1 | **Lôi đài** tự tắt sau 30/04/2025 (ngày hard-code trong `isFinishLoiDai`) | Đưa ngày ra cấu hình |
| H2 | **Sinh tử cốc** đang tắt (đăng ký luôn false) nhưng text vẫn giới thiệu | Bật lại hoặc ẩn text |
| H3 | Giải cứu Thụ Thần: code chỉ chạy T2/T4/T6, text ghi hằng ngày | Đồng bộ text |
| H4 | Lôi đài: text ghi 21h–22h hằng ngày, code chạy T3/T5/T7 13:30–14:30 & 21:30–22:30 | Đồng bộ text |
| H5 | Lập bang: text ghi cấp 50, code kiểm tra cấp 40 | Đồng bộ text |
| H6 | `Clan.moneyUpClan` không được dùng ở đâu | Xóa mảng để tránh nhầm |
