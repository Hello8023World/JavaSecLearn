package com.authdemo.jaas;

import javax.security.auth.login.*;
import java.util.Map;

/** 以编程方式配置 JAAS LoginModule（等价于 jaas.config 文件） */
public class JaasConfig {
    public static void install() {
        Configuration.setConfiguration(new Configuration() {
            @Override
            public AppConfigurationEntry[] getAppConfigurationEntry(String name) {
                return new AppConfigurationEntry[]{
                    new AppConfigurationEntry(DbLoginModule.class.getName(),
                        AppConfigurationEntry.LoginModuleControlFlag.REQUIRED, Map.of())
                };
            }
        });
    }
}
