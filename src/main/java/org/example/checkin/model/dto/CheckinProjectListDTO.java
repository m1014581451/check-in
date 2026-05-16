package org.example.checkin.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class CheckinProjectListDTO extends  CommonPageQueryDTO{
    /**
     * 创建人ID（选填）
     */
    private Long creatorId;

    /**
     * 项目类型（选填，1-普通，2-目标，3-计数）
     */
    @Min(value = 1, message = "项目类型只能是1、2、3")
    @Max(value = 3, message = "项目类型只能是1、2、3")
    private Byte ruleType;

    /**
     * 项目状态（选填，0-已结束，1-进行中，2-暂停）
     */
    @Min(value = 0, message = "项目状态只能是0、1、2")
    @Max(value = 2, message = "项目状态只能是0、1、2")
    private Byte status;

    /**
     * 是否公开（选填，0-私有，1-公开）
     */
    @Min(value = 0, message = "公开状态只能是0或1")
    @Max(value = 1, message = "公开状态只能是0或1")
    private Byte isPublic;
}



