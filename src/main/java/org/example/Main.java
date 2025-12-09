package org.example;

import com.baomidou.mybatisplus.core.batch.MybatisBatch;
import org.apache.ibatis.session.SqlSessionFactory;
import org.example.mapper.WaterIntakingPermissionMapper;
import org.example.mapper.WaterIntakingWellMapper;
import org.example.model.WaterIntakingPermissionPO;
import org.example.utils.PDFTabulaUtil;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The type Main.
 */
@SpringBootApplication(scanBasePackages = {"org.example"})
@MapperScan("org.example.mapper")
public class Main {
    /**
     * The entry point of application.
     *
     * @param args the input arguments
     * @throws Exception the exception
     */
    public static void main(String[] args) throws Exception {
        SpringApplication.run(Main.class, args);
//        SqlSessionFactory sqlSessionFactory = context.getBean(SqlSessionFactory.class);
//        inserts(WaterIntakingPermissionPO.class, WaterIntakingPermissionMapper.class,sqlSessionFactory);
    }

    private static <T> void inserts(Class<T> poClazz,Class<?> mapperClazz,SqlSessionFactory sqlSessionFactory) throws Exception{
        List<T> permissionList = new ArrayList<>();
        List<T> wellList = new ArrayList<>();
        List<T> tempPoList = new ArrayList<>();
        Stream<Path> paths = Files.walk(Paths.get("D:\\pdf目录"));
        paths.forEach(path -> {
            File file = path.toFile();
            if (file.isFile()) {
                try {
                    T po = PDFTabulaUtil.analysisFile(file.getAbsolutePath(), poClazz);
                    if (poClazz==WaterIntakingPermissionPO.class)((WaterIntakingPermissionPO)po).setFileName(file.getName());
                    tempPoList.add(po);
                    System.out.println("已扫描==========>"+file.getAbsolutePath());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
        permissionList.addAll(tempPoList); // 将临时列表添加到主列表
        //处理po里的数组
        if(poClazz== WaterIntakingPermissionPO.class){
            for(T po : permissionList){
                WaterIntakingPermissionPO perPo = (WaterIntakingPermissionPO) po;
                if(perPo.getWellPOList()!=null){
                    perPo.setWellPOList(perPo.getWellPOList().stream().peek(wellPO -> {
                        wellPO.setFileName(perPo.getFileName());
                    }).collect(Collectors.toList()));
                    wellList.addAll((Collection<? extends T>) perPo.getWellPOList());
                }
            }
        }
        MybatisBatch<T> mybatisBatch = new MybatisBatch<>(sqlSessionFactory, permissionList);
        MybatisBatch.Method<T> method = new MybatisBatch.Method<>(mapperClazz);
//        mybatisBatch.execute(method.insert());


        MybatisBatch<T> mybatisBatch2 = new MybatisBatch<>(sqlSessionFactory, wellList);
        MybatisBatch.Method<T> method2 = new MybatisBatch.Method<>(WaterIntakingWellMapper.class);
//        mybatisBatch2.execute(method2.insert());
    }
}