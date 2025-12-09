package org.example.utils;


import org.apache.pdfbox.io.RandomAccessFile;
import org.apache.pdfbox.io.RandomAccessRead;
import org.apache.pdfbox.pdfparser.PDFParser;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageTree;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;
import org.apache.pdfbox.pdmodel.interactive.form.PDTextField;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * The type Pdf util.
 *
 * @author fujiahua
 * @description pdf工具类
 * @since 2024 /12/23
 */
public class PDFUtil {
    /**
     * Read form value string.
     *
     * @param document  the document
     * @param tableName 附表名称
     * @param fieldName 表单属性名称
     * @return 表单值 string
     * @throws IOException the io exception
     */
    public static String readFormValue(PDDocument document,String tableName, String fieldName) throws IOException {
        int numberOfPages = document.getNumberOfPages();
        PDFTextStripper pdfStripper = new PDFTextStripper();
        String value="";
        for (int page = 1; page <= numberOfPages; page++) {
            pdfStripper.setStartPage(page);
            pdfStripper.setEndPage(page);
            String pageText = pdfStripper.getText(document);
            if(pageText.contains(tableName) && pageText.contains(fieldName)){
                // 分割文本为行
                String[] lines = pageText.split("");
                List<String> cells=new ArrayList<>();
                for (String line : lines) {
                    // 分割行中的单元格
                    // 使用空格分割
                    cells.addAll(Arrays.asList(line.split("\\s+")));
                }
                value=cells.get(cells.indexOf(fieldName)+1);
            }
        }
        return value;
    }

    /**
     * Read table value list.
     *
     * @param document  the document
     * @param tableName the table name
     * @param fieldName the field name
     * @return the list
     * @throws IOException the io exception
     */
    public static List<String> readTableValue(PDDocument document,String tableName, String fieldName) throws IOException {
        List<String> value=new ArrayList<>();
        int numberOfPages = document.getNumberOfPages();
        PDFTextStripper pdfStripper = new PDFTextStripper();
        for (int page = 1; page <= numberOfPages; page++) {
            pdfStripper.setStartPage(page);
            pdfStripper.setEndPage(page);
            String pageText = pdfStripper.getText(document);
            if(pageText.contains(tableName) && pageText.contains(fieldName)){
                // 分割文本为行
                String[] lines = pageText.split("");
                List<String> cells=new ArrayList<>();
                for (String line : lines) {
                    // 分割行中的单元格
                    // 使用空格分割
                    cells.addAll(Arrays.asList(line.split("\\s+")));
                }
               // value=cells.get(cells.indexOf(fieldName)+1);
            }
        }
        return value;
    }

    /**
     * 测试pdf文件的创建
     *
     * @param args the input arguments
     * @throws IOException the io exception
     */
    public static void main(String[] args) throws IOException {
        //D:\项目文档\澄迈\取水许可证电子版
        String filePath = "1、D469023G2023-0060海南海垦和牛生物科技有限公.pdf";
        try (PDDocument document = new PDFParser(new RandomAccessFile(new File(filePath),"rw")).getPDDocument();){
//        try (RandomAccessReadBuffer buffer=new RandomAccessReadBuffer(Files.newInputStream(Paths.get(filePath)));PDDocument document = new PDFParser(buffer).parse();){
            System.out.print("许可证编号："+readFormValue(document,"取水工程（设施）基本情况","取水工程（设施）编码"));
            System.out.println();
            System.out.print("原证件编号："+readFormValue(document,"取水许可证管理记录","事项发生前的许可证编号"));
            System.out.println();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
