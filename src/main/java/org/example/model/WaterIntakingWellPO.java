package org.example.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * The type Water intaking well po.
 *
 * @author fujiahua
 * @description 表格实体类
 * @since 2024 /12/25
 */
@Data
@TableName(value = "water_intaking_well", autoResultMap = true)
public class WaterIntakingWellPO {
    @TableId
    private Long id;
    /**
     * 代码
     */
    @TableField
    private String code;
    /**
     * 名称
     */
    @TableField
    private String name;
    /**
     * 经度
     */
    @TableField
    private String longitude;
    /**
     * 纬度
     */
    @TableField
    private String latitude;
    /**
     * 导入的文件名
     */
    @TableField
    private String fileName;
    /**
     * 创建时间
     */
    @TableField
    private Date createdTime;
}
