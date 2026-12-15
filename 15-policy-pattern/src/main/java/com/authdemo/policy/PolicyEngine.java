package com.authdemo.policy;

import org.springframework.stereotype.Component;
import java.util.List;

/** 策略引擎：组合多个策略，任一策略通过即授权（OR 组合） */
@Component
public class PolicyEngine {
    private final List<AuthPolicy> policies;
    public PolicyEngine(List<AuthPolicy> policies) { this.policies = policies; }

    public Decision evaluate(AuthContext ctx) {
        for (AuthPolicy p : policies) {
            if (p.decide(ctx)) {
                return new Decision(true, p.name());
            }
        }
        return new Decision(false, "无策略通过");
    }

    public record Decision(boolean granted, String matchedPolicy) {}
}
