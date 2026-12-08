package ec.com.smx.bkp.user.service;

import ec.com.smx.bkp.vo.user.UserResponse;

public record CurrentUserProfileResult(UserResponse user, boolean created) { }
