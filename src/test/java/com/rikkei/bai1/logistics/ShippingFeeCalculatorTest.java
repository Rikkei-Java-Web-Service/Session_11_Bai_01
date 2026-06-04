package com.rikkei.bai1.logistics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Lớp kiểm thử cho ShippingFeeCalculator.
 *
 * Phân tích lỗi logic trong mã nguồn gốc:
 *
 * 1. Lỗi tính phí cân nặng số lẻ (Math.floor thay vì Math.ceil):
 *    - Quy tắc: "Mỗi kg tiếp theo (hoặc phân số của kg) tính thêm 10.000 VND"
 *    - Với 1.5kg: Math.floor(1.5 - 1) = Math.floor(0.5) = 0 -> weightFee = 50000 (SAI)
 *    - Đúng ra: Math.ceil(1.5 - 1) = Math.ceil(0.5) = 1 -> weightFee = 50000 + 10000 = 60000
 *    - "Phân số của kg" nghĩa là phải làm tròn LÊN, không phải xuống.
 *
 * 2. Lỗi tính phí khoảng cách (tính trên toàn bộ thay vì phần vượt ngưỡng):
 *    - Với 49km: distanceFee = 49 * 5000 = 245.000 (SAI)
 *    - Đúng ra: distanceFee = (49 - 10) * 5000 = 39 * 5000 = 195.000
 *    - Quy tắc nói "tính thêm 5.000 VND/km", tức là chỉ tính cho phần km vượt quá 10km.
 *
 *    - Với 50km: distanceFee = 50 * 4000 = 200.000 (SAI)
 *    - Đúng ra: distanceFee = (40 * 5000) + ((50 - 50) * 4000) = 200.000
 *    - Phải tính phí theo từng khoảng: 10-50km (5000/km) + trên 50km (4000/km)
 */
class ShippingFeeCalculatorTest {

