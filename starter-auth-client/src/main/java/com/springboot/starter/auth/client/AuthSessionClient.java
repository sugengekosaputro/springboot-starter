package com.springboot.starter.auth.client;

import java.util.UUID;

public interface AuthSessionClient {

	void revokeRefreshTokens(UUID userPublicId, String reason);

}
