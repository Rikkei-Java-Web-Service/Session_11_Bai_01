package com.rikkei.bai1.logistics;

/**
 * Lớp tính toán phí vận chuyển cho đơn hàng.
 *
 * Quy tắc nghiệp vụ:
 * - Phí cơ bản cho 1kg đầu tiên là 50.000 VND.
 * - Mỗi kg tiếp theo (hoặc phân số của kg) tính thêm 10.000 VND.
 * - Khoảng cách dưới 10km không tính thêm phí khoảng cách.
 * - Khoảng cách từ 10km đến dưới 50km tính thêm 5.000 VND/km.
 * - Khoảng cách từ 50km trở lên tính thêm 4.000 VND/km.
 *
 * Lỗi đã sửa:
 * 1. Sử dụng Math.ceil thay vì Math.floor cho cân nặng số lẻ
 *    - Math.floor(1.5 - 1) = Math.floor(0.5) = 0 -> sai (thiếu phí cho 0.5kg)
 *    - Math.ceil(1.5 - 1) = Math.ceil(0.5) = 1 -> đúng (tính thêm 1kg cho phần lẻ)
 *
 * 2. Phí khoảng cách phải tính trên phần km vượt quá ngưỡng, không phải toàn bộ
 *    - Sai: distanceKm * 5000 (tính phí trên toàn bộ khoảng cách)
 *    - Đúng: (distanceKm - 10) * 5000 (chỉ tính phí trên phần vượt quá 10km)
 */
public class ShippingFeeCalculator {

    public double calculateFee(double weightKg, double distanceKm) {
        if (weightKg <= 0 || distanceKm <= 0) {
            throw new IllegalArgumentException("Weight and distance must be positive");
        }

        // Tính phí theo cân nặng
        double weightFee;
        if (weightKg <= 1) {
            weightFee = 50000;
        } else {
            // Sử dụng Math.ceil để làm tròn lên cho phần lẻ kg
            // Ví dụ: 1.5kg -> ceil(0.5) = 1 -> 50000 + 1 * 10000 = 60000
            // Ví dụ: 2.3kg -> ceil(1.3) = 2 -> 50000 + 2 * 10000 = 70000
            weightFee = 50000 + (Math.ceil(weightKg - 1) * 10000);
        }

        // Tính phí theo khoảng cách
        double distanceFee;
        if (distanceKm < 10) {
            distanceFee = 0;
        } else if (distanceKm < 50) {
            // Chỉ tính phí cho phần khoảng cách vượt quá 10km
            distanceFee = (distanceKm - 10) * 5000;
        } else {
            // Phí cho 10-50km + phí cho phần vượt quá 50km
            distanceFee = (40 * 5000) + ((distanceKm - 50) * 4000);
        }

        return weightFee + distanceFee;
    }
}
