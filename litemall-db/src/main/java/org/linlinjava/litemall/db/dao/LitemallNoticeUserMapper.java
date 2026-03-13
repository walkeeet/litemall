package org.linlinjava.litemall.db.dao;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.linlinjava.litemall.db.domain.LitemallNoticeUser;
import org.linlinjava.litemall.db.domain.LitemallNoticeUserExample;

public interface LitemallNoticeUserMapper {
    long countByExample(LitemallNoticeUserExample example);

    int deleteByExample(LitemallNoticeUserExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(LitemallNoticeUser record);

    int insertSelective(LitemallNoticeUser record);

    LitemallNoticeUser selectOneByExample(LitemallNoticeUserExample example);

    LitemallNoticeUser selectOneByExampleSelective(@Param("example") LitemallNoticeUserExample example, @Param("selective") LitemallNoticeUser.Column ... selective);

    List<LitemallNoticeUser> selectByExampleSelective(@Param("example") LitemallNoticeUserExample example, @Param("selective") LitemallNoticeUser.Column ... selective);

    List<LitemallNoticeUser> selectByExample(LitemallNoticeUserExample example);

    LitemallNoticeUser selectByPrimaryKeySelective(@Param("id") Integer id, @Param("selective") LitemallNoticeUser.Column ... selective);

    LitemallNoticeUser selectByPrimaryKey(Integer id);

    LitemallNoticeUser selectByPrimaryKeyWithLogicalDelete(@Param("id") Integer id, @Param("andLogicalDeleted") boolean andLogicalDeleted);

    int updateByExampleSelective(@Param("record") LitemallNoticeUser record, @Param("example") LitemallNoticeUserExample example);

    int updateByExample(@Param("record") LitemallNoticeUser record, @Param("example") LitemallNoticeUserExample example);

    int updateByPrimaryKeySelective(LitemallNoticeUser record);

    int updateByPrimaryKey(LitemallNoticeUser record);

    int logicalDeleteByExample(@Param("example") LitemallNoticeUserExample example);

    int logicalDeleteByPrimaryKey(Integer id);
}