package com.authdemo.jaas;

import javax.security.auth.callback.*;
import java.io.IOException;

/** JAAS 回调处理器：提供账号密码 */
public class UsernamePasswordCallbackHandler implements CallbackHandler {
    private final String username;
    private final String password;
    public UsernamePasswordCallbackHandler(String username, String password) {
        this.username = username; this.password = password;
    }
    @Override
    public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException {
        for (Callback cb : callbacks) {
            if (cb instanceof NameCallback) ((NameCallback) cb).setName(username);
            else if (cb instanceof PasswordCallback) ((PasswordCallback) cb).setPassword(password.toCharArray());
        }
    }
}
