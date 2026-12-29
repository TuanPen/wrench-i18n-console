package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.ReviewTaskPO;

import java.util.List;

@Mapper
public interface IReviewTaskDao {
    List<ReviewTaskPO> selectList(@Param("status") String status, @Param("assignee") String assignee,
                                  @Param("limit") int limit);
    ReviewTaskPO selectById(@Param("id") Long id);
    int insert(ReviewTaskPO po);
    int update(ReviewTaskPO po);
}
