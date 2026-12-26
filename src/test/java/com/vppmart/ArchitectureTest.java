package com.vppmart;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Kiểm tra kiến trúc 3 lớp bằng ArchUnit:
 * UI chỉ gọi BUS (không gọi DAO / không tự kết nối CSDL), BUS không phụ thuộc UI, DAO không phụ thuộc UI/BUS.
 * Ngoại lệ duy nhất: AdvancedSearchBar/AdvancedSearchDialog dùng kiểu dữ liệu mô tả cột SearchColumns
 * (khai báo tại model.search.SearchFields) để vẽ hộp thoại tìm kiếm nâng cao — không gọi DAO.
 */
@AnalyzeClasses(packages = "com.vppmart")
public class ArchitectureTest {

    @ArchTest
    static final ArchRule ui_khong_goi_dao = noClasses()
            .that().resideInAPackage("com.vppmart.ui..")
            .and().haveSimpleNameNotStartingWith("AdvancedSearch")
            .should().dependOnClassesThat().resideInAPackage("com.vppmart.dao..");

    @ArchTest
    static final ArchRule ui_khong_goi_lop_dao = noClasses()
            .that().resideInAPackage("com.vppmart.ui..")
            .should().dependOnClassesThat().haveSimpleNameEndingWith("DAO");

    @ArchTest
    static final ArchRule ui_khong_dung_dbconnection = noClasses()
            .that().resideInAPackage("com.vppmart.ui..")
            .should().dependOnClassesThat().haveFullyQualifiedName("com.vppmart.dao.DBConnection");

    @ArchTest
    static final ArchRule ui_khong_dung_databaseinitializer = noClasses()
            .that().resideInAPackage("com.vppmart.ui..")
            .should().dependOnClassesThat().haveFullyQualifiedName("com.vppmart.dao.DatabaseInitializer");

    @ArchTest
    static final ArchRule ui_khong_dung_sqlscriptrunner = noClasses()
            .that().resideInAPackage("com.vppmart.ui..")
            .should().dependOnClassesThat().haveFullyQualifiedName("com.vppmart.dao.SqlScriptRunner");

    @ArchTest
    static final ArchRule ui_khong_dung_daosupport = noClasses()
            .that().resideInAPackage("com.vppmart.ui..")
            .should().dependOnClassesThat().haveFullyQualifiedName("com.vppmart.dao.DaoSupport");

    @ArchTest
    static final ArchRule bus_khong_phu_thuoc_ui = noClasses()
            .that().resideInAPackage("com.vppmart.bus..")
            .should().dependOnClassesThat().resideInAPackage("com.vppmart.ui..");

    @ArchTest
    static final ArchRule dao_khong_phu_thuoc_ui_va_bus = noClasses()
            .that().resideInAPackage("com.vppmart.dao..")
            .should().dependOnClassesThat().resideInAnyPackage("com.vppmart.ui..", "com.vppmart.bus..");

    @ArchTest
    static final ArchRule model_khong_phu_thuoc_ui_bus = noClasses()
            .that().resideInAPackage("com.vppmart.model..")
            .should().dependOnClassesThat().resideInAnyPackage("com.vppmart.ui..", "com.vppmart.bus..");

    @ArchTest
    static final ArchRule report_khong_phu_thuoc_ui_bus_dao = noClasses()
            .that().resideInAPackage("com.vppmart.report..")
            .should().dependOnClassesThat().resideInAnyPackage("com.vppmart.ui..", "com.vppmart.bus..", "com.vppmart.dao..");
}
