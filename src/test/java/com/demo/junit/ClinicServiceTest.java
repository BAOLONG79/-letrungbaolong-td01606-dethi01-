package com.demo.junit;

import com.demo.model.MedicalService;
import com.demo.repository.DataStore;
import com.demo.service.ClinicService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClinicServiceTest {

    private DataStore dataStore;
    private ClinicService clinicService;

    @BeforeEach
    void setUp() {
        dataStore = DataStore.getInstance();
        clinicService = new ClinicService(dataStore);
    }

    @Test
    void createNormalizesCodeNameAndDepartment() {
        MedicalService created = clinicService.create(
                "  ju-k101a  ",
                "  Khám Nội Tổng Quát  ",
                250_000,
                30,
                "  Nội Khoa  ");

        assertNotNull(created);
        assertEquals("JU-K101A", created.getCode());
        assertEquals("Khám Nội Tổng Quát", created.getName());
        assertEquals(250_000, created.getFee());
        assertEquals(30, created.getQuota());
        assertEquals("Nội Khoa", created.getDepartment());
    }

    @Test
    void createAndUpdateRespectBoundaryValuesForFeeAndQuota() {
        MedicalService minQuota = clinicService.create("JU-SVC01", "Siêu âm", 1, 0, "Chẩn đoán");
        MedicalService maxBoundary = clinicService.create(
                "JU-SVC02",
                "Gói khám cao cấp",
                ClinicService.MAX_FEE,
                ClinicService.MAX_QUOTA,
                "Tổng quát");

        assertEquals(0, minQuota.getQuota());
        assertEquals(50_000_000, maxBoundary.getFee());
        assertEquals(200, maxBoundary.getQuota());

        MedicalService updated = clinicService.update(
                minQuota.getId(),
                "ju-svc01",
                "Siêu âm ổ bụng",
                150_000,
                25,
                "Chẩn đoán");
        assertEquals("JU-SVC01", updated.getCode());
        assertEquals("Siêu âm ổ bụng", updated.getName());
        assertEquals(150_000, updated.getFee());
        assertEquals(25, updated.getQuota());
    }

    @Test
    void createOrUpdateThrowsIllegalArgumentExceptionOnInvalidOrDuplicateInput() {
        MedicalService first = clinicService.create("JU-K100", "Khám mắt", 200_000, 20, "Mắt");
        clinicService.create("JU-K200", "Khám tai mũi họng", 220_000, 20, "TMH");

        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("ab", "Tên hợp lệ", 100_000, 10, "Khoa A"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("ju-k200", "Tên hợp lệ", 100_000, 10, "Khoa A"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.update(first.getId(), "JU-K200", "Khám mắt", 200_000, 20, "Mắt"));

        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("JU-K300", "Khám", 0, 10, "Khoa A"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("JU-K301", "Khám", 50_000_001, 10, "Khoa A"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("JU-K302", "Khám", 100_000, -1, "Khoa A"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("JU-K303", "Khám", 100_000, 201, "Khoa A"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("JU-K304", "A", 100_000, 10, "Khoa A"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.create("JU-K305", "Tên hợp lệ", 100_000, 10, "A"));
    }

    @Test
    void searchFiltersByCodeNameOrDepartmentCaseInsensitively() {
        clinicService.create("JU-CARD01", "Điện tâm đồ", 180_000, 30, "Tim Mạch");
        clinicService.create("JU-NEUR02", "Đo điện não", 300_000, 15, "Thần Kinh");

        assertFalse(clinicService.search(null).isEmpty());
        assertFalse(clinicService.search("  ").isEmpty());

        List<MedicalService> byCode = clinicService.search("ju-card01");
        assertEquals(1, byCode.size());
        assertEquals("JU-CARD01", byCode.get(0).getCode());

        List<MedicalService> byDept = clinicService.search("thần kinh");
        assertEquals(1, byDept.size());
        assertEquals("JU-NEUR02", byDept.get(0).getCode());
    }

    @Test
    void updateAndDeleteThrowWhenIdNotFoundAndDeleteRemovesExisting() {
        MedicalService created = clinicService.create("JU-DEL01", "Xét nghiệm máu", 120_000, 50, "Xét Nghiệm");

        assertThrows(IllegalArgumentException.class,
                () -> clinicService.update(999_999, "JU-DEL01", "Xét nghiệm", 120_000, 50, "Xét Nghiệm"));
        assertThrows(IllegalArgumentException.class,
                () -> clinicService.delete(999_999));

        clinicService.delete(created.getId());
        assertNull(clinicService.findById(created.getId()));
    }
}