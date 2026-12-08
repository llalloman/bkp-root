package ec.com.smx.bkp.user.service;

public interface ICurrentUserProfileService {
    CurrentUserProfileResult resolve(CurrentUserIdentity identity);
}
