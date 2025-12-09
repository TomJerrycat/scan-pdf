
package org.example.utils;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.example.constant.TypeEnum;
import org.example.model.FieldMappingDTO;
import org.example.model.WaterIntakingPermissionPO;
import org.example.model.WaterIntakingWellPO;
import org.springframework.util.StringUtils;
import technology.tabula.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * The type Pdf tabula util.
 *
 * @author fujiahua
 * @description
 * @since 2024 /12/23
 */
public class PDFTabulaUtil {
    /**
     * The entry point of application.
     *
     * @param args the input arguments
     * @throws Exception the exception
     */
    public static void main(String[] args) throws Exception {
        WaterIntakingWellPO po = analysisFile("xxx.pdf", WaterIntakingWellPO.class);
    }

    /**
     * The entry point of application.
     *
     * @param <T>      the type parameter
     * @param filePath the file path
     * @param poClazz  the po class
     * @return the t
     * @throws Exception the exception
     */
    public static <T> T analysisFile(String filePath, Class<T> poClazz) throws Exception {
        T po = poClazz.getDeclaredConstructor().newInstance();
        try (PDDocument document = PDDocument.load(new File(filePath))) {
            List<FieldMappingDTO> dtos=new ArrayList<>();
            //记录是否为生活用水
            AtomicBoolean isDomesticWater= new AtomicBoolean(false);
            if (poClazz==WaterIntakingPermissionPO.class)dtos=CodeOptimizer.fieldMappingDTOS;
            // 遍历属性给每个字段赋值
            dtos.forEach(fieldMappingDTO -> {
                try {
                    isDomesticWater.set(setFieldValue(document, fieldMappingDTO, filePath, po));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            dataClean(poClazz,po, isDomesticWater.get());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return po;
    }

    /**
     * 通过遍历pdf给po对象赋值
     * @param document
     * @param fieldMappingDTO
     * @param filePath
     * @param po
     * @throws Exception
     */
    private static <T> boolean setFieldValue(PDDocument document, FieldMappingDTO fieldMappingDTO, String filePath, T po) throws Exception {
        boolean isDomesticWater=false;
        //遍历pdf每一页
        for (int i = 1; i <= document.getNumberOfPages(); i++) {
            ObjectExtractor oe = new ObjectExtractor(document);
            Page page = oe.extract(i); // 提取第一页
            String pageText = CodeOptimizer.getAllTextFromTable(page);
            if(i==1&&pageText.contains("生活用水"))isDomesticWater=true;
            if (pageText.contains(fieldMappingDTO.getTableName())) {
                try {
                    if (fieldMappingDTO.getTableType() == TypeEnum.LIST) {
                        // 获取列表数据
                        List<WaterIntakingWellPO> list = getValues(filePath, i, WaterIntakingWellPO.class,CodeOptimizer.fieldWellMappingDTOS);
                        if (!list.isEmpty()) {
                            CodeOptimizer.setFieldValuesByReflect(po, fieldMappingDTO.getPojoFieldLabel(), list);
                        }
                    }else{
                        String value = getValue(filePath, i, fieldMappingDTO.getFieldName(), fieldMappingDTO.getTableType());
                        // 使用反射给 po 对象的属性赋值
                        if (!value.isEmpty()) {
                            CodeOptimizer.setFieldValueByReflect(po, fieldMappingDTO.getPojoFieldLabel(), value);
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return isDomesticWater;
    }

    /**
     * Find value string.
     *
     * @param filePath  the file path
     * @param pageNo    the page no
     * @param fieldName the field name
     * @param type      the type
     * @return the string
     * @throws Exception the exception
     */
    private static String getValue(String filePath, int pageNo, String fieldName, TypeEnum type) throws Exception {
        String[] argsa = new String[]{"-f=JSON", "-p=" + pageNo, filePath, "-l"};
        StringBuilder pdfData = new StringBuilder();
        CommandLineParser parser = new DefaultParser();
        CommandLine cmd = parser.parse(CommandLineApp.buildOptions(), argsa);
        new CommandLineApp(pdfData, cmd).extractTables(cmd);
        JsonArray tableJson = JsonParser.parseString(pdfData.toString()).getAsJsonArray();
        if (tableJson.isEmpty()) return "";

        for (int idx = 0; idx < tableJson.size(); idx++) {
            JsonArray rows = tableJson.get(idx).getAsJsonObject().get("data").getAsJsonArray();
            for (int i = 0; i < rows.size(); i++) {
                JsonArray rowJson = rows.get(i).getAsJsonArray();
                for (int j = 0; j < rowJson.size(); j++) {
                    JsonObject cellJson = rowJson.get(j).getAsJsonObject();
                    // 判断属性是否存在
                    if (CodeOptimizer.cleanText(cellJson.get("text").getAsString()).equals(fieldName)) {
                        return CodeOptimizer.getTextValue(type, i, j, rowJson, rows);
                    }
                }
            }
        }

        return "";
    }

    /**
     * 获取列表数组
     * @param filePath
     * @param pageNo
     * @param listClazz
     * @param mappers
     * @return
     * @param <T>
     * @throws Exception
     */
    private static <T> List<T> getValues(String filePath, int pageNo, Class<T> listClazz,List<FieldMappingDTO> mappers) throws Exception{
            List<T> list = new ArrayList<>();
            list.add(listClazz.getDeclaredConstructor().newInstance());

            String[] argsa = new String[]{"-f=JSON", "-p=" + pageNo, filePath, "-l"};
            StringBuilder pdfData = new StringBuilder();
            CommandLineParser parser = new DefaultParser();
            CommandLine cmd = parser.parse(CommandLineApp.buildOptions(), argsa);
            new CommandLineApp(pdfData, cmd).extractTables(cmd);
            JsonArray tableJson = JsonParser.parseString(pdfData.toString()).getAsJsonArray();
            if (tableJson.isEmpty()) return list;

            for (int idx = 0; idx < tableJson.size(); idx++) {
                JsonArray rows = tableJson.get(idx).getAsJsonObject().get("data").getAsJsonArray();
                for (int i = 0; i < rows.size(); i++) {
                    JsonArray rowJson = rows.get(i).getAsJsonArray();
                    for (int j = 0; j < rowJson.size(); j++) {
                        JsonObject cellJson = rowJson.get(j).getAsJsonObject();
                        for(FieldMappingDTO fieldMappingDTO:mappers) {
                            T po = list.get(list.size() - 1);
                            if (CodeOptimizer.cleanText(cellJson.get("text").getAsString()).equals(fieldMappingDTO.getFieldName())) {
                                if(CodeOptimizer.getFieldValueByReflect(po, fieldMappingDTO.getPojoFieldLabel())!=null){
                                    po=listClazz.getDeclaredConstructor().newInstance();
                                    list.add(po);
                                }
                                String val=CodeOptimizer.getTextValue(fieldMappingDTO.getTableType(), i, j, rowJson, rows);
                                CodeOptimizer.setFieldValueByReflect(po, fieldMappingDTO.getPojoFieldLabel(), StringUtils.hasLength(val)?val:"");
                                break;
                            }
                        }
                    }
                }
            }
        return list;
    }

    private static <T> void dataClean(Class<T> poClazz,T po,boolean isDomesticWater){
        if (poClazz==WaterIntakingPermissionPO.class){
            WaterIntakingPermissionPO per = (WaterIntakingPermissionPO) po;
            if (StringUtils.hasLength(per.getPermissionCode()))per.setPermissionCode(per.getPermissionCode().substring(0, 17));
            if(per.getWellPOList()!=null&&!per.getWellPOList().isEmpty()){
                per.setWellPOList(per.getWellPOList().stream().peek(wellPO -> {
                    if (StringUtils.hasLength(wellPO.getLongitude())) wellPO.setLatitude(wellPO.getLongitude().split(",")[1]);
                    if (StringUtils.hasLength(wellPO.getLongitude())) wellPO.setLongitude(wellPO.getLongitude().split(",")[0]);
                }).collect(Collectors.toList()));
            }
        }
    }
}