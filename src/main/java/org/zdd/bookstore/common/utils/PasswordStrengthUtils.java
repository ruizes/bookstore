package org.zdd.bookstore.common.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 密码强度校验工具类
 */
public class PasswordStrengthUtils {

    /**
     * 密码强度等级
     */
    public enum StrengthLevel {
        WEAK, // 弱
        MEDIUM, // 中
        STRONG // 强
    }

    /**
     * 校验密码强度
     * @param password 密码
     * @return 强度等级
     */
    public static StrengthLevel checkPasswordStrength(String password) {
        if (StringUtils.isBlank(password)) {
            return StrengthLevel.WEAK;
        }

        int strength = 0;

        // 长度至少8位
        if (password.length() >= 8) {
            strength++;
        }

        // 包含小写字母
        if (Pattern.compile("[a-z]").matcher(password).find()) {
            strength++;
        }

        // 包含大写字母
        if (Pattern.compile("[A-Z]").matcher(password).find()) {
            strength++;
        }

        // 包含数字
        if (Pattern.compile("[0-9]").matcher(password).find()) {
            strength++;
        }

        // 包含特殊字符
        if (Pattern.compile("[^a-zA-Z0-9]").matcher(password).find()) {
            strength++;
        }

        if (strength < 3) {
            return StrengthLevel.WEAK;
        } else if (strength < 5) {
            return StrengthLevel.MEDIUM;
        } else {
            return StrengthLevel.STRONG;
        }
    }

    /**
     * 验证密码是否符合强度要求
     * @param password 密码
     * @return 是否符合要求
     */
    public static boolean validatePasswordStrength(String password) {
        StrengthLevel level = checkPasswordStrength(password);
        // 要求至少中等强度
        return level != StrengthLevel.WEAK;
    }

    /**
     * 获取密码强度提示信息
     * @param password 密码
     * @return 提示信息
     */
    public static String getPasswordStrengthMessage(String password) {
        StrengthLevel level = checkPasswordStrength(password);
        switch (level) {
            case WEAK:
                return "密码强度弱，建议包含大小写字母、数字和特殊字符，长度至少8位";
            case MEDIUM:
                return "密码强度中等，可以通过增加特殊字符或长度来提高强度";
            case STRONG:
                return "密码强度强";
            default:
                return "密码强度弱";
        }
    }
}