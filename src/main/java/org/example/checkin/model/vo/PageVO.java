package org.example.checkin.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 通用分页VO
 */
@Data
public class PageVO<T> {
    /**
     * 数据列表
     */
    private List<T> list;

    /**
     * 总条数
     */
    private Long total;

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 页大小
     */
    private Integer pageSize;

    // 静态构造方法
    public static <T> PageVO<T> of(List<T> list, Long total, Integer pageNum, Integer pageSize) {
        PageVO<T> pageVO = new PageVO<>();
        pageVO.setList(list);
        pageVO.setTotal(total);
        pageVO.setPageNum(pageNum);
        pageVO.setPageSize(pageSize);
        return pageVO;
    }
}