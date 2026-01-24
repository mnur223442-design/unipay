package com.unipay.util;

import java.sql.Connection;
import java.sql.SQLException;

public class DbUtil {
    private DbUtil() {
    }

    public static void rollbackQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.rollback();
        } catch (SQLException ex) {
            // Ignore rollback errors.
        }
    }
}
