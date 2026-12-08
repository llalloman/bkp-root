package ec.com.smx.bkp.user.service;

/** Claims from a verified identity provider token. */
public record CurrentUserIdentity(String subject, String username, String email, String name, String remoteAddress) { }
