package org.example.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * The type Permission water po.
 *
 * @author fujiahua
 * @description pdf表单实体类
 * @since 2024 /12/24
 */
@Data
@TableName(value = "water_intaking_permission", autoResultMap = true)
public class WaterIntakingPermissionPO {
    @TableId
    private Long id;
    /**
     * 许可编号
     */
    @TableField
    private String permissionCode;
    /**
     * 有效期限
     */
    @TableField
    private String validityPeriod;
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
    /**
     * 表单内对应的表格行
     */
    @TableField(exist = false)
    private List<WaterIntakingWellPO> wellPOList;
}