    private ShippingFeeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ShippingFeeCalculator();
    }

    // ============================================================
    // Test Case 1: Cân nặng <= 1kg, khoảng cách < 10km
    // ============================================================

    @Test
    @DisplayName("TC1: Cân nặng 0.5kg, khoảng cách 5km -> chỉ phí cơ bản 50.000")
    void shouldReturnBaseFee_whenWeightUnder1kg_andDistanceUnder10km() {
        // Arrange
        double weightKg = 0.5;
        double distanceKm = 5;

        // Act
        double fee = calculator.calculateFee(weightKg, distanceKm);

        // Assert
        // weightFee = 50000 (<=1kg)
        // distanceFee = 0 (<10km)
        assertThat(fee).isEqualTo(50000);
    }

    @Test
    @DisplayName("TC1b: Cân nặng đúng 1kg, khoảng cách 9.9km -> chỉ phí cơ bản 50.000")
    void shouldReturnBaseFee_whenWeightExactly1kg_andDistanceJustUnder10km() {
        double fee = calculator.calculateFee(1.0, 9.9);
        // weightFee = 50000, distanceFee = 0
        assertThat(fee).isEqualTo(50000);
    }

    // ============================================================
    // Test Case 2: Cân nặng > 1kg (số nguyên), khoảng cách 10-50km
    // ============================================================

    @Test
    @DisplayName("TC2: Cân nặng 3kg, khoảng cách 30km -> 50000 + 20000 + 100000 = 170.000")
    void shouldCalculateCorrectFee_whenWeightIsInteger_andDistanceBetween10And50() {
        // Arrange
        double weightKg = 3.0;
        double distanceKm = 30.0;

        // Act
        double fee = calculator.calculateFee(weightKg, distanceKm);

        // Assert
        // weightFee = 50000 + ceil(3-1)*10000 = 50000 + 2*10000 = 70000
        // distanceFee = (30-10) * 5000 = 20 * 5000 = 100000
        assertThat(fee).isEqualTo(170000);
    }

    // ============================================================
    // Test Case 3: Cân nặng số lẻ, khoảng cách > 50km
    // ============================================================

    @Test
    @DisplayName("TC3a: Cân nặng 1.5kg, khoảng cách 60km -> 60000 + 240000 = 300.000")
    void shouldRoundUpWeight_whenFractionalWeight_andDistanceOver50km() {
        // Arrange
        double weightKg = 1.5;
        double distanceKm = 60.0;

        // Act
        double fee = calculator.calculateFee(weightKg, distanceKm);

        // Assert
        // weightFee = 50000 + ceil(1.5-1)*10000 = 50000 + ceil(0.5)*10000 = 50000 + 10000 = 60000
        // distanceFee = 40*5000 + (60-50)*4000 = 200000 + 40000 = 240000
        assertThat(fee).isEqualTo(300000);
    }

    @Test
    @DisplayName("TC3b: Cân nặng 2.3kg, khoảng cách 100km -> 70000 + 400000 = 470.000")
    void shouldRoundUpWeight_whenFractionalWeight2point3kg_andDistanceOver50km() {
        double fee = calculator.calculateFee(2.3, 100.0);
        // weightFee = 50000 + ceil(2.3-1)*10000 = 50000 + ceil(1.3)*10000 = 50000 + 2*10000 = 70000
        // distanceFee = 40*5000 + (100-50)*4000 = 200000 + 200000 = 400000
        assertThat(fee).isEqualTo(470000);
    }

    // ============================================================
    // Test Case 4: Khoảng cách biên (đúng 10km, đúng 50km)
    // ============================================================

    @Test
    @DisplayName("TC4a: Khoảng cách đúng 10km -> bắt đầu tính phí khoảng cách (0 VND thêm)")
    void shouldCalculateCorrectDistanceFee_whenDistanceExactly10km() {
        double fee = calculator.calculateFee(1.0, 10.0);
        // weightFee = 50000
        // distanceFee = (10-10) * 5000 = 0
        assertThat(fee).isEqualTo(50000);
    }

    @Test
    @DisplayName("TC4b: Khoảng cách đúng 50km -> chuyển sang ngưỡng cao (chỉ phí 10-50km)")
    void shouldCalculateCorrectDistanceFee_whenDistanceExactly50km() {
        double fee = calculator.calculateFee(1.0, 50.0);
        // weightFee = 50000
        // distanceFee = 40*5000 + (50-50)*4000 = 200000 + 0 = 200000
        assertThat(fee).isEqualTo(250000);
    }

    @Test
    @DisplayName("TC4c: Khoảng cách 49km -> ngưỡng biên trước 50km")
    void shouldCalculateCorrectDistanceFee_whenDistanceIs49km() {
        double fee = calculator.calculateFee(1.0, 49.0);
        // weightFee = 50000
        // distanceFee = (49-10) * 5000 = 39 * 5000 = 195000
        assertThat(fee).isEqualTo(245000);
    }

    // ============================================================
    // Test Case 5: Đầu vào không hợp lệ
    // ============================================================

    @Test
    @DisplayName("TC5a: Cân nặng <= 0 -> ném IllegalArgumentException")
    void shouldThrowException_whenWeightIsZeroOrNegative() {
        assertThatThrownBy(() -> calculator.calculateFee(0, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");

        assertThatThrownBy(() -> calculator.calculateFee(-1, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");
    }

    @Test
    @DisplayName("TC5b: Khoảng cách <= 0 -> ném IllegalArgumentException")
    void shouldThrowException_whenDistanceIsZeroOrNegative() {
        assertThatThrownBy(() -> calculator.calculateFee(1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");

        assertThatThrownBy(() -> calculator.calculateFee(1, -5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");
    }

    @Test
    @DisplayName("TC5c: Cả cân nặng và khoảng cách đều <= 0 -> ném IllegalArgumentException")
    void shouldThrowException_whenBothWeightAndDistanceAreInvalid() {
        assertThatThrownBy(() -> calculator.calculateFee(-1, -5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");
    }
}
