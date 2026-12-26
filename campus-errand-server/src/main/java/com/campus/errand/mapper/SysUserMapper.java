package com.campus.errand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.errand.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

/**
 * 用户数据访问
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

    /** 加行锁读取，用于余额变动，防止并发覆盖 */
    @Select("select * from sys_user where id = #{id} and deleted = 0 for update")
    SysUser selectForUpdate(@Param("id") Long id);

    /** 可用余额转入冻结金额 */
    @Update("update sys_user set balance = balance - #{amount}, frozen_amount = frozen_amount + #{amount} "
            + "where id = #{id} and balance >= #{amount} and deleted = 0")
    int freeze(@Param("id") Long id, @Param("amount") BigDecimal amount);

    /** 解冻 */
    @Update("update sys_user set frozen_amount = frozen_amount - #{amount} "
            + "where id = #{id} and frozen_amount >= #{amount} and deleted = 0")
    int unfreeze(@Param("id") Long id, @Param("amount") BigDecimal amount);

    /** 直接写余额（调用方已加锁） */
    @Update("update sys_user set balance = #{balance} where id = #{id}")
    int updateBalance(@Param("id") Long id, @Param("balance") BigDecimal balance);

    /** 信用分加减，限制在 0-100 */
    @Update("update sys_user set credit_score = least(100, greatest(0, credit_score + #{delta})) where id = #{id}")
    int addCredit(@Param("id") Long id, @Param("delta") int delta);
}
