package com.atguigu.tingshu.account.service.impl;

import com.atguigu.tingshu.account.mapper.UserAccountDetailMapper;
import com.atguigu.tingshu.account.mapper.UserAccountMapper;
import com.atguigu.tingshu.account.service.UserAccountService;
import com.atguigu.tingshu.common.execption.GuiguException;
import com.atguigu.tingshu.common.result.ResultCodeEnum;
import com.atguigu.tingshu.model.account.UserAccount;
import com.atguigu.tingshu.model.account.UserAccountDetail;
import com.atguigu.tingshu.vo.account.AccountLockVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@SuppressWarnings({"all"})
public class UserAccountServiceImpl extends ServiceImpl<UserAccountMapper, UserAccount> implements UserAccountService {

	@Autowired
	private UserAccountMapper userAccountMapper;

	@Autowired
	private UserAccountDetailMapper userAccountDetailMapper;

	//检查并扣减余额
	@Override
	public void checkAndDeduct(AccountLockVo accountDeductVo) {

		int count = userAccountMapper.checkAndDeduct(accountDeductVo.getAmount(),
				accountDeductVo.getUserId());
		if(count == 0) {
			throw new GuiguException(ResultCodeEnum.ACCOUNT_LESS);
		}
		//添加账户记录到账户详情表
		UserAccountDetail userAccountDetail=new UserAccountDetail();
		userAccountDetail.setUserId(accountDeductVo.getUserId());
		userAccountDetail.setTitle(accountDeductVo.getContent());
		userAccountDetail.setTradeType("1204");
		userAccountDetail.setAmount(accountDeductVo.getAmount());
		userAccountDetail.setOrderNo(accountDeductVo.getOrderNo());
		userAccountDetailMapper.insert(userAccountDetail);
	}

	@Override
	public void addUserAccount(Long userId) {
		// user_account
		UserAccount userAccount = new UserAccount();
		userAccount.setUserId(userId);
		userAccountMapper.insert(userAccount);
	}

    @Override
    public BigDecimal getAvailableAmount(Long userId) {
		// 根据用户Id 获取到用户余额对象
		UserAccount userAccount = this.getUserAccountByUserId(userId);
		return userAccount.getAvailableAmount();
    }



    private UserAccount getUserAccountByUserId(Long userId) {
		return this.getOne(new LambdaQueryWrapper<UserAccount>()
				.eq(UserAccount::getUserId, userId));
	}
}
