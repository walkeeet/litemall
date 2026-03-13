package org.linlinjava.litemall.db.dao;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscription;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscriptionExample;

public interface LitemallGoodsSubscriptionMapper {
    long countByExample(LitemallGoodsSubscriptionExample example);

    int deleteByExample(LitemallGoodsSubscriptionExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(LitemallGoodsSubscription record);

    int insertSelective(LitemallGoodsSubscription record);

    LitemallGoodsSubscription selectOneByExample(LitemallGoodsSubscriptionExample example);

    LitemallGoodsSubscription selectOneByExampleSelective(@Param("example") LitemallGoodsSubscriptionExample example, @Param("selective") LitemallGoodsSubscription.Column ... selective);

    List<LitemallGoodsSubscription> selectByExampleSelective(@Param("example") LitemallGoodsSubscriptionExample example, @Param("selective") LitemallGoodsSubscription.Column ... selective);

    List<LitemallGoodsSubscription> selectByExample(LitemallGoodsSubscriptionExample example);

    LitemallGoodsSubscription selectByPrimaryKeySelective(@Param("id") Integer id, @Param("selective") LitemallGoodsSubscription.Column ... selective);

    LitemallGoodsSubscription selectByPrimaryKey(Integer id);

    LitemallGoodsSubscription selectByPrimaryKeyWithLogicalDelete(@Param("id") Integer id, @Param("andLogicalDeleted") boolean andLogicalDeleted);

    int updateByExampleSelective(@Param("record") LitemallGoodsSubscription record, @Param("example") LitemallGoodsSubscriptionExample example);

    int updateByExample(@Param("record") LitemallGoodsSubscription record, @Param("example") LitemallGoodsSubscriptionExample example);

    int updateByPrimaryKeySelective(LitemallGoodsSubscription record);

    int updateByPrimaryKey(LitemallGoodsSubscription record);

    int logicalDeleteByExample(@Param("example") LitemallGoodsSubscriptionExample example);

    int logicalDeleteByPrimaryKey(Integer id);
}