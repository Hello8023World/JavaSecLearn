package com.authdemo.policy;

/** 策略接口：策略模式 */
public interface AuthPolicy {
    String name();
    boolean decide(AuthContext ctx);
}
