package com.automation.browser;

import com.automation.config.ConfigLoader;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface IBrowser {

    Logger log = LoggerFactory.getLogger(IBrowser.class);

    String WINDOWS_OS = "windows";
    String MAC_OS     = "mac";
    String LINUX_OS   = "linux";

    WebDriver getDriver(boolean headless);

    default String getOsName() {
        return System.getProperty("os.name", WINDOWS_OS).toLowerCase();
    }

    default boolean isWindows() { return getOsName().contains(WINDOWS_OS); }
    default boolean isMac()     { return getOsName().contains(MAC_OS); }
    default boolean isLinux()   { return getOsName().contains(LINUX_OS); }

    default String getDriverPathByOS(String driverName) {
        String driverPath = ConfigLoader.getDriverPath();

        if (driverPath == null || driverPath.isBlank()) {
            return driverName;
        }

        String osName = getOsName();
        String resolvedPath;

        if (osName.contains(WINDOWS_OS)) {
            resolvedPath = driverPath + driverName + ".exe";
        } else if (osName.contains(MAC_OS) || osName.contains(LINUX_OS)) {
            resolvedPath = driverPath + driverName;
        } else {
            throw new UnsupportedOperationException("Sistema operacional nao suportado: " + osName);
        }

        log.info("Driver path resolvido [{}]: {}", osName, resolvedPath);
        return resolvedPath;
    }
}
