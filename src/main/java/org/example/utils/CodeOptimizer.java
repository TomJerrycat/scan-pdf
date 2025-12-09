package org.example.utils;

import com.google.gson.JsonArray;
import org.example.constant.TypeEnum;
import org.example.model.FieldMappingDTO;
import org.example.model.WaterIntakingWellPO;
import technology.tabula.Page;
import technology.tabula.RectangularTextContainer;
import technology.tabula.Table;
import technology.tabula.extractors.BasicExtractionAlgorithm;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * The type Code optimizer.
 */
public class CodeOptimizer {

    /**
     * The Field mapping dtos.
     */
    static final List<FieldMappingDTO> fieldMappingDTOS = new ArrayList<>();
    /**
     * The Field well mapping dtos.
     */
    static final List<FieldMappingDTO> fieldWellMappingDTOS = new ArrayList<>();
    /**
     * The Well list mapping dtos.
     */
    static final List<FieldMappingDTO> wellListMappingDTOS = new ArrayList<>();

    static {
        initializeFieldMappings();
    }

    /**
     * 定义字段映射关系
     */
    private static void initializeFieldMappings() {
        // 懒加载或其他方式优化静态初始化块
        if (fieldMappingDTOS.isEmpty()) {
            fieldMappingDTOS.add(new FieldMappingDTO("表单名称", "表单列字段", TypeEnum.FORM, "permissionCode"));
            fieldMappingDTOS.add(new FieldMappingDTO("表格名称", "表格列字段", TypeEnum.TABLE, "originCode"));
        }
    }

    /**
     * 提取表格对应的的值（如果是表单则拿当前行下一单元格数据，表格则拿当前列最后一行单元格数据）
     *
     * @param type    the type
     * @param i       the
     * @param j       the j
     * @param rowJson the row json
     * @param rows    the rows
     * @return String text value
     */
    static String getTextValue(TypeEnum type, int i, int j, JsonArray rowJson, JsonArray rows) {
        try {
            switch (type) {
                case FORM:
                    if (j + 1 < rowJson.size()) {
                        return cleanText(rowJson.get(j + 1).getAsJsonObject().get("text").getAsString());
                    }
                    break;
                case TABLE:
                    if (i + 1 < rows.size()) {
                        return cleanText(rows.get(rows.size()-1).getAsJsonArray().get(j).getAsJsonObject().get("text").getAsString());
                    }
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            // 记录日志或抛出自定义异常
            System.err.println("Error occurred while getting text value: " + e.getMessage());
        }
        return "";
    }

    /**
     * Clean text string.
     *
     * @param text the text
     * @return the string
     */
    static String cleanText(String text) {
        return text.replace("\r", "");
    }

    /**
     * 使用反射给 po 对象的属性赋值
     *
     * @param <T>       the type parameter
     * @param po        the po object
     * @param fieldName the field name
     * @param value     the value to set
     * @throws Exception if an error occurs
     */
    static <T> void setFieldValueByReflect(T po, String fieldName, String value) throws Exception {
        String setterName = "set" + capitalize(fieldName);
        Class<?> clazz = po.getClass();
        Method setterMethod = clazz.getMethod(setterName, String.class);
        setterMethod.invoke(po, value);
    }

    /**
     * Sets field values by reflect.
     *
     * @param <T>       the type parameter
     * @param <W>       the type parameter
     * @param po        the po
     * @param fieldName the field name
     * @param value     the value
     * @throws Exception the exception
     */
    static <T,W> void setFieldValuesByReflect(T po, String fieldName, List<W> value) throws Exception {
        String setterName = "set" + capitalize(fieldName);
        Class<?> clazz = po.getClass();
        Method setterMethod = clazz.getMethod(setterName, List.class);
        setterMethod.invoke(po, value);
    }

    /**
     * Gets field value by reflect.
     *
     * @param <T>       the type parameter
     * @param po        the po
     * @param fieldName the field name
     * @return the field value by reflect
     * @throws Exception the exception
     */
    static <T> Object getFieldValueByReflect(T po, String fieldName) throws Exception {
        String getterName = "get" + capitalize(fieldName);
        Class<?> clazz = po.getClass();
        Method getterMethod = clazz.getDeclaredMethod(getterName);
        return getterMethod.invoke(po);
    }

    /**
     * 将字符串的首字母大写
     *
     * @param str the string
     * @return the capitalized string
     */
    static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    /**
     * 从表格中获取所有文本
     *
     * @param page the page
     * @return all text from table
     */
    public static String getAllTextFromTable(Page page) {
        StringBuilder allText = new StringBuilder();
        BasicExtractionAlgorithm bea = new BasicExtractionAlgorithm();
        List<Table> tables = bea.extract(page);
        for (Table table :tables) {
            for (List<RectangularTextContainer> row : table.getRows()) {
                for (RectangularTextContainer cell : row) {
                    allText.append(cell.getText()).append(" ");
                }
                allText.append("\n");
            }
        }
        return cleanText(allText.toString().trim());
    }

}
