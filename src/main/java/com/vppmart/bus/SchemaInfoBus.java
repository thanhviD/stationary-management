package com.vppmart.bus;

import com.vppmart.dao.SchemaInfoDAO;
import com.vppmart.model.dto.TableSchemaInfo;

import java.util.List;

/** Nghiệp vụ đọc cấu trúc CSDL (phục vụ hộp thoại "Cấu trúc cơ sở dữ liệu" — minh họa ResultSetMetaData). */
public class SchemaInfoBus {

    private final SchemaInfoDAO schemaInfoDAO = new SchemaInfoDAO();

    /** Trả về cấu trúc 9 bảng theo thứ tự thiết kế: tên bảng, mô tả, số dòng, số cột và danh sách cột. */
    public List<TableSchemaInfo> docCauTruc() {
        return schemaInfoDAO.docCauTruc();
    }
}
