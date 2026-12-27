package com.northconcepts.datapipeline.examples.cookbook;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import com.northconcepts.datapipeline.core.DataEndpoint;
import com.northconcepts.datapipeline.core.DataReader;
import com.northconcepts.datapipeline.core.Record;
import com.northconcepts.datapipeline.jdbc.JdbcReader;
import com.northconcepts.datapipeline.logger.Logger;

public class ReadFromADatabase {

    public static final Logger log = DataEndpoint.log; 

    public static void main(String[] args) throws Throwable {
        // connect to the database
        Connection connection = DriverManager.getConnection("jdbc:hsqldb:mem:dp-cookbook", "sa", "");
        createTable(connection);

        DataReader reader = new JdbcReader(connection, "SELECT * FROM dp_credit_balance")
            .setAutoCloseConnection(true);
        reader.open();
        try {
            Record record;
            while ((record = reader.read()) != null) {
                log.info(record);
            }
        } finally {
            reader.close();
        }
    }

    private static void createTable(Connection connection) throws Throwable {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE dp_credit_balance ("
                + "Account INTEGER, "
                + "LastName VARCHAR(256), "
                + "FirstName VARCHAR(256), "
                + "Balance DOUBLE, "
                + "CreditLimit DOUBLE, "
                + "AccountCreated VARCHAR(16), "
                + "Rating CHAR(1))");
            statement.execute("INSERT INTO dp_credit_balance VALUES (101, 'Reeves', 'Keanu', 9315.45, 10000.00, '1/17/1998', 'A')");
            statement.execute("INSERT INTO dp_credit_balance VALUES (312, 'Butler', 'Gerard', 90.00, 1000.00, '8/6/2003', 'B')");
        }
    }

}
