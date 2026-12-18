package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.BillingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BillingServiceTest {

    private BillingService billingService;

    @BeforeEach
    void setUp() {
        billingService = new BillingService(DataStore.getInstance());
    }

    @Test
    void calculateBillThrowsOnInvalidFeeOrQty() {
        assertThrows(IllegalArgumentException.class,
                () -> billingService.calculateBill(0, 1, null));
        assertThrows(IllegalArgumentException.class,
                () -> billingService.calculateBill(-10_000, 2, null));
        assertThrows(IllegalArgumentException.class,
                () -> billingService.calculateBill(100_000, 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> billingService.calculateBill(100_000, BillingService.MAX_QTY + 1, null));
    }

    @Test
    void calculateBillAppliesBulkDiscountTiersWithoutInsurance() {
        assertEquals(400_000, billingService.calculateBill(200_000, 2, null));
        assertEquals(810_000, billingService.calculateBill(300_000, 3, "  "));
        assertEquals(510_000, billingService.calculateBill(100_000, 6, null));
    }

    @Test
    void calculateBillAppliesBhyt20BasedOnAfterBulkAndCap() {
        assertEquals(945_000, billingService.calculateBill(350_000, 3, "BHYT20"));
        assertEquals(816_000, billingService.calculateBill(200_000, 6, "bhyt20"));
        assertEquals(4_400_000, billingService.calculateBill(5_000_000, 1, "BHYT20"));
    }

    @Test
    void calculateBillAppliesVipCareAndCapOrThrowsOnInvalidCode() {
        assertEquals(700_000, billingService.calculateBill(1_000_000, 1, "vipcare"));
        assertEquals(3_800_000, billingService.calculateBill(5_000_000, 1, "VIPCARE"));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> billingService.calculateBill(1_000_000, 1, "INVALID_CODE"));
        assertEquals("Mã bảo hiểm / ưu đãi không hợp lệ: INVALID_CODE", ex.getMessage());
    }
}