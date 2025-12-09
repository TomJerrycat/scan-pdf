package org.example.model;

import lombok.Data;
import org.example.constant.TypeEnum;
import org.example.utils.PDFTabulaUtil;

/**
 * The type Field mapping dto.
 *
 * @author fujiahua
 * @description
 * @since 2024 /12/24
 */
@Data
public class FieldMappingDTO {
    private String tableName;
    private String fieldName;
    private TypeEnum tableType;
    private String pojoFieldLabel;

    /**
     * Instantiates a new Field mapping dto.
     */
    public FieldMappingDTO() {
    }

    /**
     * Instantiates a new Field mapping dto.
     *
     * @param tableName      the table name
     * @param fieldName      the field name
     * @param tableType      the table type
     * @param pojoFieldLabel the pojo field label
     */
    public FieldMappingDTO(String tableName, String fieldName, TypeEnum tableType, String pojoFieldLabel) {
        this.tableName = tableName;
        this.fieldName = fieldName;
        this.tableType = tableType;
        this.pojoFieldLabel = pojoFieldLabel;
    }
}
