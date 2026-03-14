package com.campus.sh.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public class OrderNoUtil {

    private OrderNoUtil() {
    }

    /**
     * 生成订单号
     * 格式：yyyyMMddHHmmssSSS + 3位随机数
     * @return 订单号
     */
    public static String generateOrderNo() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
        String dateStr = now.format(formatter);
        // 生成3位随机数
        int random = ThreadLocalRandom.current().nextInt(100, 1000);
        return dateStr + random;
    }
}
