package org.example.constant;

/**
 * 类型枚举
 */
public enum TypeEnum {
    /**
     * 表单类型
     */
    FORM,
    /**
     * 表格类型
     */
    TABLE,
    /**
     * 数组类型
     */
    LIST;

    /**
     * Gets description.
     *
     * @return the description
     */
    public String getDescription() {
        switch (this) {
            case FORM:
                return "表单类型";
            case TABLE:
                return "表格类型";
            case LIST:
                return "数组类型";
            default:
                return "未知类型";
        }
    }
}