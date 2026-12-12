export const kinds = {
  ROOM: "Phòng trọ",
  APARTMENT: "Căn hộ",
  HOUSE: "Nhà nguyên căn",
  OTHER: "Khác",
};
export const statuses = {
  AVAILABLE: "Đang hiển thị",
  PENDING: "Đang chờ",
  REJECTED: "Bị từ chối",
  ARCHIVED: "Đã ẩn",
  CONFIRMED: "Đã xác nhận",
  DECLINED: "Đã từ chối",
  CANCELLED: "Đã hủy",
  EXPIRED: "Hết hạn",
};
export const money = (n) => new Intl.NumberFormat("vi-VN").format(n || 0);

//commit 12
export const listingSize = (area, bedrooms) =>
  `${area} m² · ${bedrooms > 0 ? `${bedrooms} phòng ngủ` : "không có phòng ngủ riêng"}`;